package org.litote.openapi.ktor.client.generator.adapter.parser

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive

private const val ONE_OF_KEY = "oneOf"
private const val TYPE_KEY = "type"
private const val ENUM_KEY = "enum"
private const val STRING_TYPE = "string"

/** The keys of a string enum: another one (`nullable`, `pattern`…) changes the accepted values. */
private val stringEnumKeys = setOf(TYPE_KEY, ENUM_KEY, "const", "title", "description", "example", "examples", "deprecated")

/**
 * Merges the inline string enums of a `oneOf`, often used to describe each value of an enum, in a single one:
 *
 * `{ "oneOf": [{ "type": "string", "enum": ["asc"] }, { "const": "desc" }, …] }` ->
 * `{ "oneOf": [{ "type": "string", "enum": ["asc", "desc"] }, …] }`
 */
internal fun mergeStringEnums(jsonContent: String): String = mergeStringEnums(Json.parseToJsonElement(jsonContent)).toString()

private fun mergeStringEnums(element: JsonElement): JsonElement =
    when (element) {
        is JsonArray -> JsonArray(element.map { mergeStringEnums(it) })
        is JsonObject -> JsonObject(element.mapValues { [_, value] -> mergeStringEnums(value) }).withMergedStringEnums()
        is JsonPrimitive -> element
    }

private fun JsonObject.withMergedStringEnums(): JsonObject {
    val variants = this[ONE_OF_KEY] as? JsonArray ?: return this
    val values = variants.map { it.stringEnumValues() }
    if (values.count { it != null } < 2) return this
    val mergedEnum =
        JsonObject(mapOf(TYPE_KEY to JsonPrimitive(STRING_TYPE), ENUM_KEY to JsonArray(values.filterNotNull().flatten().distinct())))
    val firstIndex = values.indexOfFirst { it != null }
    val newVariants =
        variants.mapIndexedNotNull { index, variant -> if (values[index] == null) variant else mergedEnum.takeIf { index == firstIndex } }
    return JsonObject(this + (ONE_OF_KEY to JsonArray(newVariants)))
}

/** The values of an inline string enum, or its `const`. Null for another schema. */
private fun JsonElement.stringEnumValues(): List<JsonElement>? {
    if (this !is JsonObject || !stringEnumKeys.containsAll(keys)) return null
    val type = this[TYPE_KEY]
    if (type != null && type != JsonPrimitive(STRING_TYPE)) return null
    val values = this["const"]?.let(::listOf) ?: (this[ENUM_KEY] as? JsonArray).orEmpty()
    return values.takeIf { it.isNotEmpty() && it.all { value -> value is JsonPrimitive && value.isString } }
}
