package org.litote.openapi.ktor.client.generator

import com.sun.net.httpserver.HttpServer
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import request.one.of.api.client.ClientConfiguration
import request.one.of.api.client.RuleClient
import request.one.of.api.model.Cat
import request.one.of.api.model.Circle
import request.one.of.api.model.Creation
import request.one.of.api.model.Deletion
import request.one.of.api.model.Dog
import request.one.of.api.model.Item
import request.one.of.api.model.NamePattern
import request.one.of.api.model.Note
import request.one.of.api.model.Pet
import request.one.of.api.model.Rule
import java.net.InetAddress
import java.net.InetSocketAddress
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

/**
 * Sends `oneOf` bodies with the compiled `request-one-of-api` snapshot of `request-one-of.json` to a local server, which
 * responds with the body that it received.
 */
class RequestOneOfTest {
    private var sentBody = ""

    private val server =
        HttpServer.create(InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0).apply {
            createContext("/") { exchange ->
                val body = exchange.requestBody.readBytes()
                sentBody = body.decodeToString()
                exchange.responseHeaders.add("Content-Type", "application/json")
                exchange.sendResponseHeaders(200, body.size.toLong())
                exchange.responseBody.use { it.write(body) }
            }
            start()
        }

    private val client = RuleClient(ClientConfiguration(baseUrl = "http://localhost:${server.address.port}/"))

    @AfterTest
    fun stopServer() {
        server.stop(0)
    }

    @Test
    fun `GIVEN inline oneOf without discriminator WHEN sending a subtype THEN only its properties are sent`() =
        runTest {
            client.sendInline(Creation(name = "n", type = Creation.Type.CREATION))

            assertEquals("""{"name":"n","type":"creation"}""", sentBody)
        }

    @Test
    fun `GIVEN component oneOf without discriminator WHEN sending a subtype THEN it is sent and read back`() =
        runTest {
            val rule = Deletion(type = Deletion.Type.DELETION)
            val response = client.sendRule(rule)

            assertEquals("""{"type":"deletion"}""", sentBody)
            assertEquals(RuleClient.SendRuleResponseSuccess(rule, response.headers), response)
        }

    @Test
    fun `GIVEN discriminator declared by the subtypes WHEN sending a subtype THEN it is sent once and read back`() =
        runTest {
            val cat = Cat(lives = 9, petType = "cat")
            val response = client.sendPet(cat)

            assertEquals("""{"lives":9,"petType":"cat"}""", sentBody)
            assertEquals(RuleClient.SendPetResponseSuccess(cat, response.headers), response)
        }

    @Test
    fun `GIVEN discriminator without mapping not declared by the subtypes WHEN sending a subtype THEN the schema name is sent`() =
        runTest {
            val response = client.sendShape(Circle(radius = 1))

            assertEquals("""{"kind":"Circle","radius":1}""", sentBody)
            assertEquals(RuleClient.SendShapeResponseSuccess(Circle(radius = 1), response.headers), response)
        }

    @Test
    fun `GIVEN oneOf in a oneOf WHEN sending a subtype THEN it is sent and read back`() =
        runTest {
            val pattern = NamePattern(pattern = "p", type = NamePattern.Type.NAME_PATTERN)
            val response = client.sendItem(pattern)

            assertEquals("""{"pattern":"p","type":"name_pattern"}""", sentBody)
            assertEquals(RuleClient.SendItemResponseSuccess(pattern, response.headers), response)
        }

    @Test
    fun `GIVEN subtypes with the same required properties WHEN decoding THEN the value of the constant selects the subtype`() {
        assertEquals(Creation(type = Creation.Type.CREATION), Json.decodeFromString<Rule>("""{"type":"creation"}"""))
        assertEquals(Deletion(type = Deletion.Type.DELETION), Json.decodeFromString<Rule>("""{"type":"deletion"}"""))
        assertEquals(Note(text = "t"), Json.decodeFromString<Item>("""{"text":"t"}"""))
    }

    @Test
    fun `GIVEN discriminator WHEN decoding THEN its value selects the subtype`() {
        assertEquals(Dog(bark = "w", petType = Dog.PetType.DOG), Json.decodeFromString<Pet>("""{"petType":"dog","bark":"w"}"""))
        assertFailsWith<SerializationException> { Json.decodeFromString<Pet>("""{"petType":"bird"}""") }
    }
}
