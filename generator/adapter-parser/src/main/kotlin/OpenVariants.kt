package org.litote.openapi.ktor.client.generator.adapter.parser

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive

private const val PROPERTIES_KEY = "properties"
private const val ADDITIONAL_PROPERTIES_KEY = "additionalProperties"

/**
 * Copies the `additionalProperties` of the variants of a `oneOf` or an `anyOf` next to the `properties` that they restrict, since
 * the generated class has the properties of the schema, not the ones of its variants:
 *
 * `{ "properties": { ... }, "anyOf": [{ "required": ["a"], "additionalProperties": true }, ...] }` -> `"additionalProperties": true`
 */
internal fun liftAdditionalProperties(jsonContent: String): String =
    liftAdditionalProperties(Json.parseToJsonElement(jsonContent)).toString()

private fun liftAdditionalProperties(element: JsonElement): JsonElement =
    when (element) {
        is JsonArray -> {
            JsonArray(element.map { liftAdditionalProperties(it) })
        }

        is JsonObject -> {
            val content = element.mapValues { [_, value] -> liftAdditionalProperties(value) }
            val additionalProperties = element.variantAdditionalProperties()
            JsonObject(if (additionalProperties == null) content else content + (ADDITIONAL_PROPERTIES_KEY to additionalProperties))
        }

        else -> {
            element
        }
    }

/**
 * The `additionalProperties` of the variants of this schema, null when none explicitly accepts some. Any value is accepted unless
 * all the variants have the same ones and only restrict the declared properties: the others would be read with the wrong type.
 */
private fun JsonObject.variantAdditionalProperties(): JsonElement? {
    val properties = objectAt(PROPERTIES_KEY)
    if (properties.isEmpty() || ADDITIONAL_PROPERTIES_KEY in this) return null
    val variants = listOf("oneOf", "anyOf").flatMap { (this[it] as? JsonArray).orEmpty() }.filterIsInstance<JsonObject>()
    val declared = variants.map { it[ADDITIONAL_PROPERTIES_KEY] }
    if (declared.none { it != null && it != JsonPrimitive(false) }) return null
    val onlyRestrict = variants.all { REF_KEY !in it && properties.keys.containsAll(it.objectAt(PROPERTIES_KEY).keys) }
    return declared.distinct().singleOrNull()?.takeIf { onlyRestrict } ?: JsonPrimitive(true)
}
