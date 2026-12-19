package org.litote.openapi.ktor.client.generator

import com.sun.net.httpserver.HttpExchange
import com.sun.net.httpserver.HttpServer
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.sse.SSEClientException
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.runTest
import org.litote.openapi.ktor.client.generator.adapter.parser.OpenApiSpecificationParser
import org.litote.openapi.ktor.client.generator.domain.DomainTypeSpec
import org.litote.openapi.ktor.client.generator.domain.GenerationSpec
import org.litote.openapi.ktor.client.generator.domain.OperationSpec
import org.litote.openapi.ktor.client.generator.domain.SseEventSpec
import org.litote.openapi.ktor.client.generator.domain.analyzeModelUsage
import sse.api.client.ChatClient
import sse.api.client.ClientConfiguration
import sse.api.client.MessagesClient
import sse.api.client.NotificationsClient
import sse.api.client.RawClient
import sse.api.client.TicksClient
import sse.api.model.Notification
import sse.api.model.Problem
import sse.api.model.Prompt
import sse.api.model.Tick
import java.net.InetSocketAddress
import java.util.concurrent.CopyOnWriteArrayList
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue
import kotlin.test.fail

class SseEventsTest {
    private val config =
        ApiGeneratorConfiguration(
            openApiFile = "src/test/resources/sse-events.json",
            outputDirectory = "build/sse-events-test",
            basePackage = "sse.test",
        )

    private val spec: GenerationSpec by lazy { OpenApiSpecificationParser(config).parse(config.operationFilter) }

    private fun operation(name: String): OperationSpec = spec.clients.flatMap { it.operations }.first { it.name == name }

    private val string = DomainTypeSpec.PrimitiveSpec(DomainTypeSpec.PrimitiveSpec.KindSpec.STRING)

    @Test
    fun `GIVEN event stream without item schema WHEN parsing THEN no event kind is described`() {
        val operation = operation("StreamRaw")

        assertTrue(operation.isSse)
        assertEquals(emptyList(), operation.sseEvents)
    }

    @Test
    fun `GIVEN item schema with oneOf on event const WHEN parsing THEN each event kind has its data type`() {
        val operation = operation("StreamNotifications")

        assertEquals(
            listOf(
                SseEventSpec("created", DomainTypeSpec.ModelReferenceSpec("Notification"), isJsonData = true),
                SseEventSpec("deleted", DomainTypeSpec.InlineTypeSpec("StreamNotificationsDeletedData"), isJsonData = true),
                SseEventSpec("ping", string, isJsonData = false),
            ),
            operation.sseEvents,
        )
        assertEquals(listOf("StreamNotificationsDeletedData"), operation.inlineModels.map { it.name })
    }

    @Test
    fun `GIVEN item schema without oneOf whose data is a reference WHEN parsing THEN a single event kind decodes json`() {
        assertEquals(
            listOf(SseEventSpec(null, DomainTypeSpec.ModelReferenceSpec("Tick"), isJsonData = true)),
            operation("StreamTicks").sseEvents,
        )
    }

    @Test
    fun `GIVEN oneOf with a single value enum and a variant without event WHEN parsing THEN the latter matches other events`() {
        assertEquals(
            listOf(
                SseEventSpec("error", DomainTypeSpec.ModelReferenceSpec("Problem"), isJsonData = true),
                SseEventSpec(null, string, isJsonData = false),
            ),
            operation("StreamMessages").sseEvents,
        )
    }

    @Test
    fun `GIVEN schemas referenced only by event data WHEN parsing THEN they are generated and used by their client`() {
        assertTrue(spec.models.map { it.name }.containsAll(listOf("Notification", "Tick", "Problem")))
        val usage = analyzeModelUsage(spec)
        assertEquals(setOf("NotificationsClient"), usage["Notification"])
        assertEquals(setOf("TicksClient"), usage["Tick"])
        assertEquals(setOf("MessagesClient"), usage["Problem"])
    }

    // Runtime tests of the generated snapshot clients (sse-api), against a local HTTP server.

    private lateinit var server: HttpServer
    private val receivedQueries = CopyOnWriteArrayList<String?>()
    private val receivedRequests = CopyOnWriteArrayList<String>()

    @BeforeTest
    fun startServer() {
        server = HttpServer.create(InetSocketAddress("localhost", 0), 0)
        server.createContext("/raw") { exchange ->
            receivedQueries.add(exchange.requestURI.query)
            exchange.respondEvents("data: hello\n\n")
        }
        server.createContext("/notifications") { exchange ->
            receivedQueries.add(exchange.requestURI.query)
            if (exchange.requestURI.query == "since=-1") {
                exchange.sendResponseHeaders(500, -1)
                exchange.close()
            } else {
                exchange.respondEvents(
                    "id: 1\nevent: created\ndata: {\"id\":1,\"message\":\"hi\"}\n\n" +
                        "event: deleted\ndata: {\"id\":1}\n\n" +
                        "event: ping\ndata: \n\n" +
                        "event: renamed\ndata: x\n\n",
                )
            }
        }
        server.createContext("/chat") { exchange ->
            receivedRequests.add(exchange.requestMethod + " " + exchange.requestBody.readBytes().decodeToString())
            exchange.respondEvents("data: Hello\n\ndata: world\n\n")
        }
        server.createContext("/ticks") { exchange ->
            exchange.respondEvents("data: {\"value\":1.5}\n\nevent: tick\ndata: {\"value\":2.0}\n\n")
        }
        server.createContext("/messages") { exchange ->
            exchange.respondEvents("event: error\ndata: {\"title\":\"boom\"}\n\ndata: plain text\n\n")
        }
        server.start()
    }

    @AfterTest
    fun stopServer() {
        server.stop(0)
    }

    private fun HttpExchange.respondEvents(body: String) {
        responseHeaders.add("Content-Type", "text/event-stream")
        val bytes = body.encodeToByteArray()
        sendResponseHeaders(200, bytes.size.toLong())
        responseBody.use { it.write(bytes) }
    }

    private fun clientConfiguration(): ClientConfiguration =
        ClientConfiguration(
            baseUrl = "http://localhost:${server.address.port}/",
            logLevel = LogLevel.NONE,
            exceptionLogger = { fail("unexpected exception: $this") },
        )

    @Test
    fun `GIVEN sse operation without item schema WHEN calling it THEN the session receives the events`() =
        runTest {
            val data = mutableListOf<String?>()

            RawClient(clientConfiguration()).streamRaw(channel = "news") {
                incoming.collect { data.add(it.data) }
            }

            assertEquals(listOf<String?>("hello"), data)
            assertEquals(listOf<String?>("channel=news"), receivedQueries)
        }

    @Test
    fun `GIVEN named event kinds WHEN collecting the flow THEN each event is decoded by its event field`() =
        runTest {
            val events = NotificationsClient(clientConfiguration()).streamNotifications(since = 5).toList()

            assertEquals(
                listOf(
                    NotificationsClient.StreamNotificationsEvent.Created(Notification(id = 1, message = "hi"), id = "1"),
                    NotificationsClient.StreamNotificationsEvent.Deleted(
                        NotificationsClient.StreamNotificationsDeletedData(id = 1),
                        id = "1",
                    ),
                    NotificationsClient.StreamNotificationsEvent.Ping("", id = "1"),
                    NotificationsClient.StreamNotificationsEvent.Unknown("x", event = "renamed", id = "1"),
                ),
                events,
            )
            assertEquals(listOf<String?>("since=5"), receivedQueries)
        }

    @Test
    fun `GIVEN a single event kind WHEN collecting the flow THEN data is decoded and the event field kept`() =
        runTest {
            val events = TicksClient(clientConfiguration()).streamTicks().toList()

            assertEquals(
                listOf(
                    TicksClient.StreamTicksEvent(Tick(value = 1.5)),
                    TicksClient.StreamTicksEvent(Tick(value = 2.0), event = "tick"),
                ),
                events,
            )
        }

    @Test
    fun `GIVEN a kind without event name WHEN collecting the flow THEN it receives the other events`() =
        runTest {
            val events = MessagesClient(clientConfiguration()).streamMessages().toList()

            assertEquals(
                listOf(
                    MessagesClient.StreamMessagesEvent.Error(Problem(title = "boom")),
                    MessagesClient.StreamMessagesEvent.Default("plain text"),
                ),
                events,
            )
        }

    @Test
    fun `GIVEN post sse operation with a body WHEN calling it with a block THEN method and body are sent`() =
        runTest {
            val data = mutableListOf<String?>()

            ChatClient(clientConfiguration()).streamChat(Prompt(text = "hi")) {
                incoming.collect { data.add(it.data) }
            }

            assertEquals(listOf<String?>("Hello", "world"), data)
            assertEquals(listOf("POST {\"text\":\"hi\"}"), receivedRequests)
        }

    @Test
    fun `GIVEN post sse operation with a body WHEN collecting the typed flow THEN method and body are sent`() =
        runTest {
            val events = ChatClient(clientConfiguration()).streamChat(Prompt(text = "hi")).toList()

            assertEquals(listOf("Hello", "world"), events.map { it.data })
            assertEquals(listOf("POST {\"text\":\"hi\"}"), receivedRequests)
        }

    @Test
    fun `GIVEN an error response WHEN collecting the flow THEN the collection throws`() =
        runTest {
            assertFailsWith<SSEClientException> {
                NotificationsClient(clientConfiguration()).streamNotifications(since = -1).first()
            }
        }
}
