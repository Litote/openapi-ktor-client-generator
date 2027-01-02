package org.litote.openapi.ktor.client.generator.adapter.parser

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull

private const val ALL_OF_KEY = "allOf"
private const val TYPE_KEY = "type"
private const val ENUM_KEY = "enum"
private const val COMPONENTS_KEY = "components"
private const val SCHEMAS_KEY = "schemas"

private val valueTypes = setOf("string", "number", "integer", "boolean", "array")

/** The keywords of a schema that is not a simple value, or that the merge would change. */
private val compositionKeys = setOf("properties", "oneOf", "anyOf")

/**
 * Merges the `allOf` of the component schemas that are not objects: `{ "allOf": [{ "type": "string" }, { "maxLength": 3 }] }` ->
 * `{ "type": "string", "maxLength": 3 }`. Only an object has properties to inherit. When a part is a component enum that no other one
 * changes, the schema becomes a reference to it.
 */
internal fun mergeValueCompositions(jsonContent: String): String {
    val document = Json.parseToJsonElement(jsonContent) as? JsonObject ?: return jsonContent
    val components = document[COMPONENTS_KEY] as? JsonObject ?: return jsonContent
    val schemas = components[SCHEMAS_KEY] as? JsonObject ?: return jsonContent
    val newSchemas = schemas.mapObjects { it.mergedValue(schemas) ?: it }
    if (newSchemas == schemas) return jsonContent
    return JsonObject(document + (COMPONENTS_KEY to JsonObject(components + (SCHEMAS_KEY to newSchemas)))).toString()
}

private fun JsonObject.mergedValue(schemas: JsonObject): JsonObject? {
    val parts = this[ALL_OF_KEY] as? JsonArray ?: return null
    val schemaParts = parts.flatMap { it.valueParts(schemas, emptySet()) } + JsonObject(this - ALL_OF_KEY)
    val types = schemaParts.flatMap { it.types() }.toSet() - "null"
    val isValue =
        types.isNotEmpty() && valueTypes.containsAll(types) && schemaParts.none { part -> part.keys.any { it in compositionKeys } }
    if (!isValue) return null
    val enumReference = parts.singleOrNull { part -> part.valueParts(schemas, emptySet()).any { ENUM_KEY in it } } as? JsonObject
    val isOnlyReference = enumReference != null && REF_KEY in enumReference && ENUM_KEY !in this && "nullable" !in this
    return if (isOnlyReference) {
        enumReference
    } else {
        JsonObject(
            schemaParts.fold(emptyMap<String, JsonElement>()) { merged, part -> merged + part },
        )
    }
}

/** The schemas that this part of an `allOf` is made of, references resolved. */
private fun JsonElement.valueParts(
    schemas: JsonObject,
    visited: Set<String>,
): List<JsonObject> {
    val part = this as? JsonObject ?: return emptyList()
    val reference = part.textAt(REF_KEY)
    return when {
        reference == null -> {
            (part[ALL_OF_KEY] as? JsonArray).orEmpty().flatMap { it.valueParts(schemas, visited) } + JsonObject(part - ALL_OF_KEY)
        }

        reference in visited -> {
            emptyList()
        }

        else -> {
            schemas[reference.removePrefix(SCHEMAS_REF_PREFIX)]?.valueParts(schemas, visited + reference).orEmpty()
        }
    }
}

private fun JsonObject.types(): List<String> =
    when (val type = this[TYPE_KEY]) {
        is JsonArray -> type.mapNotNull { (it as? JsonPrimitive)?.contentOrNull }
        is JsonPrimitive -> listOfNotNull(type.contentOrNull)
        else -> emptyList()
    }
