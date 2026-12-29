package org.litote.openapi.ktor.client.generator.adapter.parser

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive

private const val REF_KEY = "\$ref"
private const val MAPPING_KEY = "mapping"
private const val SCHEMAS_REF_PREFIX = "#/components/schemas/"

/**
 * Replaces, in an OpenAPI document, the references to a component schema that is itself only a reference
 * (`"PetAlias": { "$ref": "#/components/schemas/Pet" }`) by references to its target, so that no other code has to follow
 * them. The references of the discriminator mappings are replaced too.
 */
internal fun resolveSchemaAliases(jsonContent: String): String {
    val document = Json.parseToJsonElement(jsonContent) as? JsonObject ?: return jsonContent
    val schemas = (document["components"] as? JsonObject)?.get("schemas") as? JsonObject ?: return jsonContent
    val references =
        schemas.entries
            .mapNotNull { [name, schema] -> schema.referenceOrNull()?.let { "$SCHEMAS_REF_PREFIX$name" to it } }
            .toMap()
    val targets = references.keys.mapNotNull { alias -> finalTarget(alias, references)?.let { alias to it } }.toMap()
    return if (targets.isEmpty()) jsonContent else document.replaceReferences(targets).toString()
}

private fun JsonElement.referenceOrNull(): String? = ((this as? JsonObject)?.get(REF_KEY) as? JsonPrimitive)?.content

/** The end of the chain of references starting at [alias], null for a cycle. */
private fun finalTarget(
    alias: String,
    references: Map<String, String>,
): String? {
    val visited = mutableSetOf<String>()
    var target = alias
    while (visited.add(target)) {
        target = references[target] ?: return target
    }
    return null
}

private fun JsonElement.replaceReferences(targets: Map<String, String>): JsonElement =
    when (this) {
        is JsonObject -> {
            JsonObject(
                mapValues { [key, value] ->
                    when {
                        key == REF_KEY && value is JsonPrimitive -> value.replaceReference(targets)
                        key == MAPPING_KEY && value is JsonObject -> value.replaceMapping(targets)
                        else -> value.replaceReferences(targets)
                    }
                },
            )
        }

        is JsonArray -> {
            JsonArray(map { it.replaceReferences(targets) })
        }

        is JsonPrimitive -> {
            this
        }
    }

/** A `mapping` can also be a property with this name: its value is then a schema. */
private fun JsonObject.replaceMapping(targets: Map<String, String>): JsonObject =
    JsonObject(
        mapValues { [_, value] -> if (value is JsonPrimitive) value.replaceReference(targets) else value.replaceReferences(targets) },
    )

private fun JsonPrimitive.replaceReference(targets: Map<String, String>): JsonPrimitive =
    targets[content]?.let { JsonPrimitive(it) } ?: this
