package org.litote.openapi.ktor.client.generator.adapter.parser

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive

private const val RESPONSES_KEY = "responses"
private const val CONTENT_KEY = "content"
private const val RESPONSES_REF_PREFIX = "#/components/responses/"
private const val DEFAULT_KEY = "default"

/** The status codes whose responses never have a body, as defined by HTTP. */
private val statusesWithoutBody = setOf("204", "205", "304")

private val statusKey = Regex("[1-5](\\d{2}|XX)|$DEFAULT_KEY", RegexOption.IGNORE_CASE)

/** A response about which nothing is known, except that it exists. */
private val undescribedResponse = JsonObject(mapOf("description" to JsonPrimitive("")))

/**
 * Normalizes the responses of the operations, so that no other code has to do it:
 * - the `content` of a response whose status does not allow a body is removed. A reference to a component response with a
 *   `content`, which another status can use, is replaced by this response without it;
 * - an operation without response, which OpenAPI 3.1 allows, gets a `default` one without `content`.
 */
internal fun normalizeResponses(jsonContent: String): String {
    val document = Json.parseToJsonElement(jsonContent) as? JsonObject ?: return jsonContent
    val paths = document[PATHS_KEY] as? JsonObject ?: return jsonContent
    val componentResponses = document.objectAt("components").objectAt(RESPONSES_KEY)
    val newPaths =
        paths.mapObjects { pathItem ->
            pathItem.mapOperations { operation ->
                val responses = operation.objectAt(RESPONSES_KEY).withoutContentOfEmptyResponses(componentResponses)
                JsonObject(operation + (RESPONSES_KEY to responses.withDefaultResponse()))
            }
        }
    return if (newPaths == paths) jsonContent else JsonObject(document + (PATHS_KEY to newPaths)).toString()
}

private fun JsonObject.withDefaultResponse(): JsonObject =
    if (keys.any { statusKey.matches(it) }) this else JsonObject(this + (DEFAULT_KEY to undescribedResponse))

private fun JsonObject.withoutContentOfEmptyResponses(componentResponses: Map<String, JsonElement>): JsonObject =
    JsonObject(
        mapValues { [status, response] ->
            val target =
                if (status in statusesWithoutBody) {
                    response.followReferences { componentResponses[it.removePrefix(RESPONSES_REF_PREFIX)] }
                } else {
                    null
                }
            if (target != null && CONTENT_KEY in target) JsonObject(target - CONTENT_KEY) else response
        },
    )
