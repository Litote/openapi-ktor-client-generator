package org.litote.openapi.ktor.client.generator.adapter.parser

import io.github.oshai.kotlinlogging.KotlinLogging
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull

private val logger = KotlinLogging.logger {}

private const val COMPONENTS_KEY = "components"
private const val LOCATION_KEY = "in"
private const val QUERY_STRING_LOCATION = "querystring"
private const val CONTENT_KEY = "content"
private const val FORM_MEDIA_TYPE = "application/x-www-form-urlencoded"

/**
 * Replaces the parameters that hold the whole query string (`in: querystring`, OpenAPI 3.2), which the OpenAPI library cannot read.
 * An object sent as a form is an exploded query parameter: both give `name=rex&size=3`. The other ones are ignored with a warning.
 */
internal fun replaceQueryStrings(jsonContent: String): String {
    if ("\"$QUERY_STRING_LOCATION\"" !in jsonContent) return jsonContent
    val document = Json.parseToJsonElement(jsonContent) as? JsonObject ?: return jsonContent
    return QueryStrings(document).document().toString()
}

private class QueryStrings(
    private val document: JsonObject,
) {
    private val components = document.objectAt(COMPONENTS_KEY)
    private val schemas = components.objectAt("schemas")
    private val parameters = components.objectAt(PARAMETERS_KEY)
    private val newParameters = parameters.mapNotNull { [name, parameter] -> parameter.replaced()?.let { name to it } }.toMap()
    private val ignoredReferences = (parameters.keys - newParameters.keys).map { "$PARAMETERS_REF_PREFIX$it" }.toSet()

    fun document(): JsonObject {
        val newPaths = document.objectAt(PATHS_KEY).mapObjects { item -> item.withParameters().mapOperations { it.withParameters() } }
        val newDocument = JsonObject(document + (PATHS_KEY to newPaths))
        if (parameters.isEmpty()) return newDocument
        return JsonObject(newDocument + (COMPONENTS_KEY to JsonObject(components + (PARAMETERS_KEY to JsonObject(newParameters)))))
    }

    private fun JsonObject.withParameters(): JsonObject {
        val ownParameters = this[PARAMETERS_KEY] as? JsonArray ?: return this
        return JsonObject(this + (PARAMETERS_KEY to JsonArray(ownParameters.mapNotNull { it.replaced() })))
    }

    private fun JsonElement.replaced(): JsonElement? {
        val parameter = this as? JsonObject ?: return this
        if (parameter.textAt(REF_KEY)?.let { it in ignoredReferences } == true) return null
        if (parameter.textAt(LOCATION_KEY) != QUERY_STRING_LOCATION) return this
        val schema = parameter.objectAt(CONTENT_KEY).objectAt(FORM_MEDIA_TYPE)["schema"]
        if (schema == null || !schema.isObject()) {
            logger.warn { "Parameter '${parameter.textAt("name")}' ignored: only an object sent as $FORM_MEDIA_TYPE can be a query string" }
            return null
        }
        return JsonObject(parameter - CONTENT_KEY + mapOf(LOCATION_KEY to JsonPrimitive("query"), "schema" to schema))
    }

    private fun JsonElement.isObject(): Boolean {
        val schema = followReferences { schemas[it.removePrefix(SCHEMAS_REF_PREFIX)] } ?: return false
        val additionalProperties = schema["additionalProperties"]
        return schema.objectAt("properties").isNotEmpty() ||
            (additionalProperties != null && (additionalProperties as? JsonPrimitive)?.booleanOrNull != false)
    }
}
