package org.litote.openapi.ktor.client.generator.adapter.parser

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import org.litote.openapi.ktor.client.generator.domain.uniqueIn
import org.litote.openapi.ktor.client.generator.shared.capitalize
import org.litote.openapi.ktor.client.generator.shared.snakeToCamelCase
import java.net.URLDecoder
import java.util.IdentityHashMap

private const val COMPONENTS_KEY = "components"
private const val SCHEMAS_KEY = "schemas"
private const val LOCAL_PREFIX = "#/"
private const val CONTENT_KEY = "content"
private const val DEFAULT_NAME = "Schema"

/** The number of tokens of a reference to a component, such as `#/components/schemas/Pet`. */
private const val COMPONENT_DEPTH = 3

/** The keys that are followed by a schema, when they are not the ones of a component. */
private val schemaKeys = definitionKeywords + setOf("schema", "itemSchema")

/** The tokens of a reference that do not help to name its target. */
private val unnamedTokens =
    schemaKeys + setOf(COMPONENTS_KEY, SCHEMAS_KEY, CONTENT_KEY, PATHS_KEY, "properties", "responses", "requestBody", "parameters")

/**
 * Replaces the references whose target is not a component, which bundling tools write, so that no other code has to follow them:
 * - a path item that is only a reference (`#/components/pathItems/Pets`) is replaced by its target;
 * - `#/components/schemas/Pet/properties/owner`, a schema nested in the document, becomes `#/components/schemas/PetOwner`, a copy of
 *   this schema. A reference that is not found from the root of the document (`#/$defs/Owner`) is resolved from the schemas that
 *   contain it, since the JSON schemas are often copied in the components with their own `$defs`;
 * - a reference to another element (parameter, response…) is replaced by its target.
 *
 * The references to the components only lose their escaped characters. The ones that are not found do not change, see
 * [checkReferences].
 */
internal fun replaceNestedReferences(jsonContent: String): String {
    val document = Json.parseToJsonElement(jsonContent) as? JsonObject ?: return jsonContent
    return NestedReferences(document.withInlinedPathItems()).document().toString()
}

private fun JsonObject.withInlinedPathItems(): JsonObject {
    val paths = this[PATHS_KEY] as? JsonObject ?: return this
    val newPaths =
        paths.mapObjects { pathItem ->
            val target = pathItem.followReferences { find(it.referenceTokens())?.lastOrNull() }
            if (target == null || target === pathItem) pathItem else JsonObject(target + (pathItem - REF_KEY))
        }
    return JsonObject(this + (PATHS_KEY to newPaths))
}

private class NestedReferences(
    private val document: JsonObject,
) {
    private val components = document.objectAt(COMPONENTS_KEY)
    private val schemas = components.objectAt(SCHEMAS_KEY)
    private val usedNames = schemas.keys.toMutableSet()

    /** The names of the schemas declared for the targets of the references, compared by identity. */
    private val names = IdentityHashMap<JsonElement, String>()
    private val declaredSchemas = mutableMapOf<String, JsonElement>()

    /** The elements being copied in place of a reference, to stop on recursive ones. */
    private val inlinedElements = mutableListOf<JsonElement>()

    fun document(): JsonObject {
        val newDocument = replace(document, emptyList(), isNameMap = false) as JsonObject
        if (declaredSchemas.isEmpty()) return newDocument
        val newComponents = newDocument.objectAt(COMPONENTS_KEY)
        val newSchemas = JsonObject(newComponents.objectAt(SCHEMAS_KEY) + declaredSchemas)
        return JsonObject(newDocument + (COMPONENTS_KEY to JsonObject(newComponents + (SCHEMAS_KEY to newSchemas))))
    }

    /** [element] without nested reference. [isNameMap] is true for a map whose keys are names, not keywords. */
    private fun replace(
        element: JsonElement,
        ancestors: List<JsonElement>,
        isNameMap: Boolean,
    ): JsonElement =
        when (element) {
            is JsonArray -> {
                JsonArray(element.map { replace(it, ancestors + element, isNameMap = false) })
            }

            is JsonObject -> {
                val reference = if (isNameMap) null else element.textAt(REF_KEY)?.takeIf { it.startsWith(LOCAL_PREFIX) }
                reference?.let { replaceReference(element, it, ancestors) } ?: JsonObject(
                    element.mapValues { [key, value] ->
                        if (!isNameMap && (key in valueKeys || isExtension(key))) {
                            value
                        } else {
                            replace(value, ancestors + element, isNameMap = !isNameMap && key in mapKeys)
                        }
                    },
                )
            }

            is JsonPrimitive -> {
                element
            }
        }

    private fun replaceReference(
        element: JsonObject,
        reference: String,
        ancestors: List<JsonElement>,
    ): JsonElement? {
        val tokens = reference.referenceTokens()
        if (tokens.size == COMPONENT_DEPTH && tokens.first() == COMPONENTS_KEY) {
            val newReference = tokens.joinToString("/", prefix = LOCAL_PREFIX)
            return if (newReference == reference) null else JsonObject(element + (REF_KEY to JsonPrimitive(newReference)))
        }
        val fromRoot = document.find(tokens)
        val path =
            fromRoot
                ?: ancestors.indices.reversed().firstNotNullOfOrNull { index ->
                    ancestors[index].find(tokens)?.let { ancestors.take(index) + it }
                }
                ?: return null
        val target = path.last() as? JsonObject ?: return null
        val isSchema = fromRoot == null || tokens.take(2) == listOf(COMPONENTS_KEY, SCHEMAS_KEY) || tokens.any { it in schemaKeys }
        return if (isSchema) {
            val name = names[target] ?: declareSchema(target, tokens, path.dropLast(1))
            JsonObject(element + (REF_KEY to JsonPrimitive("$SCHEMAS_REF_PREFIX$name")))
        } else {
            inline(target, path.dropLast(1))
        }
    }

    private fun declareSchema(
        target: JsonObject,
        tokens: List<String>,
        ancestors: List<JsonElement>,
    ): String {
        val name = schemaName(tokens).uniqueIn(usedNames)
        names[target] = name
        declaredSchemas[name] = replace(target, ancestors, isNameMap = false)
        return name
    }

    private fun inline(
        target: JsonObject,
        ancestors: List<JsonElement>,
    ): JsonElement? {
        if (inlinedElements.any { it === target }) return null
        inlinedElements.add(target)
        return replace(target, ancestors, isNameMap = false).also { inlinedElements.removeLast() }
    }

    /** `Owner` for `#/$defs/Owner`, `PetOwner` for `#/components/schemas/Pet/properties/owner`. */
    private fun schemaName(tokens: List<String>): String {
        val start = tokens.indexOfLast { it in definitionKeywords } + 1
        return tokens
            .filterIndexed { index, token -> index >= start && token !in unnamedTokens && tokens.getOrNull(index - 1) != CONTENT_KEY }
            .joinToString("") { it.toClassName() }
            .ifEmpty { DEFAULT_NAME }
    }
}

/** The name of the class of the element called [this] in the specification. */
private fun String.toClassName(): String = toKotlinName().replace("-", "_").snakeToCamelCase().capitalize()

/** The names of a JSON pointer, without their escaped characters. Empty when it is not one. */
private fun String.referenceTokens(): List<String> =
    if (startsWith(LOCAL_PREFIX)) {
        removePrefix(LOCAL_PREFIX).split('/').map { it.decoded().replace("~1", "/").replace("~0", "~") }
    } else {
        emptyList()
    }

private fun String.decoded(): String =
    try {
        URLDecoder.decode(replace("+", "%2B"), Charsets.UTF_8)
    } catch (_: IllegalArgumentException) {
        this
    }

/** The elements from this one to the target of the JSON pointer [tokens], null when it does not exist. */
private fun JsonElement.find(tokens: List<String>): List<JsonElement>? {
    if (tokens.isEmpty()) return null
    return tokens.fold(listOf(this)) { path, token ->
        val parent = path.last()
        val child = if (parent is JsonArray) token.toIntOrNull()?.let(parent::getOrNull) else (parent as? JsonObject)?.get(token)
        path + (child ?: return null)
    }
}
