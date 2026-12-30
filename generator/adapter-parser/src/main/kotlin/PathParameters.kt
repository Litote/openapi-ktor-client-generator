package org.litote.openapi.ktor.client.generator.adapter.parser

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull

private const val PARAMETERS_KEY = "parameters"
private const val PARAMETERS_REF_PREFIX = "#/components/parameters/"

private val httpMethods = setOf("get", "put", "post", "delete", "options", "head", "patch", "trace")
private val pathVariable = Regex("\\{([^{}]+)}")

/**
 * Copies the parameters declared by each path item to its operations, before their own parameters, so that no other code has to
 * read them. A parameter that the operation declares too, with the same name and location, is not copied.
 */
internal fun inlinePathParameters(jsonContent: String): String {
    val document = Json.parseToJsonElement(jsonContent) as? JsonObject ?: return jsonContent
    val paths = document["paths"] as? JsonObject ?: return jsonContent
    val componentParameters = (document["components"] as? JsonObject)?.get(PARAMETERS_KEY) as? JsonObject
    val newPaths = JsonObject(paths.mapValues { [_, pathItem] -> pathItem.inlineParameters(componentParameters.orEmpty()) })
    return if (newPaths == paths) jsonContent else JsonObject(document + ("paths" to newPaths)).toString()
}

/** The variables of the [path] template that are not in [parameterNames]. */
internal fun undeclaredPathVariables(
    path: String,
    parameterNames: Set<String>,
): List<String> =
    pathVariable
        .findAll(path)
        .map { it.groupValues[1] }
        .filterNot { it in parameterNames }
        .toList()

private fun JsonElement.inlineParameters(componentParameters: Map<String, JsonElement>): JsonElement {
    val pathItem = this as? JsonObject ?: return this
    val pathParameters = pathItem[PARAMETERS_KEY] as? JsonArray ?: return this
    return JsonObject(
        pathItem.mapValues { [key, operation] ->
            if (key in httpMethods && operation is JsonObject) {
                val ownParameters = (operation[PARAMETERS_KEY] as? JsonArray).orEmpty()
                val ownKeys = ownParameters.map { it.nameAndLocation(componentParameters) }.toSet()
                val inherited = pathParameters.filterNot { it.nameAndLocation(componentParameters) in ownKeys }
                JsonObject(operation + (PARAMETERS_KEY to JsonArray(inherited + ownParameters)))
            } else {
                operation
            }
        },
    )
}

/** The values that identify a parameter, following the references to the component parameters. */
private fun JsonElement.nameAndLocation(componentParameters: Map<String, JsonElement>): Pair<String?, String?> {
    val visited = mutableSetOf<String>()
    var parameter = this as? JsonObject
    var reference = parameter?.text(REF_KEY)
    while (reference != null && visited.add(reference)) {
        parameter = componentParameters[reference.removePrefix(PARAMETERS_REF_PREFIX)] as? JsonObject
        reference = parameter?.text(REF_KEY)
    }
    return parameter?.text("name") to parameter?.text("in")
}

private fun JsonObject.text(key: String): String? = (this[key] as? JsonPrimitive)?.contentOrNull
