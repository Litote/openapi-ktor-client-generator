package org.litote.openapi.ktor.client.generator

import json.strings.api.client.ClientConfiguration
import json.strings.api.client.DefaultTextClient
import json.strings.api.client.TextClient
import kotlinx.coroutines.test.runTest
import org.litote.openapi.ktor.client.generator.conformance.RecordingServer
import org.litote.openapi.ktor.client.generator.conformance.SentResponse
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals

class JsonStringTest {
    private val server = RecordingServer()
    private val client = DefaultTextClient(ClientConfiguration(baseUrl = server.baseUrl))

    @AfterTest
    fun close() = server.close()

    private suspend fun greeting(body: String): String {
        server.response = { SentResponse(200, mapOf("Content-Type" to "application/json"), body) }
        return (client.getGreeting() as TextClient.GetGreetingResponseSuccess).body
    }

    @Test
    fun `GIVEN a JSON string WHEN reading the response THEN it is decoded`() =
        runTest {
            assertEquals("a \"b\"\n", greeting(""""a \"b\"\n""""))
        }

    @Test
    fun `GIVEN a text sent as JSON without quotes WHEN reading the response THEN it is returned as is`() =
        runTest {
            assertEquals("logged in user session:1", greeting("logged in user session:1"))
            assertEquals("null", greeting("null"))
            assertEquals("", greeting(""))
        }

    @Test
    fun `GIVEN a string body WHEN calling the operation THEN it is sent as a JSON string`() =
        runTest {
            client.setGreeting("a \"b\"")

            assertEquals(""""a \"b\""""", server.requests.single().body)
        }
}
