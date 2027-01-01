package org.litote.openapi.ktor.client.generator.adapter.parser

import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
import org.litote.openapi.ktor.client.generator.domain.uniqueIn
import org.litote.openapi.ktor.client.generator.shared.capitalize
import org.litote.openapi.ktor.client.generator.shared.snakeToCamelCase
import java.net.URI
import java.net.URISyntaxException

private const val COMPONENTS_KEY = "components"
private const val SCHEMAS_KEY = "schemas"
private const val ID_KEY = "\$id"
private const val ANCHOR_KEY = "\$anchor"
private const val MAPPING_KEY = "mapping"
private const val DEFAULT_NAME = "Schema"

/** The URI of the document, which is not known: the relative `$id` and references are compared after being resolved from it. */
private const val DOCUMENT_URI = "https://document.invalid/"

/**
 * Replaces the references to the `$id` or to the `$anchor` of a schema (OpenAPI 3.1 and later) by references to a component schema:
 * - `/schemas/pet`, the `$id` of the component `Pet` -> `#/components/schemas/Pet`;
 * - `/schemas/pet#pet_id`, the `$anchor` of a schema nested in `Pet` -> `#/components/schemas/PetId`, a copy of this schema.
 *
 * A relative reference is resolved from the `$id` of the schema that contains it. The references that start with `#/` do not change.
 */
internal fun JsonObject.resolveSchemaIdentifiers(): JsonObject {
    val components = this[COMPONENTS_KEY] as? JsonObject ?: return this
    val schemas = components[SCHEMAS_KEY] as? JsonObject ?: return this
    val identifiers = SchemaIdentifiers(schemas)
    if (identifiers.isEmpty) return this

    val newDocument = identifiers.replaceReferences(this, DOCUMENT_URI) as JsonObject
    val newComponents = newDocument[COMPONENTS_KEY] as JsonObject
    val newSchemas = JsonObject(newComponents[SCHEMAS_KEY] as JsonObject + identifiers.referencedNestedSchemas())
    return JsonObject(newDocument + (COMPONENTS_KEY to JsonObject(newComponents + (SCHEMAS_KEY to newSchemas))))
}

/** A schema with an identifier that is not a component, and the URI from which its references are resolved. */
private class NestedSchema(
    val content: JsonObject,
    val baseUri: String,
    val name: String,
)

private class SchemaIdentifiers(
    schemas: JsonObject,
) {
    /** The references to the component schemas, by URI. */
    private val componentReferences = mutableMapOf<String, String>()
    private val nestedSchemas = mutableMapOf<String, NestedSchema>()
    private val referencedSchemas = linkedSetOf<NestedSchema>()
    private val usedNames = schemas.keys.toMutableSet()

    val isEmpty: Boolean get() = componentReferences.isEmpty() && nestedSchemas.isEmpty()

    init {
        schemas.forEach { [name, schema] -> collect(schema, DOCUMENT_URI, component = name) }
    }

    private fun collect(
        element: JsonElement,
        parentUri: String,
        component: String? = null,
    ) {
        when (element) {
            is JsonArray -> {
                element.forEach { collect(it, parentUri) }
            }

            is JsonObject -> {
                val id = element.text(ID_KEY)
                val baseUri = element.baseUri(parentUri)
                val anchor = element.text(ANCHOR_KEY)
                val uris = listOfNotNull(baseUri.takeIf { id != null }, anchor?.let { "$baseUri#$it" })
                if (component != null) {
                    uris.forEach { componentReferences.putIfAbsent(it, "$SCHEMAS_REF_PREFIX$component") }
                } else if (uris.isNotEmpty()) {
                    val nestedSchema = NestedSchema(element, parentUri, nestedName(anchor ?: id.orEmpty().substringAfterLast('/')))
                    uris.forEach { nestedSchemas.putIfAbsent(it, nestedSchema) }
                }
                element.values.forEach { collect(it, baseUri) }
            }

            is JsonPrimitive -> {
                Unit
            }
        }
    }

    private fun nestedName(identifier: String): String =
        identifier
            .toKotlinName()
            .snakeToCamelCase()
            .capitalize()
            .ifEmpty { DEFAULT_NAME }
            .uniqueIn(usedNames)

    /** [element] with its references replaced, the relative ones being resolved from [parentUri]. */
    fun replaceReferences(
        element: JsonElement,
        parentUri: String,
    ): JsonElement =
        when (element) {
            is JsonArray -> {
                JsonArray(element.map { replaceReferences(it, parentUri) })
            }

            is JsonObject -> {
                val baseUri = element.baseUri(parentUri)
                JsonObject(
                    element.mapValues { [key, value] ->
                        when {
                            key == REF_KEY && value is JsonPrimitive -> replaceReference(value, baseUri)
                            key == MAPPING_KEY && value is JsonObject -> replaceMapping(value, baseUri)
                            else -> replaceReferences(value, baseUri)
                        }
                    },
                )
            }

            is JsonPrimitive -> {
                element
            }
        }

    /** A `mapping` can also be a property with this name: its value is then a schema. */
    private fun replaceMapping(
        mapping: JsonObject,
        baseUri: String,
    ): JsonObject =
        JsonObject(
            mapping.mapValues { [_, value] ->
                if (value is JsonPrimitive) replaceReference(value, baseUri) else replaceReferences(value, baseUri)
            },
        )

    private fun replaceReference(
        reference: JsonPrimitive,
        baseUri: String,
    ): JsonPrimitive {
        val text = reference.contentOrNull?.takeUnless { it.startsWith("#/") } ?: return reference
        val uri = resolveUri(baseUri, text)
        val target =
            componentReferences[uri]
                ?: nestedSchemas[uri]?.let {
                    referencedSchemas.add(it)
                    "$SCHEMAS_REF_PREFIX${it.name}"
                }
        return target?.let { JsonPrimitive(it) } ?: reference
    }

    /** The nested schemas used by the references replaced so far, and the ones that they use themselves, by name. */
    fun referencedNestedSchemas(): Map<String, JsonElement> {
        val schemas = mutableMapOf<String, JsonElement>()
        while (true) {
            val schema = referencedSchemas.firstOrNull { it.name !in schemas } ?: return schemas
            schemas[schema.name] = replaceReferences(schema.content, schema.baseUri)
        }
    }

    private fun JsonObject.baseUri(parentUri: String): String =
        text(ID_KEY)?.let { resolveUri(parentUri, it).removeSuffix("#") } ?: parentUri
}

private fun JsonObject.text(key: String): String? = (this[key] as? JsonPrimitive)?.takeIf { it.isString }?.contentOrNull

/** The [reference] resolved from [baseUri], or the reference itself when it is not a valid URI. */
private fun resolveUri(
    baseUri: String,
    reference: String,
): String =
    if (reference.startsWith("#")) {
        baseUri + reference
    } else {
        try {
            URI(baseUri).resolve(URI(reference)).toString()
        } catch (_: URISyntaxException) {
            reference
        }
    }
