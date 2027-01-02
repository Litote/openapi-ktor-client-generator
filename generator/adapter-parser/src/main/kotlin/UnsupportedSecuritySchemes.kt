package org.litote.openapi.ktor.client.generator.adapter.parser

import io.github.oshai.kotlinlogging.KotlinLogging
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull

private const val COMPONENTS_KEY = "components"
private const val SECURITY_SCHEMES_KEY = "securitySchemes"
private const val SECURITY_KEY = "security"
private const val MUTUAL_TLS_TYPE = "mutualTLS"

/** The types that the OpenAPI library can read. */
private val supportedTypes = setOf("apiKey", "http", "oauth2", "openIdConnect")

private val logger = KotlinLogging.logger {}

/**
 * Removes the security schemes whose type is unknown to the OpenAPI library, which would fail. A `mutualTLS` scheme is also removed
 * from the security requirements: the HTTP engine sends the certificate, and the other schemes of the requirement are still needed.
 * A requirement with another unknown scheme stays, and is ignored like the ones with an unsupported scheme.
 */
internal fun removeUnsupportedSecuritySchemes(jsonContent: String): String {
    val document = Json.parseToJsonElement(jsonContent) as? JsonObject ?: return jsonContent
    val components = document[COMPONENTS_KEY] as? JsonObject ?: return jsonContent
    val schemes = components[SECURITY_SCHEMES_KEY] as? JsonObject ?: return jsonContent
    val unsupportedTypes =
        schemes.entries
            .mapNotNull { [name, scheme] -> scheme.schemeType()?.takeIf { it !in supportedTypes }?.let { name to it } }
            .toMap()
    if (unsupportedTypes.isEmpty()) return jsonContent

    unsupportedTypes.forEach { [name, type] ->
        if (type == MUTUAL_TLS_TYPE) {
            logger.warn { "Security scheme $name ignored: set the client certificate of mutualTLS in the HTTP engine" }
        } else {
            logger.warn { "Unsupported security scheme: $name, of type $type - ignored" }
        }
    }
    val newComponents = JsonObject(components + (SECURITY_SCHEMES_KEY to JsonObject(schemes - unsupportedTypes.keys)))
    return JsonObject(document + (COMPONENTS_KEY to newComponents))
        .withoutRequiredSchemes(unsupportedTypes.filterValues { it == MUTUAL_TLS_TYPE }.keys)
        .toString()
}

private fun JsonElement.schemeType(): String? = ((this as? JsonObject)?.get("type") as? JsonPrimitive)?.contentOrNull

/** This document without the schemes [names] in the requirements of the root and of the operations. */
private fun JsonObject.withoutRequiredSchemes(names: Set<String>): JsonObject =
    JsonObject(
        mapValues { [key, value] ->
            when (key) {
                SECURITY_KEY -> {
                    value.withoutSchemes(names)
                }

                PATHS_KEY -> {
                    value.mapObjectValues { pathItem ->
                        (pathItem as? JsonObject)?.mapOperations { it.withoutSecuritySchemes(names) } ?: pathItem
                    }
                }

                else -> {
                    value
                }
            }
        },
    )

private fun JsonElement.mapObjectValues(transform: (JsonElement) -> JsonElement): JsonElement =
    if (this is JsonObject) JsonObject(mapValues { [_, value] -> transform(value) }) else this

private fun JsonObject.withoutSecuritySchemes(names: Set<String>): JsonObject {
    val requirements = this[SECURITY_KEY] ?: return this
    return JsonObject(this + (SECURITY_KEY to requirements.withoutSchemes(names)))
}

private fun JsonElement.withoutSchemes(names: Set<String>): JsonElement =
    if (this is JsonArray) JsonArray(map { if (it is JsonObject) JsonObject(it - names) else it }) else this
