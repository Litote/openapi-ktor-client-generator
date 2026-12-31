package org.litote.openapi.ktor.client.generator.conformance

import com.sun.net.httpserver.HttpServer
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import java.net.InetAddress
import java.net.InetSocketAddress
import java.net.URLDecoder
import java.util.concurrent.CopyOnWriteArrayList

/** The request received by the server, before any decoding other than the one of the body. */
internal class ReceivedRequest(
    val method: String,
    val rawPath: String,
    rawQuery: String?,
    /** The names are in lowercase. */
    val headers: Map<String, List<String>>,
    val body: String,
) {
    val query: List<Pair<String, String>> = parsePairs(rawQuery.orEmpty())

    val cookies: Map<String, String> =
        headers["cookie"]
            .orEmpty()
            .flatMap { it.split(';') }
            .associate { it.substringBefore('=').trim() to decodeUrl(it.substringAfter('=')) }

    val contentType: String? = headers["content-type"]?.first()

    val mediaType: String? = contentType?.substringBefore(';')?.trim()

    /** The fields of an URL encoded or multipart form. */
    val formFields: List<Pair<String, String>> by lazy {
        val boundary = contentType?.substringAfter("boundary=", "")?.trim('"')
        if (boundary.isNullOrEmpty()) parsePairs(body) else parseParts(boundary)
    }

    private fun parseParts(boundary: String): List<Pair<String, String>> =
        body.split("--$boundary").drop(1).dropLast(1).map { part ->
            val name = Regex("name=\"?([^\";\r\n]+)").find(part)?.groupValues?.get(1)
            name.orEmpty() to part.substringAfter("\r\n\r\n").removeSuffix("\r\n")
        }

    companion object {
        fun decodeUrl(text: String): String = URLDecoder.decode(text, Charsets.UTF_8)

        private fun parsePairs(text: String): List<Pair<String, String>> =
            text.split('&').filter { it.isNotEmpty() }.map { decodeUrl(it.substringBefore('=')) to decodeUrl(it.substringAfter('=', "")) }
    }
}

/** The response of the server, without body when [body] is null. */
internal class SentResponse(
    val status: Int = 204,
    val headers: Map<String, String> = emptyMap(),
    val body: String? = null,
)

/** Records the requests and answers to all of them with [response], an empty one by default. */
internal class RecordingServer : AutoCloseable {
    @Volatile
    var response: (ReceivedRequest) -> SentResponse = { SentResponse() }

    private val server =
        HttpServer.create(InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0).apply {
            createContext("/") { exchange ->
                val request =
                    ReceivedRequest(
                        method = exchange.requestMethod.lowercase(),
                        rawPath = exchange.requestURI.rawPath,
                        rawQuery = exchange.requestURI.rawQuery,
                        headers = exchange.requestHeaders.entries.associate { it.key.lowercase() to it.value.toList() },
                        body = exchange.requestBody.readAllBytes().decodeToString(),
                    )
                requests += request
                val sent = response(request)
                val body = sent.body?.encodeToByteArray()
                sent.headers.forEach { [name, value] -> exchange.responseHeaders[name] = value }
                // The length is -1 without body: 0 would start a chunked one.
                exchange.sendResponseHeaders(sent.status, body?.size?.toLong()?.takeIf { it > 0 } ?: -1)
                if (body != null && body.isNotEmpty()) exchange.responseBody.write(body)
                exchange.close()
            }
            start()
        }

    val requests = CopyOnWriteArrayList<ReceivedRequest>()
    val baseUrl: String = "http://localhost:${server.address.port}/"

    override fun close() = server.stop(0)
}

/** The differences between two JSON values: `1` and `1.0` are the same number. */
internal fun differences(
    expected: JsonElement?,
    actual: JsonElement?,
    path: String = "",
): List<String> =
    when {
        expected is JsonObject && actual is JsonObject -> {
            (expected.keys + actual.keys).flatMap { differences(expected[it], actual[it], "$path/$it") }
        }

        expected is JsonArray && actual is JsonArray && expected.size == actual.size -> {
            expected.indices.flatMap { differences(expected[it], actual[it], "$path/$it") }
        }

        expected == actual || areSameNumbers(expected, actual) -> {
            emptyList()
        }

        else -> {
            listOf("${path.ifEmpty { "/" }}: expected ${expected ?: "nothing"}, received ${actual ?: "nothing"}")
        }
    }

private fun areSameNumbers(
    expected: JsonElement?,
    actual: JsonElement?,
): Boolean {
    val values = listOf(expected, actual).map { (it as? JsonPrimitive)?.takeIf { value -> !value.isString && value != JsonNull } }
    val numbers = values.map { it?.content?.toBigDecimalOrNull() ?: return false }
    return numbers[0].compareTo(numbers[1]) == 0
}
