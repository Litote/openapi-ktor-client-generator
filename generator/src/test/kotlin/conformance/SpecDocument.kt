package org.litote.openapi.ktor.client.generator.conformance

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.contentOrNull
import java.io.File
import java.net.URLDecoder

internal val HTTP_METHODS = listOf("get", "put", "post", "delete", "options", "head", "patch", "trace", "query")
internal val EMPTY_OBJECT = JsonObject(emptyMap())
internal const val REF = "\$ref"

internal fun JsonElement?.asObject(): JsonObject = this as? JsonObject ?: EMPTY_OBJECT

internal fun JsonElement?.asList(): List<JsonElement> = (this as? JsonArray).orEmpty()

internal fun JsonObject.text(key: String): String? = (this[key] as? JsonPrimitive)?.contentOrNull

internal fun JsonObject.flag(key: String): Boolean? = (this[key] as? JsonPrimitive)?.booleanOrNull

/** The name without its separators and its case, to match a name of the specification with a Kotlin one. */
internal fun String.normalized(): String = filter { it.isLetterOrDigit() }.lowercase()

/**
 * An OpenAPI document, read without the parser of the generator: a mistake of the parser must not be hidden by the same mistake
 * in the test.
 */
internal class SpecDocument(
    val root: JsonObject,
) {
    val isOpenApi30: Boolean = root.text("openapi").orEmpty().startsWith("3.0")

    val operations: List<SpecOperation> =
        root["paths"].asObject().flatMap { [path, item] ->
            val pathItem = resolve(item)
            val operations = pathItem.filterKeys { it in HTTP_METHODS } + pathItem["additionalOperations"].asObject()
            operations.map { [method, operation] -> operation(path, method, pathItem, operation.asObject()) }
        }

    /** The object that [element] refers to, or [element] itself. */
    fun resolve(element: JsonElement?): JsonObject {
        var current = element.asObject()
        while (true) {
            val reference = current.text(REF) ?: return current
            current = target(reference)
        }
    }

    fun target(reference: String): JsonObject =
        reference
            .removePrefix("#/")
            .split('/')
            .fold(root as JsonElement) { element, key -> element.child(key.replace("~1", "/").replace("~0", "~")) }
            .asObject()

    private fun JsonElement.child(key: String): JsonElement {
        val name = URLDecoder.decode(key, Charsets.UTF_8)
        return (if (this is JsonArray) getOrNull(name.toInt()) else asObject()[name]) ?: EMPTY_OBJECT
    }

    private fun operation(
        path: String,
        method: String,
        pathItem: JsonObject,
        operation: JsonObject,
    ): SpecOperation {
        val parameters =
            (pathItem["parameters"].asList() + operation["parameters"].asList())
                .map { SpecParameter(resolve(it)) }
                .associateBy { it.name to it.location }
                .values
                .toList()
        val body = operation["requestBody"]?.let(::resolve)
        return SpecOperation(
            path = path,
            method = method,
            operationId = operation.text("operationId"),
            isDeprecated = operation.flag("deprecated") == true,
            parameters = parameters,
            isBodyRequired = body?.flag("required") != false,
            bodies = body?.get("content").asObject().mapValues { [_, mediaType] -> resolve(mediaType) },
            responses =
                operation["responses"].asObject().map { [status, response] ->
                    val resolved = resolve(response)
                    SpecResponse(
                        status = status,
                        content = resolved["content"].asObject().mapValues { [_, mediaType] -> resolve(mediaType) },
                        headers = resolved["headers"].asObject().mapValues { [_, header] -> resolve(header) },
                    )
                },
            security = (operation["security"] ?: root["security"])?.asList()?.map { it.asObject().keys },
        )
    }

    companion object {
        fun read(file: File): SpecDocument = SpecDocument(Json.parseToJsonElement(file.readText()).asObject())
    }
}

internal class SpecOperation(
    val path: String,
    val method: String,
    val operationId: String?,
    val isDeprecated: Boolean,
    val parameters: List<SpecParameter>,
    val isBodyRequired: Boolean,
    /** The media type objects of the request body, by media type. */
    val bodies: Map<String, JsonObject>,
    val responses: List<SpecResponse>,
    /** The alternatives, each one a set of security schemes. Null when neither the operation nor the document declares them. */
    val security: List<Set<String>>?,
) {
    val label: String = "$method $path"
}

internal class SpecResponse(
    /** A code, a range such as `4XX`, or `default`. */
    val status: String,
    /** The media type objects, by media type. */
    val content: Map<String, JsonObject>,
    val headers: Map<String, JsonObject>,
)

internal class SpecParameter(
    parameter: JsonObject,
) {
    val name: String = parameter.text("name").orEmpty()
    private val isQueryString: Boolean = parameter.text("in") == "querystring"

    /** An object sent as the whole query string is the same as an exploded query parameter. */
    val location: String = if (isQueryString) "query" else parameter.text("in").orEmpty()
    val isRequired: Boolean = parameter.flag("required") == true
    val isGenerated: Boolean = isRequired || parameter.flag("deprecated") != true
    val isJson: Boolean = "content" in parameter && !isQueryString
    val schema: JsonElement? =
        parameter["schema"] ?: parameter["content"]
            .asObject()
            .values
            .firstOrNull()
            .asObject()["schema"]
    private val declaredStyle: String = parameter.text("style") ?: defaultStyle

    /** The generator uses the default style when the declared one is not supported at this location. */
    val style: String = declaredStyle.takeIf { it == defaultStyle || (location == "query" && it in queryStyles) } ?: defaultStyle
    val isExploded: Boolean = location != "cookie" && (parameter.flag("explode") ?: (style == "form"))

    private val defaultStyle: String get() = if (location == "query" || location == "cookie") "form" else "simple"

    private companion object {
        val queryStyles = setOf("deepObject", "spaceDelimited", "pipeDelimited")
    }
}
