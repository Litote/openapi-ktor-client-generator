package org.litote.openapi.ktor.client.generator.adapter.parser

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull

private const val TYPE_KEY = "type"
private const val ITEMS_KEY = "items"
private const val ARRAY_TYPE = "array"

private val anySchema = JsonObject(emptyMap())

/** The keys whose value is a schema. The `additionalProperties` are not there: their boolean values have their own meaning. */
private val schemaKeys =
    setOf(ITEMS_KEY, "not", "contentSchema", "propertyNames", "unevaluatedItems", "schema", "itemSchema")

/** The keys of the schemas that are only declared to be referenced. */
internal val definitionKeywords = setOf("\$defs", "definitions")

/** The keys whose value is a list of schemas. */
private val schemaListKeys = setOf("allOf", "anyOf", "oneOf", "prefixItems")

/** The keys whose value is a map of schemas. */
private val schemaMapKeys = setOf("properties", "patternProperties", "dependentSchemas", "schemas") + definitionKeywords

/** The keys whose value is a map: its own keys are names, not keywords. */
internal val mapKeys =
    schemaMapKeys +
        setOf("responses", "parameters", "headers", "requestBodies", "mediaTypes", "content", "paths", "callbacks", "webhooks", "pathItems")

/** The keys whose value is any JSON, never a schema. */
internal val valueKeys = setOf("default", "enum", "const", "example", "examples")

/** Whether [key] is an extension (`x-internal`), whose value can be anything. */
internal fun isExtension(key: String): Boolean = key.startsWith("x-")

/**
 * Declares as an empty schema the ones that accept any value but that the OpenAPI library or the generator cannot read:
 * - the missing `items` of an array: `{ "type": "array" }` -> `{ "type": "array", "items": {} }`;
 * - the boolean schemas (OpenAPI 3.1 and later): `"items": true` -> `"items": {}`. `false`, which accepts no value, becomes
 *   an empty schema too, since no Kotlin type represents it.
 */
internal fun declareAnySchemas(jsonContent: String): String =
    Json
        .parseToJsonElement(jsonContent)
        .declareAnySchemas()
        .toString()

private fun JsonElement.declareAnySchemas(): JsonElement =
    when (this) {
        is JsonArray -> JsonArray(map { it.declareAnySchemas() })
        is JsonObject -> JsonObject(mapValues { [key, value] -> value.declareAnySchemas(key) }).withItems()
        is JsonPrimitive -> this
    }

/** This value of the keyword [key]. */
private fun JsonElement.declareAnySchemas(key: String): JsonElement =
    when {
        key in valueKeys -> {
            this
        }

        key in schemaKeys -> {
            toSchema()
        }

        key in schemaListKeys && this is JsonArray -> {
            JsonArray(map { it.toSchema() })
        }

        key in mapKeys && this is JsonObject -> {
            JsonObject(mapValues { [_, value] -> if (key in schemaMapKeys) value.toSchema() else value.declareAnySchemas() })
        }

        else -> {
            declareAnySchemas()
        }
    }

private fun JsonElement.toSchema(): JsonElement = if (isBoolean()) anySchema else declareAnySchemas()

private fun JsonElement.isBoolean(): Boolean = this is JsonPrimitive && !isString && booleanOrNull != null

private fun JsonObject.withItems(): JsonObject {
    val type = this[TYPE_KEY]
    val isArray = type == JsonPrimitive(ARRAY_TYPE) || (type is JsonArray && JsonPrimitive(ARRAY_TYPE) in type)
    return if (isArray && ITEMS_KEY !in this && REF_KEY !in this) JsonObject(this + (ITEMS_KEY to anySchema)) else this
}
