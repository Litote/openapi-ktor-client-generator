package org.litote.openapi.ktor.client.generator.adapter.parser

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.contentOrNull

private const val ANY_OF_KEY = "anyOf"
private const val ONE_OF_KEY = "oneOf"
private const val TYPE_KEY = "type"
private const val NULLABLE_KEY = "nullable"
private const val PROPERTIES_KEY = "properties"
private const val NULL_TYPE = "null"
private const val OBJECT_TYPE = "object"

/** The keys that change the type of a schema: a union declared next to one of them is not only a nullable type. */
private val structuralKeys =
    setOf(PROPERTIES_KEY, "additionalProperties", "items", "allOf", "enum", "const", "not", ANY_OF_KEY, ONE_OF_KEY, REF_KEY)

private val nullSchema = JsonObject(mapOf(TYPE_KEY to JsonPrimitive(NULL_TYPE)))

/**
 * Simplifies the `anyOf` and `oneOf` with a single variant other than null, which declare a nullable type:
 * - an inline variant replaces the union: `{ "anyOf": [{ "type": "string" }, { "type": "null" }] }` ->
 *   `{ "type": ["string", "null"] }` (`nullable: true` with OpenAPI 3.0);
 * - an `anyOf` with a reference stays, and always declares null as a variant: `{ "nullable": true, "anyOf": [{ "$ref": "…" }] }` ->
 *   `{ "anyOf": [{ "$ref": "…" }, { "type": "null" }] }`. See [Schema.singleReference].
 */
internal fun simplifyNullableVariants(jsonContent: String): String {
    val document = Json.parseToJsonElement(jsonContent) as? JsonObject ?: return jsonContent
    val hasNullableKey = (document["openapi"] as? JsonPrimitive)?.contentOrNull?.startsWith("3.0") == true
    return document.simplify(hasNullableKey).toString()
}

private fun JsonElement.simplify(hasNullableKey: Boolean): JsonElement =
    when (this) {
        is JsonArray -> JsonArray(map { it.simplify(hasNullableKey) })
        is JsonObject -> JsonObject(mapValues { [_, value] -> value.simplify(hasNullableKey) }).simplifyUnion(hasNullableKey)
        is JsonPrimitive -> this
    }

private fun JsonObject.simplifyUnion(hasNullableKey: Boolean): JsonObject {
    val key = listOf(ANY_OF_KEY, ONE_OF_KEY).singleOrNull { it in this } ?: return this
    val variants = this[key] as? JsonArray ?: return this
    val variant = variants.filter { it != nullSchema }.singleOrNull() as? JsonObject ?: return this
    val parent = JsonObject(this - key)
    if (parent.keys.any { it in structuralKeys }) return this

    val isNullable = variants.size > 1 || parent.isNullable()
    return when {
        REF_KEY !in variant -> parent.mergeVariant(variant, isNullable, hasNullableKey) ?: this
        key == ONE_OF_KEY -> this
        else -> JsonObject(parent - TYPE_KEY - NULLABLE_KEY + (key to JsonArray(listOfNotNull(variant, nullSchema.takeIf { isNullable }))))
    }
}

/** This schema (description, default value…) with the type of [variant]. Null when the type of the variant is not declared. */
private fun JsonObject.mergeVariant(
    variant: JsonObject,
    isNullable: Boolean,
    hasNullableKey: Boolean,
): JsonObject? {
    val type = variant[TYPE_KEY] ?: JsonPrimitive(OBJECT_TYPE).takeIf { PROPERTIES_KEY in variant } ?: return null
    val merged = variant + (this - TYPE_KEY - NULLABLE_KEY) + (TYPE_KEY to type)
    return JsonObject(
        when {
            !isNullable -> merged
            hasNullableKey -> merged + (NULLABLE_KEY to JsonPrimitive(true))
            else -> merged + (TYPE_KEY to type.withNull())
        },
    )
}

private fun JsonElement.withNull(): JsonArray =
    JsonArray(((this as? JsonArray).orEmpty().ifEmpty { listOf(this) } + JsonPrimitive(NULL_TYPE)).distinct())

private fun JsonObject.isNullable(): Boolean = (this[NULLABLE_KEY] as? JsonPrimitive)?.booleanOrNull == true
