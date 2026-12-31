package org.litote.openapi.ktor.client.generator

import binary.api.client.ClientConfiguration
import binary.api.client.DefaultFilesClient
import binary.api.client.FilesClient
import io.ktor.http.Headers
import kotlinx.coroutines.test.runTest
import org.litote.openapi.ktor.client.generator.conformance.RecordingServer
import org.litote.openapi.ktor.client.generator.conformance.SentResponse
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertSame
import kotlin.test.assertTrue

class UnknownFailureTest {
    private val server = RecordingServer()
    private val logged = mutableListOf<Throwable>()
    private val client =
        DefaultFilesClient(ClientConfiguration(baseUrl = server.baseUrl, exceptionLogger = { logged.add(this) }))

    @AfterTest
    fun close() = server.close()

    private fun respond(
        status: Int,
        contentType: String,
        body: String?,
    ) {
        server.response = { SentResponse(status, mapOf("Content-Type" to contentType, "X-Request-Id" to "42"), body) }
    }

    private suspend fun download() = assertIs<FilesClient.DownloadFileResponseUnknownFailure>(client.downloadFile("1"))

    private suspend fun downloadStreaming() =
        assertIs<FilesClient.DownloadFileStreamingResponseUnknownFailure>(client.downloadFileStreaming("1") { it })

    @Test
    fun `GIVEN an undeclared status WHEN calling the operation THEN the failure has the status and the raw body`() =
        runTest {
            respond(503, "text/plain; charset=ISO-8859-1", "maintenance")

            val failure = download()
            val streamingFailure = downloadStreaming()

            assertEquals(503, failure.statusCode)
            assertEquals("maintenance", failure.rawBody)
            assertEquals("42", failure.headers["X-Request-Id"])
            assertNull(failure.cause)
            assertEquals(503, streamingFailure.statusCode)
            assertEquals("maintenance", streamingFailure.rawBody)
            assertNull(streamingFailure.cause)
            assertEquals(emptyList(), logged)
        }

    @Test
    fun `GIVEN an undeclared status without body WHEN calling the operation THEN the raw body is null`() =
        runTest {
            respond(503, "text/plain", null)

            assertNull(download().rawBody)
        }

    @Test
    fun `GIVEN a large body WHEN calling the operation THEN only the streaming variant truncates it`() =
        runTest {
            val body = "0123456789".repeat(150_000)
            respond(503, "text/plain", body)

            assertEquals(body, download().rawBody)
            val streamedBody = assertNotNull(downloadStreaming().rawBody)
            assertTrue(streamedBody.length in 1_048_576..<1_100_000, "${streamedBody.length}")
            assertTrue(body.startsWith(streamedBody))
        }

    @Test
    fun `GIVEN an unknown charset WHEN calling the operation THEN the raw body is read as UTF-8`() =
        runTest {
            respond(503, "text/plain; charset=unknown", "maintenance")

            val failure = download()

            assertEquals(503, failure.statusCode)
            assertEquals("maintenance", failure.rawBody)
        }

    @Test
    fun `GIVEN an unreadable body WHEN calling the operation THEN the failure has the actual status and the cause`() =
        runTest {
            respond(404, "text/html", "<html>")

            val failure = download()
            val streamingFailure = downloadStreaming()

            assertEquals(404, failure.statusCode)
            assertEquals("<html>", failure.rawBody)
            assertEquals("42", failure.headers["X-Request-Id"])
            assertSame(logged.first(), failure.cause)
            assertEquals(404, streamingFailure.statusCode)
            assertEquals("42", streamingFailure.headers["X-Request-Id"])
            assertNull(streamingFailure.rawBody)
            assertNotNull(streamingFailure.cause)
        }

    @Test
    fun `GIVEN an unreadable JSON WHEN calling the operation THEN the raw body is still available`() =
        runTest {
            respond(404, "application/json", "{\"unexpected")

            val failure = download()

            assertEquals(404, failure.statusCode)
            assertEquals("{\"unexpected", failure.rawBody)
            assertNotNull(failure.cause)
        }

    @Test
    fun `GIVEN an unreachable server WHEN calling the operation THEN the failure has a cause and no status`() =
        runTest {
            server.close()

            val failure = download()
            val streamingFailure = downloadStreaming()

            assertNull(failure.statusCode)
            assertNull(failure.rawBody)
            assertEquals(Headers.Empty, failure.headers)
            assertSame(logged.first(), failure.cause)
            assertNull(streamingFailure.statusCode)
            assertSame(logged.last(), streamingFailure.cause)
        }
}
