package org.litote.openapi.ktor.client.generator.conformance

import io.ktor.utils.io.ByteReadChannel
import io.ktor.utils.io.toByteArray
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.toList
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import java.io.File
import kotlin.coroutines.cancellation.CancellationException
import kotlin.reflect.KType
import kotlin.reflect.full.memberProperties

private const val NULL_BODY = "null body"
private const val EVENT_STREAM = "text/event-stream"
private const val RAW_CONTENT = "raw é content"
private const val RECORD_SEPARATOR = '\u001e'

/** The status codes whose responses have no body. */
private val emptyStatuses = setOf(204, 205, 304)

/** The headers managed by the HTTP server or client, and the media type. */
private val managedHeaders =
    setOf("connection", "content-encoding", "content-length", "content-type", "date", "transfer-encoding", "upgrade")

/**
 * Calls the clients generated in a package from a specification, with a local server that answers with each declared response, and
 * compares the result of the function with the data sent by the server. The server-sent events are not covered.
 */
internal class ResponseConformance(
    specFile: File,
    basePackage: String,
) : Conformance {
    private val document = SpecDocument.read(specFile)
    private val requestValidator = SchemaValidator(document)
    private val responseValidator = SchemaValidator(document, isResponse = true)
    private val server = RecordingServer()
    private val clients = GeneratedClients(basePackage, server.baseUrl)

    override val operations: List<SpecOperation> =
        document.operations.filterNot { operation -> operation.isDeprecated || operation.responses.any { EVENT_STREAM in it.content } }

    override fun close() = server.close()

    override suspend fun problems(operation: SpecOperation): List<String> =
        clients.functions(operation).flatMap { function ->
            operation.responses.flatMap { response ->
                val status = operation.statusCode(response)
                if (status == null) emptyList() else problems(operation, function, response, status)
            }
        }

    private suspend fun problems(
        operation: SpecOperation,
        function: GeneratedFunction,
        response: SpecResponse,
        status: Int,
    ): List<String> {
        val call = Call(operation, function, response, status)
        val requiredProblems = call.problems(SampleValues(document, onlyRequired = true, isResponse = true), "required only")
        val problems = mutableListOf<String>()
        if (response.content.values.any { SampleValues(document).isNullable(it["schema"]) }) {
            problems += call.problems(SampleValues(document, isResponse = true), NULL_BODY)
        }
        var variant = 0
        do {
            val samples = SampleValues(document, variant, isResponse = true)
            problems += call.problems(samples, "variant $variant")
            variant++
        } while (variant < minOf(maxOf(samples.variantCount, response.content.size), MAX_VARIANTS))
        return requiredProblems + problems
    }

    /** A status code for which [response] is the declared one, or null when there is none. */
    private fun SpecOperation.statusCode(response: SpecResponse): Int? {
        val declared = responses.map { it.status.uppercase() }
        val hasSuccess = declared.any { it.startsWith("2") }
        val status = response.status.uppercase()
        return when {
            status == "DEFAULT" && !hasSuccess -> 210
            status == "DEFAULT" -> listOf(5, 4).firstOrNull { "${it}XX" !in declared }?.let { it * 100 + 10 }
            status.endsWith("XX") -> (10..99).map { status.first().digitToInt() * 100 + it }.first { "$it" !in declared }
            else -> status.toIntOrNull()?.takeIf { it in 200..599 }
        }
    }

    /** The response read by a generated function: the content of its body can only be read during the call. */
    private class ReadResponse(
        val value: Any,
        val bodyType: KType?,
        val body: Any?,
    )

    /** The calls of a function answered with a declared response. */
    private inner class Call(
        private val operation: SpecOperation,
        private val function: GeneratedFunction,
        private val response: SpecResponse,
        private val status: Int,
    ) {
        /** The HTTP client follows the redirections, so that the function never reads them: they are sent without `Location`. */
        private val isRedirection = status in 300..399
        private val hasBody = status !in emptyStatuses && operation.method != "head"

        suspend fun problems(
            samples: SampleValues,
            case: String,
        ): List<String> {
            val arguments =
                SampleArguments(
                    document,
                    requestValidator,
                    clients,
                    operation,
                    function,
                    SampleValues(document, onlyRequired = true),
                    isRequiredOnly = true,
                )
            val expected = ExpectedResponse(samples, isNull = case == NULL_BODY)
            var streamed: ReadResponse? = null
            server.response = expected::send
            clients.exceptions.clear()
            val problems =
                try {
                    val result = function.call(arguments.create { streamed = read(it) })
                    expected.check(streamed ?: read(result))
                } catch (exception: CancellationException) {
                    throw exception
                } catch (exception: Exception) {
                    listOf("Failure: ${exception.message?.lines()?.first()}")
                }
            return problems.map { "${function.label}, ${response.status}, $case: $it" }
        }

        /** The body sent by the server and the one expected in the result of the function. */
        private inner class ExpectedResponse(
            private val samples: SampleValues,
            private val isNull: Boolean,
        ) {
            private val invalidSamples = mutableListOf<String>()
            private var json: JsonElement? = null
            private var text: String? = null
            private val headers: Map<String, String> =
                response.headers
                    .filterKeys { it.lowercase() !in managedHeaders && !(isRedirection && it.equals("Location", ignoreCase = true)) }
                    .mapNotNull { [name, header] ->
                        val value = samples.create(header["schema"]) { "s$it x" }?.takeIf { it is JsonPrimitive || it is JsonArray }
                        value?.let { name to if (it is JsonArray) it.joinToString(",") { item -> item.asText() } else it.asText() }
                    }.toMap()

            fun send(request: ReceivedRequest): SentResponse {
                val entry = if (hasBody) acceptedContent(request) else null
                if (entry == null) return SentResponse(status, headers)
                val [mediaType, content] = entry
                val type = mediaType.substringBefore(';').trim()
                text = if (type.isStructured()) structuredText(type, content) else RAW_CONTENT
                val contentType = if (type == "*/*") "application/json" else mediaType.replace("*", "test")
                return SentResponse(status, headers + ("Content-Type" to contentType), text)
            }

            /** One of the declared media types that the client accepts, or one of the declared ones when it accepts none. */
            private fun acceptedContent(request: ReceivedRequest): Map.Entry<String, JsonObject>? {
                val accepted =
                    request.headers["accept"]
                        .orEmpty()
                        .flatMap { it.split(',') }
                        .map { it.substringBefore(';').trim() }
                val entries = response.content.entries.toList()
                val candidates = entries.filter { it.key.substringBefore(';').trim() in accepted }.ifEmpty { entries }
                return if (candidates.isEmpty()) null else candidates[samples.index % candidates.size]
            }

            private fun structuredText(
                type: String,
                content: JsonObject,
            ): String? {
                val schema = content["schema"] ?: content["itemSchema"] ?: return null
                val value = (if (isNull) JsonNull else samples.create(schema)) ?: return null
                invalidSamples += responseValidator.validate(schema, value).map { "Invalid sample: $it" }
                if (type !in sequenceTypes) {
                    json = value
                    return value.toString()
                }
                val items = if (document.resolve(schema).text("type") == "array") value as JsonArray else JsonArray(listOf(value, value))
                json = items
                val prefix = if (type == "application/json-seq") "$RECORD_SEPARATOR" else ""
                return items.joinToString("") { "$prefix$it\n" }
            }

            fun check(read: ReadResponse?): List<String> {
                val exception = clients.exceptions.firstOrNull()
                val isSuccess = status in 200..299
                return invalidSamples +
                    when {
                        exception != null -> {
                            listOf("Not read: ${exception.message?.lines()?.first()} (${exception::class.simpleName})")
                        }

                        read == null -> {
                            listOf("No response")
                        }

                        !(if (isSuccess) clients.isSuccess(read.value) else clients.isFailure(read.value)) -> {
                            listOf("Status $status read as ${read.value::class.simpleName}")
                        }

                        else -> {
                            checkBody(read) + checkHeaders(read)
                        }
                    }
            }

            private fun checkBody(read: ReadResponse): List<String> {
                val expected = text ?: return emptyList()
                val type = read.bodyType
                return when {
                    type == null || type.classifier == Unit::class -> listOf("Body not read: ${response.content.keys}")
                    read.body is ByteArray -> differences(JsonPrimitive(expected), JsonPrimitive(read.body.decodeToString()))
                    json == null -> differences(JsonPrimitive(expected), JsonPrimitive(read.body.toString()))
                    else -> differences(json, clients.encode(type, read.body).only(json))
                }.map { "Body $it" }
            }

            private fun checkHeaders(read: ReadResponse): List<String> {
                val properties = read.value::class.memberProperties.associateBy { it.name.normalized() }
                return headers.mapNotNull { [name, value] ->
                    val property = properties["${name.normalized()}header"] ?: properties[name.normalized()]
                    val actual = property?.call(read.value)
                    when {
                        property == null -> "Header not generated: $name"
                        actual?.toString() != value -> "Header $name: $actual instead of $value"
                        else -> null
                    }
                }
            }
        }
    }

    private suspend fun read(response: Any?): ReadResponse? {
        if (response == null) return null
        val property = response::class.memberProperties.firstOrNull { it.name == "body" } ?: return ReadResponse(response, null, null)
        val type = property.returnType
        return when (val body = property.call(response)) {
            is ByteReadChannel -> ReadResponse(response, type, body.toByteArray())
            is Flow<*> -> ReadResponse(response, type, body.toList())
            else -> ReadResponse(response, type, body)
        }
    }
}

/** This value without the properties that [sent] does not have: the generated classes give them their default value. */
private fun JsonElement.only(sent: JsonElement?): JsonElement =
    when (this) {
        is JsonObject if sent is JsonObject -> JsonObject(filterKeys { it in sent }.mapValues { [key, value] -> value.only(sent[key]) })
        is JsonArray if sent is JsonArray && sent.size == size -> JsonArray(mapIndexed { index, value -> value.only(sent[index]) })
        else -> this
    }
