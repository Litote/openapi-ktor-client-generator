package org.litote.openapi.ktor.client.generator.adapter.parser

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import org.litote.openapi.ktor.client.generator.domain.uniqueIn
import org.litote.openapi.ktor.client.generator.shared.capitalize

internal const val REF_KEY = "\$ref"
private const val COMPONENTS_KEY = "components"
private const val SCHEMAS_KEY = "schemas"
private const val DEFAULT_NAME = "Schema"
private const val MAPPING_KEY = "mapping"

/** The name of the companion objects of the serializable classes, which hides a class with this name. */
private const val COMPANION_NAME = "Companion"
private const val MODEL_SUFFIX = "Model"
internal const val SCHEMAS_REF_PREFIX = "#/components/schemas/"

/**
 * Normalizes the references to the component schemas of an OpenAPI document, so that no other code has to do it:
 * - a reference to the `$id` or the `$anchor` of a schema is replaced, see [resolveSchemaIdentifiers];
 * - a reference to a schema that is itself only a reference (`"PetAlias": { "$ref": "#/components/schemas/Pet" }`) is
 *   replaced by a reference to its target;
 * - a schema whose name is not a valid class name is renamed (`billing.alert` -> `BillingAlert`, `Companion` -> `CompanionModel`).
 *
 * The references of the discriminator mappings are replaced too.
 */
internal fun normalizeSchemaReferences(jsonContent: String): String {
    val document = (Json.parseToJsonElement(jsonContent) as? JsonObject)?.resolveSchemaIdentifiers() ?: return jsonContent
    val components = document[COMPONENTS_KEY] as? JsonObject ?: return jsonContent
    val schemas = components[SCHEMAS_KEY] as? JsonObject ?: return jsonContent
    val references =
        schemas.entries
            .mapNotNull { [name, schema] -> schema.referenceOrNull()?.let { "$SCHEMAS_REF_PREFIX$name" to it } }
            .toMap()
    val classNames = invalidNameReplacements(schemas.keys)
    val renamedReferences =
        classNames.entries.associate { [name, className] -> "$SCHEMAS_REF_PREFIX$name" to "$SCHEMAS_REF_PREFIX$className" }
    val aliasTargets =
        references.keys
            .mapNotNull { alias -> finalTarget(alias, references)?.let { alias to (renamedReferences[it] ?: it) } }
            .toMap()
    val targets = renamedReferences + aliasTargets
    if (targets.isEmpty()) return document.toString()

    val renamedSchemas = JsonObject(schemas.mapKeys { [name, _] -> classNames[name] ?: name })
    val renamedDocument = JsonObject(document + (COMPONENTS_KEY to JsonObject(components + (SCHEMAS_KEY to renamedSchemas))))
    return renamedDocument.replaceReferences(targets).toString()
}

/** The class name of each of the schema [names] that is not a valid one, distinct from the other names. */
private fun invalidNameReplacements(names: Set<String>): Map<String, String> {
    val [validNames, invalidNames] = names.partition { it.toKotlinName() == it && it != COMPANION_NAME }
    val usedNames = validNames.toMutableSet()
    return invalidNames.associateWith { name ->
        name
            .toKotlinName()
            .capitalize()
            .ifEmpty { DEFAULT_NAME }
            .let { if (it == COMPANION_NAME) "$it$MODEL_SUFFIX" else it }
            .uniqueIn(usedNames)
    }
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
