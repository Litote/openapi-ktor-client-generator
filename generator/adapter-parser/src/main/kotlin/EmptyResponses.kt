package org.litote.openapi.ktor.client.generator.adapter.parser

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull

private const val RESPONSES_KEY = "responses"
private const val CONTENT_KEY = "content"
private const val RESPONSES_REF_PREFIX = "#/components/responses/"

/** The status codes whose responses never have a body, as defined by HTTP. */
private val statusesWithoutBody = setOf("204", "205", "304")

/**
 * Removes the `content` of the responses of the operations whose status does not allow a body, so that no other code tries to read
 * it. A reference to a component response with a `content`, which another status can use, is replaced by this response without it.
 */
internal fun removeContentOfEmptyResponses(jsonContent: String): String {
    val document = Json.parseToJsonElement(jsonContent) as? JsonObject ?: return jsonContent
    val paths = document["paths"] as? JsonObject ?: return jsonContent
    val componentResponses = ((document["components"] as? JsonObject)?.get(RESPONSES_KEY) as? JsonObject).orEmpty()
    val newPaths =
        paths.mapObjects { pathItem ->
            pathItem.mapObjects { operation ->
                val responses = operation[RESPONSES_KEY] as? JsonObject
                if (responses == null) {
                    operation
                } else {
                    JsonObject(operation + (RESPONSES_KEY to responses.withoutContentOfEmptyResponses(componentResponses)))
                }
            }
        }
    return if (newPaths == paths) jsonContent else JsonObject(document + ("paths" to newPaths)).toString()
}

private fun JsonObject.mapObjects(transform: (JsonObject) -> JsonObject): JsonObject =
    JsonObject(mapValues { [_, value] -> if (value is JsonObject) transform(value) else value })

private fun JsonObject.withoutContentOfEmptyResponses(componentResponses: Map<String, JsonElement>): JsonObject =
    JsonObject(
        mapValues { [status, response] ->
            val target = if (status in statusesWithoutBody) response.resolveResponse(componentResponses) else null
            if (target != null && CONTENT_KEY in target) JsonObject(target - CONTENT_KEY) else response
        },
    )

/** This response, or the one at the end of its chain of references. Null when it is not found. */
private fun JsonElement.resolveResponse(componentResponses: Map<String, JsonElement>): JsonObject? {
    val visited = mutableSetOf<String>()
    var response = this as? JsonObject
    while (response != null) {
        val reference = (response[REF_KEY] as? JsonPrimitive)?.contentOrNull ?: return response
        response = if (visited.add(reference)) componentResponses[reference.removePrefix(RESPONSES_REF_PREFIX)] as? JsonObject else null
    }
    return null
}
