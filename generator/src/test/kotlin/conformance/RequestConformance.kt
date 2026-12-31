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
import kotlin.reflect.KClass
import kotlin.reflect.KParameter

private const val URL_ENCODED = "application/x-www-form-urlencoded"
private const val MULTIPART = "multipart/form-data"
private const val MAX_VARIANTS = 30
private val formTypes = setOf(URL_ENCODED, MULTIPART)

/** OpenAPI ignores the header parameters with these names. */
private val ignoredHeaders = setOf("accept", "content-type", "authorization")
private val yamlTypes = setOf("application/yaml", "application/x-yaml")
private val sequenceTypes = setOf("application/x-ndjson", "application/jsonl", "application/json-seq")

/**
 * Calls the clients generated in a package from a specification, and compares the requests received by a local server with this
 * specification.
 */
internal class RequestConformance(
    specFile: File,
    basePackage: String,
) : AutoCloseable {
    private val document = SpecDocument.read(specFile)
    private val validator = SchemaValidator(document)
    private val server = RecordingServer()
    private val clients = GeneratedClients(basePackage, server.baseUrl)
    private val securitySchemes = document.root["components"].asObject()["securitySchemes"].asObject()

    val operations: List<SpecOperation> = document.operations.filterNot { it.isDeprecated }

    override fun close() = server.close()

    /** The problems of the requests of an operation, empty when they all follow the specification. */
    suspend fun problems(operation: SpecOperation): List<String> {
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

    private fun KParameter.enumConstants(): Array<out Any>? =
        (type.classifier as? KClass<*>)?.takeIf { name == "requestContentType" }?.java?.enumConstants

    private suspend fun problems(
        operation: SpecOperation,
        function: GeneratedFunction,
        samples: SampleValues,
        case: String,
    ): List<String> {
        val call = SampleCall(operation, function, samples, isRequiredOnly = case.startsWith("required"))
        server.requests.clear()
        clients.exceptions.clear()
        val problems =
            try {
                val arguments = call.arguments()
                val failure = runCatching { function.call(arguments) }.exceptionOrNull()
                if (failure is CancellationException) throw failure
                val request = server.requests.singleOrNull()
                if (request == null) {
                    listOf("${server.requests.size} requests received, ${failure ?: clients.exceptions.firstOrNull()}")
                } else {
                    call.check(request)
                }
            } catch (exception: IllegalArgumentException) {
                // SerializationException included: the Kotlin type cannot hold the value.
                listOf("Value refused: ${exception.message?.lines()?.first()}")
            }
        return (call.problems + problems).map { "${function.label}, $case: $it" }
    }

    /** A call of a function with sample values, and the request it must send. */
    private inner class SampleCall(
        private val operation: SpecOperation,
        private val function: GeneratedFunction,
        private val samples: SampleValues,
        private val isRequiredOnly: Boolean,
    ) {
        val problems = mutableListOf<String>()
        private val values = mutableMapOf<SpecParameter, JsonElement>()
        private var bodyType: String? = null
        private var body: JsonElement? = null

        fun arguments(): Map<KParameter, Any?> {
            val arguments = mutableMapOf<KParameter, Any?>()
            val remaining = function.parameters.associateBy { it.name.orEmpty().normalized() }.toMutableMap()
            remaining.remove("block")?.let { arguments[it] = noOpBlock }
            remaining.remove("requestcontenttype")?.let { parameter ->
                val constants = parameter.enumConstants().orEmpty()
                arguments[parameter] = constants[samples.index % constants.size]
            }
            addBody(remaining, arguments)
            operation.parameters.filter { it.isGenerated }.forEach { parameter ->
                val name = parameter.name.normalized()
                val target = remaining.remove(name) ?: remaining.remove("${name}parameter")
                if (target == null) {
                    if (parameter.location != "header" || parameter.name.lowercase() !in ignoredHeaders) {
                        problems += "Parameter not generated: ${parameter.name} in ${parameter.location}"
                    }
                } else if (parameter.isRequired || !isRequiredOnly) {
                    addParameter(parameter, target, arguments)
                }
            }
            remaining.keys.forEach { problems += "Unknown parameter generated: $it" }
            return arguments
        }

        private fun addParameter(
            parameter: SpecParameter,
            target: KParameter,
            arguments: MutableMap<KParameter, Any?>,
        ) {
            // A header holds only ASCII characters, and a comma separates the items of a list.
            val value =
                if (parameter.location ==
                    "header"
                ) {
                    samples.create(parameter.schema) { "s$it x" }
                } else {
                    samples.create(parameter.schema)
                }
            if (value == null) return
            problems += validator.validate(parameter.schema ?: EMPTY_OBJECT, value).map { "Invalid sample of ${parameter.name}: $it" }
            values[parameter] = value
            arguments[target] = clients.decode(target.type, value)
        }

        private fun addBody(
            remaining: MutableMap<String, KParameter>,
            arguments: MutableMap<KParameter, Any?>,
        ) {
            val form = remaining["form"]?.takeIf { operation.bodies.keys.any { it in formTypes } }
            val target = form ?: remaining["request"]?.takeIf { operation.bodies.isNotEmpty() }
            if (target == null) {
                if (operation.bodies.any { [type, content] ->
                        if (type in formTypes) hasFields(content) else isDescribed(type, content)
                    }
                ) {
                    problems += "Body not generated: ${operation.bodies.keys}"
                }
                return
            }
            remaining.remove(target.name)
            if (isRequiredOnly && !operation.isBodyRequired && target.isOptional) return
            val candidates = operation.bodies.filterKeys { (it in formTypes) == (form != null) }
            val [mediaType, content] = candidates.entries.firstOrNull { it.key.isStructured() } ?: candidates.entries.first()
            if (form == null && !mediaType.isStructured()) {
                body = JsonPrimitive(FILE_CONTENT)
                arguments[target] = if (target.type.classifier == String::class) FILE_CONTENT else FILE_CONTENT.encodeToByteArray()
                return
            }
            val schema = content["schema"] ?: content["itemSchema"] ?: EMPTY_OBJECT
            val isSequence = mediaType in sequenceTypes && document.resolve(schema).text("type") != "array"
            val value = if (form == null) samples.create(schema) else formValue(schema)
            if (value == null) return
            problems += validator.validate(schema, value).map { "Invalid sample of the body: $it" }
            body = if (isSequence) JsonArray(listOf(value)) else value
            bodyType = mediaType
            arguments[target] =
                if (form == null) {
                    clients.decode(target.type, body ?: value)
                } else {
                    clients.decodeForm(target.type, value.asObject().mapKeys { it.key.normalized() })
                }
        }

        /** A JSON body needs a schema, unlike the raw ones. */
        private fun isDescribed(
            mediaType: String,
            content: JsonObject,
        ): Boolean = "schema" in content || "itemSchema" in content || !mediaType.isStructured()

        private fun String.isStructured(): Boolean = this == "*/*" || this in yamlTypes || this in sequenceTypes || endsWith("json")

        /** A form that declares no field is not generated. */
        private fun hasFields(form: JsonObject): Boolean = document.resolve(form["schema"])["properties"].asObject().isNotEmpty()

        /** A sample of a form, whose files all have the same content. */
        private fun formValue(schema: JsonElement): JsonElement? {
            val properties = document.resolve(schema)["properties"].asObject()
            return samples.create(schema)?.let { value ->
                JsonObject(
                    value.asObject().mapValues { [name, field] ->
                        val property = document.resolve(properties[name])
                        when {
                            property.isFile() -> JsonPrimitive(FILE_CONTENT)
                            document.resolve(property["items"]).isFile() -> JsonArray(field.asList().map { JsonPrimitive(FILE_CONTENT) })
                            else -> field
                        }
                    },
                )
            }
        }

        private fun JsonObject.isFile(): Boolean = text("type") == "string" && text("format") == "binary"

        fun check(request: ReceivedRequest): List<String> =
            buildList {
                if (request.method != operation.method) add("Method ${request.method} instead of ${operation.method}")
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
                    .fold(operation.path) { path, [parameter, value] -> path.replace("{${parameter.name}}", parameter.delimited(value)) }
            val actual = request.rawPath.split('/').joinToString("/") { ReceivedRequest.decodeUrl(it.replace("+", "%2B")) }
            val segmentCount = operation.path.count { it == '/' }
            return listOfNotNull(
                "Path $actual instead of $expected".takeIf { actual != expected },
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
                    val expected = parameter.delimited(value)
                    "Cookie ${parameter.name}: $actual instead of $expected".takeIf { actual != expected }
                }

        private fun checkBody(request: ReceivedRequest): List<String> {
            val expected = body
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

private fun JsonElement.asText(): String = (this as? JsonPrimitive)?.content ?: toString()

/** The value of a parameter sent as a single text. */
private fun SpecParameter.delimited(value: JsonElement): String =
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
