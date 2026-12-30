package org.litote.openapi.ktor.client.generator

import com.sun.net.httpserver.HttpServer
import kotlinx.coroutines.test.runTest
import org.litote.openapi.ktor.client.generator.adapter.parser.OpenApiSpecificationParser
import org.litote.openapi.ktor.client.generator.domain.DomainTypeSpec
import org.litote.openapi.ktor.client.generator.domain.OperationParameterSpec
import path.parameters.api.client.ClientConfiguration
import path.parameters.api.client.MessageClient
import path.parameters.api.model.ChannelKind
import java.io.File
import java.net.InetAddress
import java.net.InetSocketAddress
import java.util.concurrent.CopyOnWriteArrayList
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * The parameters declared by a path item apply to all its operations. The classes of `path.parameters.api` are the compiled
 * `path-parameters-api` snapshot of `path-parameters.json`.
 */
class PathParametersTest {
    private fun parameters(
        openApiVersion: String,
        operation: String,
    ): List<OperationParameterSpec> {
        val file = File.createTempFile("path-parameters", ".json").apply { deleteOnExit() }
        file.writeText(File("src/test/resources/path-parameters.json").readText().replace("3.0.3", openApiVersion))
        val config = ApiGeneratorConfiguration(openApiFile = file.path)
        return OpenApiSpecificationParser(config)
            .parse(config.operationFilter)
            .clients
            .flatMap { it.operations }
            .first { it.name == operation }
            .parameters
    }

    @Test
    fun `GIVEN parameters declared by the path WHEN parsing THEN the operation has them`() {
        listOf("3.0.3", "3.1.0", "3.2.0").forEach { version ->
            assertEquals(
                listOf("channel_id", "message_id", "locale", "X-Trace"),
                parameters(version, "GetMessage").map { it.originalName },
                version,
            )
        }
    }

    @Test
    fun `GIVEN operation that redeclares parameters of the path WHEN parsing THEN its own declarations are used`() {
        val parameters = parameters("3.0.3", "UpdateMessage")

        assertEquals(listOf("channel_id", "X-Trace", "message_id", "locale", "silent"), parameters.map { it.originalName })
        assertEquals(
            DomainTypeSpec.PrimitiveSpec(DomainTypeSpec.PrimitiveSpec.KindSpec.LONG),
            parameters.first { it.originalName == "message_id" }.type,
        )
        assertTrue(parameters.first { it.originalName == "locale" }.required)
    }

    @Test
    fun `GIVEN parameters declared by the path WHEN calling the generated client THEN they are sent`() =
        runTest {
            val requests =
                requestsOf {
                    getMessage(ChannelKind.PRIVATE_TEAM, "a b", locale = "fr", xTrace = "t1")
                    updateMessage(ChannelKind.GENERAL, messageId = 12, locale = "en")
                }

            assertEquals(
                listOf("/channels/private%2Fteam/messages/a%20b?locale=fr t1", "/channels/general/messages/12?locale=en null"),
                requests,
            )
        }

    @Test
    fun `GIVEN path variables that do not follow a slash WHEN calling the generated client THEN they are replaced`() =
        runTest {
            assertEquals(listOf("/acme/files/report.pdf null"), requestsOf { getFile(tenant = "acme", name = "report", ext = "pdf") })
        }

    /** The URI and the `X-Trace` header of each request sent by [block]. */
    private suspend fun requestsOf(block: suspend MessageClient.() -> Unit): List<String> {
        val requests = CopyOnWriteArrayList<String>()
        val server = HttpServer.create(InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0)
        server.createContext("/") { exchange ->
            requests += "${exchange.requestURI} ${exchange.requestHeaders.getFirst("X-Trace")}"
            exchange.sendResponseHeaders(204, -1)
            exchange.close()
        }
        server.start()
        try {
            MessageClient(ClientConfiguration(baseUrl = "http://localhost:${server.address.port}/")).block()
        } finally {
            server.stop(0)
        }
        return requests.toList()
    }
}
