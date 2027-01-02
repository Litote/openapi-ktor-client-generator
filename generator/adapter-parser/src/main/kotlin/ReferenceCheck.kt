package org.litote.openapi.ktor.client.generator.adapter.parser

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull

private const val COMPONENTS_PREFIX = "#/components/"

/** The keywords that the generated code does not use, so that their references do not have to be resolved. */
private val unusedKeys =
    valueKeys + definitionKeywords +
        setOf("callbacks", "links", "not", "if", "then", "else", "contains", "patternProperties", "propertyNames", "prefixItems") +
        setOf("dependentSchemas", "unevaluatedItems", "unevaluatedProperties")

/**
 * Fails when one of the [operations] uses, directly or not, a reference that is not in the document: the generated code would not
 * compile. The references to other files are in this case. So does a path item that is only such a reference, when
 * [isPathGenerated]: its operations are not known.
 */
internal fun checkReferences(
    jsonContent: String,
    operations: Collection<ApiOperation>,
    isPathGenerated: (String) -> Boolean,
) {
    val document = Json.parseToJsonElement(jsonContent) as? JsonObject ?: return
    val check = ReferenceCheck(document)
    document.objectAt(PATHS_KEY).filterKeys(isPathGenerated).forEach { [path, pathItem] -> check.checkPathItem(path, pathItem) }
    operations.forEach { (val path, val method) -> check.checkOperation(path, method) }
    require(check.unresolvedReferences.isEmpty()) {
        check.unresolvedReferences.entries.joinToString(
            separator = "\n",
            prefix = "References not found in the specification:\n",
            postfix = "\nOnly the references inside the document are supported: bundle the files of the specification in a single one.",
        ) { [reference, operation] -> "- $reference, used by $operation" }
    }
}

private class ReferenceCheck(
    private val document: JsonObject,
) {
    private val components = document.objectAt("components")
    private val visited = mutableSetOf<String>()

    /** The first operation that uses each of the references that are not found. */
    val unresolvedReferences = linkedMapOf<String, String>()

    fun checkPathItem(
        path: String,
        pathItem: JsonElement,
    ) {
        (pathItem as? JsonObject)?.textAt(REF_KEY)?.let { unresolvedReferences.putIfAbsent(it, path) }
    }

    fun checkOperation(
        path: String,
        method: String,
    ) {
        val pathItem = document.objectAt(PATHS_KEY).objectAt(path)
        val operation = pathItem[method] as? JsonObject ?: pathItem.objectAt(ADDITIONAL_OPERATIONS_KEY).objectAt(method)
        check(JsonObject(operation - "deprecated"), "$method $path", isNameMap = false)
    }

    private fun check(
        element: JsonElement,
        operation: String,
        isNameMap: Boolean,
    ) {
        if (element is JsonArray) element.forEach { check(it, operation, isNameMap = false) }
        if (element !is JsonObject) return
        val reference = if (isNameMap) null else element.textAt(REF_KEY)
        val isDeprecated = !isNameMap && (element["deprecated"] as? JsonPrimitive)?.booleanOrNull == true
        if (reference != null) {
            checkReference(reference, operation)
        } else if (!isDeprecated) {
            checkValues(element, operation, isNameMap)
        }
    }

    private fun checkValues(
        element: JsonObject,
        operation: String,
        isNameMap: Boolean,
    ) {
        element
            .filterKeys { isNameMap || (it !in unusedKeys && !isExtension(it)) }
            .forEach { [key, value] -> check(value, operation, isNameMap = !isNameMap && key in mapKeys) }
    }

    private fun checkReference(
        reference: String,
        operation: String,
    ) {
        val target = findComponent(reference)
        if (target == null) {
            unresolvedReferences.putIfAbsent(reference, operation)
        } else if (visited.add(reference)) {
            check(target, operation, isNameMap = false)
        }
    }

    private fun findComponent(reference: String): JsonElement? {
        if (!reference.startsWith(COMPONENTS_PREFIX)) return null
        val name = reference.removePrefix(COMPONENTS_PREFIX)
        return components.objectAt(name.substringBefore('/'))[name.substringAfter('/')]
    }
}
