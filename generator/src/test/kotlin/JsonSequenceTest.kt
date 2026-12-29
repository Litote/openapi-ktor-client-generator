package org.litote.openapi.ktor.client.generator

import com.sun.net.httpserver.HttpExchange
import com.sun.net.httpserver.HttpServer
import io.ktor.client.plugins.logging.LogLevel
import json.sequence.api.client.ClientConfiguration
import json.sequence.api.client.EventsClient
import json.sequence.api.client.LogsClient
import json.sequence.api.model.Event
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.runTest
import org.litote.openapi.ktor.client.generator.adapter.parser.OpenApiSpecificationParser
import org.litote.openapi.ktor.client.generator.domain.DomainTypeSpec
import org.litote.openapi.ktor.client.generator.domain.GenerationSpec
import org.litote.openapi.ktor.client.generator.domain.OperationSpec
import org.litote.openapi.ktor.client.generator.domain.RequestBodyRepresentationSpec
import org.litote.openapi.ktor.client.generator.domain.ResponseEntrySpec
import org.litote.openapi.ktor.client.generator.domain.analyzeModelUsage
import java.net.InetSocketAddress
import java.util.concurrent.CopyOnWriteArrayList
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.seconds

class JsonSequenceTest {
    private val config =
        ApiGeneratorConfiguration(
            openApiFile = "src/test/resources/json-sequences.json",
            outputDirectory = "build/json-sequence-test",
            basePackage = "json.sequence.test",
        )

    private val spec: GenerationSpec by lazy { OpenApiSpecificationParser(config).parse(config.operationFilter) }

    private fun operation(name: String): OperationSpec = spec.clients.flatMap { it.operations }.first { it.name == name }

    private fun successEntry(name: String): ResponseEntrySpec = operation(name).responses.first { it.isSuccess }

    private val eventList = DomainTypeSpec.ListTypeSpec(DomainTypeSpec.ModelReferenceSpec("Event"))

    @Test
    fun `GIVEN ndjson response with itemSchema WHEN parsing THEN body is a json sequence of the item type`() {
        (val isJsonSequence, val bodyType, val contentTypes) = successEntry("ListEvents")

        assertTrue(isJsonSequence)
        assertEquals(eventList, bodyType)
        assertEquals(listOf("application/x-ndjson"), contentTypes)
    }

    @Test
    fun `GIVEN ndjson success and json failure WHEN parsing THEN failure keeps its json body`() {
        (val isJsonSequence, val bodyType) = operation("ListEvents").responses.first { !it.isSuccess }

        assertFalse(isJsonSequence)
        assertEquals(DomainTypeSpec.ModelReferenceSpec("Error"), bodyType)
    }

    @Test
    fun `GIVEN jsonl response with inline itemSchema WHEN parsing THEN item is an inline model and content type is normalized`() {
        (val isJsonSequence, val bodyType, val contentTypes) = successEntry("TailLogs")

        assertTrue(isJsonSequence)
        assertEquals(DomainTypeSpec.ListTypeSpec(DomainTypeSpec.InlineTypeSpec("TailLogsResponseItem")), bodyType)
        assertEquals(listOf("application/jsonl"), contentTypes)
        assertEquals(listOf("TailLogsResponseItem"), operation("TailLogs").inlineModels.map { it.name })
    }

    @Test
    fun `GIVEN json-seq response with array schema WHEN parsing THEN item type is the array items`() {
        (val isJsonSequence, val bodyType) = successEntry("ListRecords")

        assertTrue(isJsonSequence)
        assertEquals(eventList, bodyType)
    }

    @Test
    fun `GIVEN ndjson response with a non array schema WHEN parsing THEN the schema is the item type`() {
        (val isJsonSequence, val bodyType) = successEntry("ListLegacyEvents")

        assertTrue(isJsonSequence)
        assertEquals(eventList, bodyType)
    }

    @Test
    fun `GIVEN media type reference to components mediaTypes WHEN parsing THEN it is resolved and its item model is used`() {
        (val isJsonSequence, val bodyType) = successEntry("StreamMetrics")

        assertTrue(isJsonSequence)
        assertEquals(DomainTypeSpec.ListTypeSpec(DomainTypeSpec.ModelReferenceSpec("Metric")), bodyType)
        assertEquals(setOf("MetricsClient"), analyzeModelUsage(spec)["Metric"])
    }

    @Test
    fun `GIVEN ndjson response without schema WHEN parsing THEN body stays binary`() {
        (val isJsonSequence, val bodyType, val contentTypes) = successEntry("DownloadRaw")

        assertFalse(isJsonSequence)
        assertIs<DomainTypeSpec.BinaryTypeSpec>(bodyType)
        assertEquals(listOf("application/x-ndjson"), contentTypes)
    }

    @Test
    fun `GIVEN ndjson request body with itemSchema WHEN parsing THEN request is a json sequence of the item type`() {
        (val isJsonSequence, val type, val contentTypes, val isRequired) = assertNotNull(operation("ImportEvents").requestBody)

        assertTrue(isJsonSequence)
        assertEquals(eventList, type)
        assertEquals(setOf("application/x-ndjson"), contentTypes)
        assertTrue(isRequired)
    }

    @Test
    fun `GIVEN optional json-seq request body WHEN parsing THEN request is an optional json sequence`() {
        (val isJsonSequence, val contentTypes, val isRequired) = assertNotNull(operation("ReplaceRecords").requestBody)

        assertTrue(isJsonSequence)
        assertEquals(setOf("application/json-seq"), contentTypes)
        assertFalse(isRequired)
    }

    @Test
    fun `GIVEN request body declaring ndjson before json WHEN parsing THEN the json representation is used`() {
        (val isJsonSequence, val type, val contentTypes) = assertNotNull(operation("ImportBatchSequenceFirst").requestBody)

        assertFalse(isJsonSequence)
        assertEquals(eventList, type)
        assertTrue("application/json" in contentTypes)
    }

    @Test
    fun `GIVEN request body declaring json before ndjson WHEN parsing THEN the json representation is used`() {
        (val isJsonSequence, val type) = assertNotNull(operation("ImportBatchJsonFirst").requestBody)

        assertFalse(isJsonSequence)
        assertEquals(eventList, type)
    }

    @Test
    fun `GIVEN request body declaring ndjson and json of the same type WHEN parsing THEN both representations are kept json first`() {
        val expected =
            listOf(
                RequestBodyRepresentationSpec("application/json"),
                RequestBodyRepresentationSpec("application/x-ndjson", isJsonSequence = true),
            )

        assertEquals(expected, operation("ImportBatchSequenceFirst").requestBody?.representations)
        assertEquals(expected, operation("ImportBatchJsonFirst").requestBody?.representations)
    }

    @Test
    fun `GIVEN request body with a single media type WHEN parsing THEN no representation is listed`() {
        assertEquals(emptyList(), operation("ImportEvents").requestBody?.representations)
    }

    @Test
    fun `GIVEN request body whose representations have different types WHEN parsing THEN no representation is listed`() {
        val requestBody = operation("ImportSingleOrSequence").requestBody

        assertEquals(DomainTypeSpec.ModelReferenceSpec("Event"), requestBody?.type)
        assertEquals(emptyList(), requestBody?.representations)
    }

    // Runtime tests of the generated snapshot clients (json-sequence-api), against a local HTTP server.

    private lateinit var server: HttpServer
    private val receivedBodies = CopyOnWriteArrayList<String>()
    private val firstReceivedLine = CompletableDeferred<String>()

    @BeforeTest
    fun startServer() {
        server = HttpServer.create(InetSocketAddress("localhost", 0), 0)
        server.createContext("/events") { exchange ->
            if (exchange.requestMethod == "POST") {
                // The first line is published as soon as it is received, before the end of the body.
                val input = exchange.requestBody
                val firstLine = generateSequence { input.read().takeIf { it >= 0 } }.takeWhile { it != '\n'.code }
                val first =
                    firstLine
                        .map { it.toByte() }
                        .toList()
                        .toByteArray()
                        .decodeToString()
                firstReceivedLine.complete(first)
                receivedBodies.add(first + "\n" + input.readBytes().decodeToString())
                exchange.respond(202, null, "")
            } else {
                exchange.respond(200, "application/x-ndjson", "{\"id\":1,\"type\":\"a\"}\n\n{\"id\":2,\"type\":\"b\"}\r\n")
            }
        }
        server.createContext("/records") { exchange ->
            if (exchange.requestMethod == "PUT") {
                receivedBodies.add(exchange.requestBody.readBytes().decodeToString())
                exchange.respond(204, null, null)
            } else {
                exchange.respond(200, "application/json-seq", "\u001E{\"id\":3,\"type\":\"c\"}\n\u001E{\"id\":4,\"type\":\"d\"}\n")
            }
        }
        server.createContext("/pretty-records") { exchange ->
            exchange.respond(
                200,
                "application/json-seq",
                "\u001E{\n  \"id\": 5,\n  \"type\": \"e\"\n}\n\u001E\n{\"id\":6,\n\"type\":\"f\"}\u001E{\"id\":7,\"type\":\"g\"}",
            )
        }
        server.createContext("/batch") { exchange ->
            receivedBodies.add(exchange.requestHeaders.getFirst("Content-Type") + " " + exchange.requestBody.readBytes().decodeToString())
            exchange.respond(202, null, "")
        }
        server.createContext("/logs") { exchange ->
            exchange.respond(200, "application/jsonl", "{\"level\":\"INFO\",\"message\":\"started\"}")
        }
        server.start()
    }

    @AfterTest
    fun stopServer() {
        server.stop(0)
    }

    private fun HttpExchange.respond(
        status: Int,
        contentType: String?,
        body: String?,
    ) {
        contentType?.let { responseHeaders.add("Content-Type", it) }
        val bytes = body?.encodeToByteArray()
        sendResponseHeaders(status, if (bytes == null) -1 else bytes.size.toLong())
        responseBody.use { output -> bytes?.let { output.write(it) } }
    }

    private fun clientConfiguration(): ClientConfiguration =
        ClientConfiguration(baseUrl = "http://localhost:${server.address.port}/", logLevel = LogLevel.NONE)

    @Test
    fun `GIVEN ndjson response WHEN calling the operation THEN every non blank line is decoded`() =
        runTest {
            val response = EventsClient(clientConfiguration()).listEvents()

            val success = assertIs<EventsClient.ListEventsResponseSuccess>(response)
            assertEquals(listOf(Event(id = 1, type = "a"), Event(id = 2, type = "b")), success.body)
        }

    @Test
    fun `GIVEN ndjson response WHEN calling the streaming variant THEN items are collected from the flow`() =
        runTest {
            val events =
                EventsClient(clientConfiguration()).listEventsStreaming { response ->
                    assertIs<EventsClient.ListEventsStreamingResponseSuccess>(response).body.toList()
                }

            assertEquals(listOf(1L, 2L), events.map { it.id })
        }

    @Test
    fun `GIVEN json-seq response WHEN calling the operation THEN record separators are removed`() =
        runTest {
            val response = EventsClient(clientConfiguration()).listRecords()

            val success = assertIs<EventsClient.ListRecordsResponseSuccess>(response)
            assertEquals(listOf(Event(id = 3, type = "c"), Event(id = 4, type = "d")), success.body)
        }

    @Test
    fun `GIVEN json-seq response with multiline records WHEN calling the operation THEN each record is decoded whole`() =
        runTest {
            val response = EventsClient(clientConfiguration()).listPrettyRecords()

            val success = assertIs<EventsClient.ListPrettyRecordsResponseSuccess>(response)
            assertEquals(listOf(Event(id = 5, type = "e"), Event(id = 6, type = "f"), Event(id = 7, type = "g")), success.body)
        }

    @Test
    fun `GIVEN json-seq response with multiline records WHEN calling the streaming variant THEN each record is emitted whole`() =
        runTest {
            val events =
                EventsClient(clientConfiguration()).listPrettyRecordsStreaming { response ->
                    assertIs<EventsClient.ListPrettyRecordsStreamingResponseSuccess>(response).body.toList()
                }

            assertEquals(listOf(5L, 6L, 7L), events.map { it.id })
        }

    @Test
    fun `GIVEN jsonl response without trailing line feed WHEN calling the operation THEN the last line is decoded`() =
        runTest {
            val response = LogsClient(clientConfiguration()).tailLogs()

            val success = assertIs<LogsClient.TailLogsResponseSuccess>(response)
            assertEquals(listOf(LogsClient.TailLogsResponseItem(level = "INFO", message = "started")), success.body)
        }

    @Test
    fun `GIVEN ndjson request body WHEN calling the operation THEN one json line is sent per item`() =
        runTest {
            val response =
                EventsClient(clientConfiguration()).importEvents(listOf(Event(id = 1, type = "a"), Event(id = 2, type = "b")))

            assertIs<EventsClient.ImportEventsResponseSuccess>(response)
            assertEquals(listOf("{\"id\":1,\"type\":\"a\"}\n{\"id\":2,\"type\":\"b\"}\n"), receivedBodies)
        }

    @Test
    fun `GIVEN request body with json and ndjson representations WHEN calling without content type THEN json is sent`() =
        runTest {
            val response = EventsClient(clientConfiguration()).importBatchSequenceFirst(listOf(Event(id = 1, type = "a")))

            assertIs<EventsClient.ImportBatchSequenceFirstResponseSuccess>(response)
            assertEquals(listOf("application/json [{\"id\":1,\"type\":\"a\"}]"), receivedBodies)
        }

    @Test
    fun `GIVEN request body with json and ndjson representations WHEN choosing ndjson THEN one json line is sent per item`() =
        runTest {
            val response =
                EventsClient(clientConfiguration()).importBatchJsonFirst(
                    listOf(Event(id = 1, type = "a"), Event(id = 2, type = "b")),
                    requestContentType = EventsClient.ImportBatchJsonFirstRequestContentType.APPLICATION_X_NDJSON,
                )

            assertIs<EventsClient.ImportBatchJsonFirstResponseSuccess>(response)
            assertEquals(listOf("application/x-ndjson {\"id\":1,\"type\":\"a\"}\n{\"id\":2,\"type\":\"b\"}\n"), receivedBodies)
        }

    @Test
    fun `GIVEN ndjson request body WHEN calling the flow overload THEN each item is sent as soon as it is emitted`() =
        runTest(timeout = 10.seconds) {
            val items =
                flow {
                    emit(Event(id = 1, type = "a"))
                    // Suspends until the server has received the first item: the body is not buffered until the end of the flow.
                    assertEquals("{\"id\":1,\"type\":\"a\"}", firstReceivedLine.await())
                    emit(Event(id = 2, type = "b"))
                }

            val response = EventsClient(clientConfiguration()).importEvents(items)

            assertIs<EventsClient.ImportEventsResponseSuccess>(response)
            assertEquals(listOf("{\"id\":1,\"type\":\"a\"}\n{\"id\":2,\"type\":\"b\"}\n"), receivedBodies)
        }

    @Test
    fun `GIVEN json-seq request body WHEN calling the flow overload THEN each record starts with a record separator`() =
        runTest {
            val response = EventsClient(clientConfiguration()).replaceRecords(flowOf(Event(id = 3, type = "c")))

            assertIs<EventsClient.ReplaceRecordsResponseSuccess>(response)
            assertEquals(listOf("\u001E{\"id\":3,\"type\":\"c\"}\n"), receivedBodies)
        }

    @Test
    fun `GIVEN request body with json and ndjson representations WHEN calling the flow overload THEN ndjson is sent`() =
        runTest {
            val response = EventsClient(clientConfiguration()).importBatchJsonFirst(flowOf(Event(id = 1, type = "a")))

            assertIs<EventsClient.ImportBatchJsonFirstResponseSuccess>(response)
            assertEquals(listOf("application/x-ndjson {\"id\":1,\"type\":\"a\"}\n"), receivedBodies)
        }

    @Test
    fun `GIVEN json-seq request body WHEN calling the operation THEN each record starts with a record separator`() =
        runTest {
            val response = EventsClient(clientConfiguration()).replaceRecords(listOf(Event(id = 3, type = "c")))

            assertIs<EventsClient.ReplaceRecordsResponseSuccess>(response)
            assertEquals(listOf("\u001E{\"id\":3,\"type\":\"c\"}\n"), receivedBodies)
        }
}
