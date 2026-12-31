package org.litote.openapi.ktor.client.generator

import any.of.api.model.Account
import any.of.api.model.Card
import any.of.api.model.Charge
import any.of.api.model.ChargeAmount
import any.of.api.model.ChargeAmountValue
import any.of.api.model.ChargeCustomer
import any.of.api.model.ChargeRefunds
import any.of.api.model.ChargeSource
import any.of.api.model.Contact
import any.of.api.model.Customer
import any.of.api.model.DeletedCustomer
import any.of.api.model.GetPersonResponseBody
import any.of.api.model.Profile
import any.of.api.model.Refund
import kotlinx.serialization.json.Json
import org.junit.jupiter.api.io.TempDir
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** [AnyOfMode], with the compiled `any-of-api` snapshot of `any-of.json`, generated with [AnyOfMode.SEALED]. */
class AnyOfModeTest {
    @TempDir
    lateinit var tempDir: File

    private inline fun <reified T> assertJson(
        json: String,
        value: T,
    ) {
        assertEquals(value, Json.decodeFromString<T>(json))
        assertEquals(json, Json.encodeToString<T>(value))
    }

    private fun charge(anyOfMode: AnyOfMode): String {
        val configuration =
            ApiGeneratorConfiguration(
                openApiFile = "src/test/resources/any-of.json",
                outputDirectory = tempDir.absolutePath,
                anyOfMode = anyOfMode,
            )
        assertTrue(generate(configuration).isSuccess)
        return tempDir.walkTopDown().first { it.name == "Charge.kt" }.readText()
    }

    @Test
    fun `GIVEN the default mode WHEN generating THEN an anyOf with several schemas is a JsonElement`() {
        val charge = charge(ApiGeneratorConfiguration().anyOfMode)

        assertTrue("val customer: JsonElement," in charge, charge)
        assertFalse(tempDir.walkTopDown().any { it.name == "ChargeCustomer.kt" })
    }

    @Test
    fun `GIVEN the sealed mode WHEN generating THEN an anyOf whose variants cannot be told apart is a JsonElement`() {
        val charge = charge(AnyOfMode.SEALED)

        assertTrue("val customer: ChargeCustomer," in charge, charge)
        assertTrue("val mode: JsonElement? = null," in charge, "a string and an enum have the same JSON type\n$charge")
        assertTrue("val free: JsonElement? = null," in charge, "an object without properties does not describe its content\n$charge")
        assertTrue("val choices: JsonElement? = null," in charge, "two objects have the same properties\n$charge")
        assertTrue("val text: String? = null," in charge, charge)
    }

    @Test
    fun `GIVEN an identifier or an object WHEN reading it THEN the kind of value selects the variant`() {
        assertJson<ChargeCustomer>("\"cus_1\"", ChargeCustomer.StringValue("cus_1"))
        assertJson<ChargeCustomer>("""{"email":"a@b.c","id":"cus_1"}""", Customer(id = "cus_1", email = "a@b.c"))
        assertJson<ChargeCustomer>("""{"deleted":true,"id":"cus_1"}""", DeletedCustomer(id = "cus_1", deleted = true))
        assertJson<ChargeAmount>("1", ChargeAmount.NumberValue(1))
        assertJson<ChargeAmount>("""{"value":1}""", ChargeAmountValue(1))
    }

    @Test
    fun `GIVEN unions in an array and with null WHEN reading a model THEN they are typed`() {
        val charge =
            Json.decodeFromString<Charge>(
                """{"id":"ch_1","customer":"cus_1","source":{"iban":"a"},"refunds":["re_1",{"reason":"b"}],"parties":{"a":{"last4":"1"}}}""",
            )

        assertEquals<ChargeSource?>(Account("a"), charge.source)
        assertEquals(listOf(ChargeRefunds.StringValue("re_1"), Refund("b")), charge.refunds)
        assertEquals(mapOf("a" to Card("1")), charge.parties)
        assertEquals(null, Json.decodeFromString<Charge>("""{"id":"ch_1","customer":"cus_1","source":null}""").source)
    }

    @Test
    fun `GIVEN a value that matches several schemas WHEN reading it THEN the class with the most of its properties is selected`() {
        val json = Json { ignoreUnknownKeys = true }

        assertEquals(Profile(age = 1, name = "a"), json.decodeFromString<GetPersonResponseBody>("""{"name":"a","age":1}"""))
        assertEquals(Contact(name = "a", phone = "1"), json.decodeFromString<GetPersonResponseBody>("""{"name":"a","phone":"1"}"""))
        // The documented limit of the sealed mode, unlike a JsonElement.
        assertEquals(Profile(age = 1, name = "a"), json.decodeFromString<GetPersonResponseBody>("""{"name":"a","age":1,"phone":"1"}"""))
    }

    @Test
    fun `GIVEN clients that share an anyOf WHEN parsing the groups THEN the sealed mode adds its models`() {
        val specification = File("src/test/resources/any-of.json").readText()
        val shared = tempDir.resolve("shared.json")
        shared.writeText(specification.replaceFirst("\"charge\"", "\"other\""))

        val json = parseSharedClientGroups(shared.absolutePath).flatMap { it.modelNames }
        val sealed = parseSharedClientGroups(shared.absolutePath, anyOfMode = AnyOfMode.SEALED).flatMap { it.modelNames }

        assertFalse("ChargeCustomer" in json, "$json")
        assertTrue(sealed.containsAll(listOf("Charge", "ChargeCustomer", "Customer")), "$sealed")
        computeSharedGroupDependencies(shared.absolutePath, anyOfMode = AnyOfMode.SEALED).keys.forEach { group ->
            assertTrue(group.modelNames.isNotEmpty())
        }
    }
}
