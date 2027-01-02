package org.litote.openapi.ktor.client.generator.conformance

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import org.yaml.snakeyaml.Yaml
import java.io.File
import kotlin.coroutines.cancellation.CancellationException

/**
 * Calls the clients generated in a package from a specification, and compares the requests received by a local server with this
 * specification.
 */
internal class RequestConformance(
    specFile: File,
    basePackage: String,
) : Conformance {
    private val document = SpecDocument.read(specFile)
    private val validator = SchemaValidator(document)
    private val server = RecordingServer()
    private val clients = GeneratedClients(basePackage, server.baseUrl)
    private val securitySchemes = document.root["components"].asObject()["securitySchemes"].asObject()

    override val operations: List<SpecOperation> = document.operations.filterNot { it.isDeprecated }

    override fun close() = server.close()

    /** The problems of the requests of an operation, empty when they all follow the specification. */
    override suspend fun problems(operation: SpecOperation): List<String> {
        val functions = clients.functions(operation)
        if (functions.isEmpty()) return listOf("No function generated")
        return functions.flatMap { function ->
            val required = SampleValues(document, onlyRequired = true)
            val requiredProblems = problems(operation, function, required, "required only")
            val problems = mutableListOf<String>()
            var variant = 0
            do {
                val samples = SampleValues(document, variant)
                problems += problems(operation, function, samples, "variant $variant")
                val count = maxOf(samples.variantCount, function.contentTypeCount())
                variant++
            } while (variant < minOf(count, MAX_VARIANTS))
            requiredProblems + problems
        }
    }

    private fun GeneratedFunction.contentTypeCount(): Int = parameters.firstNotNullOfOrNull { it.enumConstants()?.size } ?: 1

    private suspend fun problems(
        operation: SpecOperation,
        function: GeneratedFunction,
        samples: SampleValues,
        case: String,
    ): List<String> {
        val sample =
            SampleArguments(document, validator, clients, operation, function, samples, isRequiredOnly = case.startsWith("required"))
        server.requests.clear()
        clients.exceptions.clear()
        val problems =
            try {
                val arguments = sample.create(noOpBlock)
                val failure = runCatching { function.call(arguments) }.exceptionOrNull()
                if (failure is CancellationException) throw failure
                val request = server.requests.singleOrNull()
                if (request == null) {
                    listOf("${server.requests.size} requests received, ${failure ?: clients.exceptions.firstOrNull()}")
                } else {
                    ExpectedRequest(operation, samples, sample).check(request)
                }
            } catch (exception: IllegalArgumentException) {
                // SerializationException included: the Kotlin type cannot hold the value.
                listOf("Value refused: ${exception.message?.lines()?.first()}")
            }
        return (sample.problems + problems).map { "${function.label}, $case: $it" }
    }

    /** The request that a function called with [sample] must send. */
    private inner class ExpectedRequest(
        private val operation: SpecOperation,
        private val samples: SampleValues,
        private val sample: SampleArguments,
    ) {
        private val values: Map<SpecParameter, JsonElement> get() = sample.values

        fun check(request: ReceivedRequest): List<String> =
            buildList {
                if (!request.method.equals(operation.method, ignoreCase = true)) {
                    add(
                        "Method ${request.method} instead of ${operation.method}",
                    )
                }
                addAll(checkPath(request))
                addAll(checkQuery(request))
                addAll(checkHeaders(request))
                addAll(checkCookies(request))
                addAll(checkBody(request))
                addAll(checkSecurity(request))
            }

        private fun checkPath(request: ReceivedRequest): List<String> {
            val expected =
                values.entries
                    .filter { it.key.location == "path" }
                    .fold(operation.path) { path, [parameter, value] -> path.replace("{${parameter.name}}", parameter.text(value)) }
            val actual = request.rawPath.split('/').joinToString("/") { ReceivedRequest.decodeUrl(it.replace("+", "%2B")) }
            val segmentCount = operation.path.count { it == '/' }
            return listOfNotNull(
                // A fragment, which tells apart two operations with the same path, is never sent.
                "Path $actual instead of $expected".takeIf { actual != expected.substringBefore('#') },
                "Slash not encoded in the path ${request.rawPath}".takeIf { request.rawPath.count { it == '/' } != segmentCount },
            )
        }

        /** The default values of the parameters not given to the function, which can send them. */
        private val defaults: List<Pair<String, String>>
            get() =
                operation.parameters.filter { it !in values }.flatMap { parameter ->
                    val default = document.resolve(parameter.schema)["default"]
                    default?.let { fields(parameter.name, it, parameter.style, parameter.isExploded) }.orEmpty()
                }

        /** An object without declared properties can be any JSON value: the generator does not apply the `style`. */
        private fun SpecParameter.isSentAsJson(value: JsonElement): Boolean =
            isJson || (value is JsonObject && !samples.hasProperties(schema))

        private fun SpecParameter.text(value: JsonElement): String = if (isJson) value.toString() else delimited(value)

        private fun checkQuery(request: ReceivedRequest): List<String> {
            val credentials = request.query.filter { it.second.startsWith(CREDENTIAL_PREFIX) }
            val expected =
                values.entries
                    .filter { it.key.location == "query" }
                    .flatMap { [parameter, value] ->
                        if (parameter.isSentAsJson(value)) {
                            listOf(parameter.name to value.toString())
                        } else {
                            fields(parameter.name, value, parameter.style, parameter.isExploded)
                        }
                    }
            return compareFields("query", expected, request.query - credentials.toSet() - (defaults - expected.toSet()).toSet())
        }

        private fun checkHeaders(request: ReceivedRequest): List<String> =
            values.entries
                .filter { it.key.location == "header" && it.key.name.lowercase() !in ignoredHeaders }
                .mapNotNull { [parameter, value] ->
                    val actual = request.headers[parameter.name.lowercase()]?.joinToString(",")
                    val expected = if (parameter.isSentAsJson(value)) value.toString() else parameter.delimited(value)
                    "Header ${parameter.name}: $actual instead of $expected".takeIf { actual != expected }
                }

        private fun checkCookies(request: ReceivedRequest): List<String> =
            values.entries
                .filter { it.key.location == "cookie" }
                .mapNotNull { [parameter, value] ->
                    val actual = request.cookies[parameter.name]
                    val expected = parameter.text(value)
                    "Cookie ${parameter.name}: $actual instead of $expected".takeIf { actual != expected }
                }

        private fun checkBody(request: ReceivedRequest): List<String> {
            val expected = sample.body
            if (expected == null) return listOfNotNull("Unexpected body: ${request.body}".takeIf { request.body.isNotEmpty() })
            val mediaType = request.mediaType
            val content =
                operation.bodies[mediaType]
                    ?: operation.bodies.entries
                        .firstOrNull { it.key.endsWith("*") }
                        ?.value
                    ?: return listOf("Content-Type $mediaType not declared: ${operation.bodies.keys}")
            if (mediaType in formTypes) {
                // The style of a field only applies to a URL-encoded form.
                val encodings = content["encoding"].takeUnless { mediaType == "multipart/form-data" }.asObject()
                val fields =
                    expected.asObject().flatMap { [name, value] ->
                        val encoding = encodings[name].asObject()
                        val style = encoding.text("style") ?: "form"
                        when {
                            value is JsonObject && "style" !in encoding && "explode" !in encoding -> listOf(name to value.toString())
                            else -> fields(name, value, style, encoding.flag("explode") ?: (style == "form"))
                        }
                    }
                return compareFields("form", fields, request.formFields)
            }
            if (mediaType == null || !mediaType.isStructured()) {
                return listOfNotNull("Body ${request.body} instead of $expected".takeIf { request.body != expected.asText() })
            }
            val actual =
                when (mediaType) {
                    in yamlTypes -> {
                        Yaml().load<Any?>(request.body).toJson()
                    }

                    in sequenceTypes -> {
                        JsonArray(
                            request.body
                                .split('\n', '\u001e')
                                .filter { it.isNotBlank() }
                                .map(Json::parseToJsonElement),
                        )
                    }

                    else -> {
                        Json.parseToJsonElement(request.body)
                    }
                }
            return differences(expected, actual).map { "Body $it" }
        }

        private fun checkSecurity(request: ReceivedRequest): List<String> {
            val alternatives = operation.security ?: return emptyList()
            if (alternatives.flatten().any { !isSupported(it) }) return emptyList()
            val schemes = alternatives.firstOrNull { it.isNotEmpty() }.orEmpty().map { document.resolve(securitySchemes[it]) }
            val authorization = request.headers["authorization"]?.singleOrNull()
            val expected =
                schemes.map { scheme ->
                    val name = scheme.text("name").orEmpty()
                    when {
                        scheme.text("in") == "header" -> "header $name" to request.headers[name.lowercase()]?.singleOrNull()
                        scheme.text("in") == "query" -> "query $name" to request.query.singleOrNull { it.first == name }?.second
                        scheme.text("in") == "cookie" -> "cookie $name" to request.cookies[name]
                        else -> "Authorization" to authorization?.takeIf { it.startsWith("Basic ") || it.startsWith("Bearer ") }
                    }
                }
            val sent =
                (request.headers - "cookie").values.flatten() + request.cookies.values + request.query.map { it.second }
            val count = sent.count { it.startsWith(CREDENTIAL_PREFIX) || it.startsWith("Basic ") || it.startsWith("Bearer ") }
            return expected.filter { it.second == null }.map { "Credential not sent: ${it.first}" } +
                listOfNotNull("$count credentials sent, ${expected.distinct().size} expected".takeIf { count > expected.distinct().size })
        }

        private fun isSupported(scheme: String): Boolean {
            val declared = document.resolve(securitySchemes[scheme])
            return declared.text("type") in setOf("apiKey", "oauth2", "openIdConnect") ||
                declared.text("scheme") in setOf("basic", "bearer")
        }
    }

    private companion object {
        val noOpBlock: suspend (Any?) -> Unit = {}
    }
}

internal fun JsonElement.asText(): String = (this as? JsonPrimitive)?.content ?: toString()

/** The value of a parameter sent as a single text. */
internal fun SpecParameter.delimited(value: JsonElement): String =
    when (value) {
        is JsonArray -> value.joinToString(",") { it.asText() }
        is JsonObject -> value.entries.joinToString(",") { [key, item] -> "$key${if (isExploded) "=" else ","}${item.asText()}" }
        else -> value.asText()
    }

/** The fields of a query or of a form for a value, following the `style` and `explode` rules of OpenAPI. */
private fun fields(
    name: String,
    value: JsonElement,
    style: String,
    isExploded: Boolean,
): List<Pair<String, String>> {
    val delimiter = mapOf("spaceDelimited" to " ", "pipeDelimited" to "|")[style] ?: ","
    return when {
        value !is JsonPrimitive && style == "deepObject" -> deepFields(name, value)
        value is JsonObject && isExploded -> value.flatMap { [key, item] -> fields(key, item, "form", isExploded = true) }
        value is JsonObject -> listOf(name to value.entries.joinToString(delimiter) { [key, item] -> "$key$delimiter${item.asText()}" })
        value is JsonArray && isExploded -> value.map { name to it.asText() }
        value is JsonArray -> listOf(name to value.joinToString(delimiter) { it.asText() })
        else -> listOf(name to value.asText())
    }
}

/**
 * OpenAPI does not define the arrays nor the nested values of a `deepObject`: `name[key][key]=value`, `name[]=value` for a
 * simple item and `name[0][key]=value` for an object, as most servers expect.
 */
private fun deepFields(
    name: String,
    value: JsonElement,
): List<Pair<String, String>> =
    when (value) {
        is JsonObject -> value.flatMap { [key, item] -> deepFields("$name[$key]", item) }
        is JsonArray -> value.flatMapIndexed { index, item -> deepFields(if (item is JsonPrimitive) "$name[]" else "$name[$index]", item) }
        JsonNull -> emptyList()
        else -> listOf(name to value.asText())
    }

private fun compareFields(
    source: String,
    expectedFields: List<Pair<String, String>>,
    actualFields: List<Pair<String, String>>,
): List<String> {
    val expected = expectedFields.map { it.first to it.second.sortedJson() }
    val actual = actualFields.map { it.first to it.second.sortedJson() }
    return (expected - actual.toSet()).map { "Not in the $source: $it" } +
        (actual - expected.toSet()).map { "Unexpected in the $source: $it" } +
        listOfNotNull("${actual.size} fields in the $source instead of ${expected.size}".takeIf { actual.size != expected.size })
}

/** The order of the properties of a JSON object does not matter. */
private fun String.sortedJson(): String =
    if (startsWith("{")) runCatching { Json.parseToJsonElement(this).sorted().toString() }.getOrDefault(this) else this

private fun JsonElement.sorted(): JsonElement =
    when (this) {
        is JsonObject -> JsonObject(mapValues { it.value.sorted() }.toSortedMap())
        is JsonArray -> JsonArray(map { it.sorted() })
        else -> this
    }

private fun Any?.toJson(): JsonElement =
    when (this) {
        null -> JsonNull
        is Map<*, *> -> JsonObject(entries.associate { it.key.toString() to it.value.toJson() })
        is List<*> -> JsonArray(map { it.toJson() })
        is Boolean -> JsonPrimitive(this)
        is Number -> JsonPrimitive(this)
        else -> JsonPrimitive(toString())
    }
