package org.litote.openapi.ktor.client.generator.adapter.parser

import io.github.oshai.kotlinlogging.KotlinLogging
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.contentOrNull

private val logger = KotlinLogging.logger {}

private const val PROPERTIES_KEY = "properties"

/** The maximum number of parameters of a method of the JVM. A `long` or a `double` counts twice. */
private const val MAX_JVM_PARAMETERS = 255

/** The parameters that Kotlin adds to the ones of a constructor with default values: the instance and a marker. */
private const val ADDED_PARAMETERS = 2

/** The constructor also has an `Int` for each group of parameters, which tells the absent ones. */
private const val PARAMETERS_BY_MASK = 32

/** The number of properties below which a schema is never too large, whatever their types. */
private const val SMALL_SCHEMA = 100

private val wideTypes = setOf("integer", "number")

/**
 * Replaces the schemas with too many properties for a class by a schema that accepts any value: the JVM cannot load a class whose
 * constructor has more than 255 parameters. They become a `JsonElement`, which keeps all the data, and so do the unions that
 * contain them.
 */
internal fun replaceLargeSchemas(jsonContent: String): String {
    val document = Json.parseToJsonElement(jsonContent) as? JsonObject ?: return jsonContent
    val largeSchemas = LargeSchemas(document.objectAt("components").objectAt("schemas"))
    val newDocument = largeSchemas.replace(document)
    return if (largeSchemas.isFound) newDocument.toString() else jsonContent
}

private class LargeSchemas(
    private val schemas: JsonObject,
) {
    private val largeReferences: Set<String> = findLargeReferences()

    var isFound = false
        private set

    private fun findLargeReferences(): Set<String> {
        val references =
            schemas.filterValues { it is JsonObject && it.isTooLarge() }.keys.mapTo(mutableSetOf()) { "$SCHEMAS_REF_PREFIX$it" }
        references.forEach { logger.warn { "Too many properties for a class: ${it.removePrefix(SCHEMAS_REF_PREFIX)} is a JsonElement" } }
        // A union can be a variant of another one.
        do {
            val unions = schemas.filterValues { it is JsonObject && it.isUnionOf(references) }.keys.map { "$SCHEMAS_REF_PREFIX$it" }
        } while (references.addAll(unions))
        return references
    }

    fun replace(element: JsonElement): JsonElement =
        when (element) {
            is JsonArray -> {
                JsonArray(element.map { replace(it) })
            }

            is JsonObject -> {
                if (element.isTooLarge() || element.isUnionOf(largeReferences)) {
                    isFound = true
                    JsonObject(element.filterKeys { it == "description" || it == "nullable" })
                } else {
                    JsonObject(element.mapValues { [_, value] -> replace(value) })
                }
            }

            is JsonPrimitive -> {
                element
            }
        }

    private fun JsonObject.isUnionOf(references: Set<String>): Boolean =
        listOf("oneOf", "anyOf").any { key ->
            (this[key] as? JsonArray).orEmpty().any { variant ->
                (variant as? JsonObject)?.textAt(REF_KEY)?.let { it in references } == true
            }
        }

    private fun JsonObject.isTooLarge(): Boolean {
        val parts = parts(emptySet())
        val properties = parts.flatMap { it.objectAt(PROPERTIES_KEY).entries }.associate { it.key to it.value }
        if (properties.size < SMALL_SCHEMA) return false
        val required =
            parts.flatMap { (it["required"] as? JsonArray).orEmpty() }.mapNotNull { (it as? JsonPrimitive)?.contentOrNull }.toSet()
        val generatedProperties = properties.filterValues { (it as? JsonObject)?.flag("deprecated") != true }
        val wideCount = generatedProperties.count { [name, property] -> name in required && property.isWide() }
        // The map of the additional properties.
        val count = generatedProperties.size + 1
        val maskCount = (count + PARAMETERS_BY_MASK - 1) / PARAMETERS_BY_MASK
        return count + wideCount + maskCount + ADDED_PARAMETERS > MAX_JVM_PARAMETERS
    }

    /** This schema and the ones of its `allOf`. */
    private fun JsonObject.parts(visited: Set<String>): List<JsonObject> {
        val reference = textAt(REF_KEY)
        return when {
            reference == null -> {
                (this["allOf"] as? JsonArray).orEmpty().flatMap { (it as? JsonObject)?.parts(visited).orEmpty() } + this
            }

            reference in visited -> {
                emptyList()
            }

            else -> {
                (schemas[reference.removePrefix(SCHEMAS_REF_PREFIX)] as? JsonObject)?.parts(visited + reference).orEmpty()
            }
        }
    }

    private fun JsonElement.isWide(): Boolean =
        followReferences { schemas[it.removePrefix(SCHEMAS_REF_PREFIX)] }?.textAt("type") in wideTypes

    private fun JsonObject.flag(key: String): Boolean? = (this[key] as? JsonPrimitive)?.booleanOrNull
}
