package org.litote.openapi.ktor.client.generator.adapter.parser

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull

private const val ALL_OF_KEY = "allOf"
private const val ANY_OF_KEY = "anyOf"
private const val TYPE_KEY = "type"
private const val NULL_TYPE = "null"
private const val ENUM_KEY = "enum"
private const val COMPONENTS_KEY = "components"
private const val SCHEMAS_KEY = "schemas"

private val valueTypes = setOf("string", "number", "integer", "boolean", "array")

/** The keywords of a schema that is not a simple value, or that the merge would change. */
private val compositionKeys = setOf("properties", "oneOf", ANY_OF_KEY)

/** The keywords that change the type of a schema: a reference next to one of them is not enough to know this type. */
private val structuralKeys = compositionKeys + setOf(ALL_OF_KEY, ENUM_KEY, "items", "const", "not")

/** The keys whose values are parts of a composition: each one keeps its own `allOf`. */
private val partKeys = setOf(ALL_OF_KEY, ANY_OF_KEY, "oneOf")

/**
 * Simplifies the `allOf` that do not merge the properties of several objects:
 * - the ones of values are merged: `{ "allOf": [{ "type": "string" }, { "maxLength": 3 }] }` -> `{ "type": "string", "maxLength": 3 }`.
 *   When a part of a component schema is an enum that no other one changes, the schema becomes a reference to it;
 * - the ones with a single reference, used to describe it (`{ "allOf": [{ "$ref": "…" }], "description": "…" }`), become an `anyOf`
 *   with this reference, whose type is the one of its target, see [simplifyNullableVariants]. A component schema and the variants of a
 *   union keep their `allOf`: they have their own class.
 */
internal fun simplifyCompositions(jsonContent: String): String {
    val document = Json.parseToJsonElement(jsonContent) as? JsonObject ?: return jsonContent
    val compositions = Compositions(document.objectAt(COMPONENTS_KEY).objectAt(SCHEMAS_KEY))
    return compositions.simplifyValues(document, isNameMap = false).toString()
}

private class Compositions(
    private val schemas: JsonObject,
) {
    /** [element] with its values simplified. [isNameMap] is true for a map whose keys are names, not keywords. */
    fun simplifyValues(
        element: JsonObject,
        isNameMap: Boolean,
    ): JsonObject =
        JsonObject(
            element.mapValues { [key, value] ->
                when {
                    isNameMap -> {
                        simplify(value)
                    }

                    key in valueKeys || isExtension(key) -> {
                        value
                    }

                    value is JsonArray && key in partKeys -> {
                        JsonArray(
                            value.map { if (it is JsonObject) simplifyValues(it, false) else it },
                        )
                    }

                    value is JsonObject && key == SCHEMAS_KEY -> {
                        value.mapObjects(::simplifyComponent)
                    }

                    value is JsonObject && key in mapKeys -> {
                        simplifyValues(value, isNameMap = true)
                    }

                    else -> {
                        simplify(value)
                    }
                }
            },
        )

    private fun simplifyComponent(schema: JsonObject): JsonObject {
        val simplified = simplifyValues(schema, isNameMap = false)
        return simplified.mergedValue(schemas) ?: simplified
    }

    private fun simplify(element: JsonElement): JsonElement =
        when (element) {
            is JsonArray -> {
                JsonArray(element.map(::simplify))
            }

            is JsonObject -> {
                val simplified = simplifyValues(element, isNameMap = false)
                simplified.singleReference() ?: simplified.mergedValue(schemas) ?: simplified
            }

            is JsonPrimitive -> {
                element
            }
        }
}

/** This schema with the only reference of its `allOf` in an `anyOf`. Null when another part, or the schema itself, changes its type. */
private fun JsonObject.singleReference(): JsonObject? {
    val parts = (this[ALL_OF_KEY] as? JsonArray)?.map { it as? JsonObject ?: return null } ?: return null
    val reference = parts.singleOrNull { REF_KEY in it } ?: return null
    val merged = (parts - reference).fold(emptyMap<String, JsonElement>()) { merged, part -> merged + part } + (this - ALL_OF_KEY)
    if (merged.keys.any { it in structuralKeys }) return null
    val nullType = JsonObject(mapOf(TYPE_KEY to JsonPrimitive(NULL_TYPE))).takeIf { NULL_TYPE in JsonObject(merged).types() }
    return JsonObject(merged - TYPE_KEY + (ANY_OF_KEY to JsonArray(listOfNotNull(reference, nullType))))
}

private fun JsonObject.mergedValue(schemas: JsonObject): JsonObject? {
    val parts = this[ALL_OF_KEY] as? JsonArray ?: return null
    val schemaParts = parts.flatMap { it.valueParts(schemas, emptySet()) } + JsonObject(this - ALL_OF_KEY)
    val types = schemaParts.flatMap { it.types() }.toSet() - NULL_TYPE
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
