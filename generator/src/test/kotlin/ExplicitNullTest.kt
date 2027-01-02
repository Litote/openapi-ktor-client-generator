package org.litote.openapi.ktor.client.generator

import explicit.`null`.api.client.Optional
import explicit.`null`.api.client.PaymentClient
import explicit.`null`.api.model.CardUpdate
import explicit.`null`.api.model.ItemUpdate
import explicit.`null`.api.model.Owner
import kotlinx.serialization.json.Json
import org.junit.jupiter.api.io.TempDir
import java.io.File
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** Uses the classes of the snapshot `explicit-null-api`, which the conformance tests also check. */
class ExplicitNullTest {
    private companion object {
        const val SPECIFICATION = "src/test/resources/explicit-null.json"
    }

    @TempDir
    lateinit var outputDirectory: File

    private fun generateSources(configuration: ApiGeneratorConfiguration): Map<String, String> {
        assertIs<GenerationResult.Success>(generate(configuration))
        return outputDirectory.walkTopDown().filter { it.extension == "kt" }.associate { it.name to it.readText() }
    }

    @Test
    fun `GIVEN absent, null and set properties WHEN encoding THEN only the absent ones are not sent`() {
        assertEquals("""{"note":null}""", Json.encodeToString(ItemUpdate()))
        assertEquals(
            """{"description":null,"note":null,"owner":{"name":"Ada"},"priority":1,"tags":null}""",
            Json.encodeToString(
                ItemUpdate(
                    description = Optional.Value(null),
                    owner = Optional.Value(Owner(name = "Ada")),
                    priority = Optional.Value(1),
                    tags = Optional.Value(null),
                ),
            ),
        )
    }

    @Test
    fun `GIVEN nested objects WHEN encoding THEN their explicit null is sent`() {
        val update =
            ItemUpdate(
                details = Optional.Value(ItemUpdate.Details(dueDate = Optional.Value(null))),
                owner = Optional.Value(Owner(name = "Ada", email = Optional.Value(null))),
            )

        assertEquals("""{"details":{"due_date":null},"note":null,"owner":{"email":null,"name":"Ada"}}""", Json.encodeToString(update))
        assertEquals(update, Json.decodeFromString(Json.encodeToString(update)))
    }

    @Test
    fun `GIVEN a Json that encodes the default values WHEN encoding THEN an absent property is not sent`() {
        val json = Json { encodeDefaults = true }

        assertEquals("""{"card":"1","reason":null}""", json.encodeToString(CardUpdate(card = "1")))
    }

    @Test
    fun `GIVEN a Json without explicit nulls WHEN encoding THEN the explicit null of an optional is sent`() {
        val json = Json { explicitNulls = false }
        val update = PaymentClient.UpdateInlineRequest(comment = Optional.Value(null))

        assertEquals("""{"comment":null}""", json.encodeToString(update))
        assertEquals(update, json.decodeFromString("""{"comment":null}"""))
    }

    @Test
    fun `GIVEN a JSON WHEN decoding THEN an absent property is not the same as null`() {
        val update = Json.decodeFromString<ItemUpdate>("""{"description":null,"status":"open","note":null}""")

        assertEquals(Optional.Value(null), update.description)
        assertEquals(Optional.Absent, update.priority)
        assertEquals(ItemUpdate.Status.OPEN, update.status.valueOrNull)
        assertNull(update.description.valueOrNull)
        assertNull(update.priority.valueOrNull)
    }

    @Test
    fun `GIVEN an unknown enum value WHEN decoding with coerceInputValues THEN the property is absent`() {
        val json = Json { coerceInputValues = true }

        assertEquals(Optional.Absent, json.decodeFromString<ItemUpdate>("""{"status":"other","note":null}""").status)
    }

    @Test
    fun `GIVEN no option WHEN generating THEN Optional is not used`() {
        val sources = generateSources(ApiGeneratorConfiguration(openApiFile = SPECIFICATION, outputDirectory = "$outputDirectory"))

        assertFalse("Optional.kt" in sources)
        assertTrue(sources.values.none { "Optional" in it })
    }

    @Test
    fun `GIVEN the split mode WHEN generating a client THEN its models use the Optional of the shared module`() {
        val sources =
            generateSources(
                ApiGeneratorConfiguration(
                    openApiFile = SPECIFICATION,
                    outputDirectory = "$outputDirectory",
                    basePackage = "com.example.item",
                    sharedBasePackage = "com.example",
                    splitByClient = true,
                    targetClientName = "ItemClient",
                    explicitNull = true,
                ),
            )

        assertFalse("Optional.kt" in sources)
        assertContains(sources.getValue("ItemUpdate.kt"), "import com.example.client.Optional\n")
    }
}
