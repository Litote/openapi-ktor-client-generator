package org.litote.openapi.ktor.client.generator

import additional.properties.api.model.AnyShape
import additional.properties.api.model.Circle
import additional.properties.api.model.Clashing
import additional.properties.api.model.Closed
import additional.properties.api.model.Event
import additional.properties.api.model.Integration
import additional.properties.api.model.Opened
import additional.properties.api.model.Settings
import additional.properties.api.model.Shape
import additional.properties.api.model.Tree
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.serializer
import org.litote.openapi.ktor.client.generator.domain.AdditionalPropertiesSpec
import org.litote.openapi.ktor.client.generator.domain.DomainTypeSpec
import org.litote.openapi.ktor.client.generator.domain.ModelPropertySpec
import org.litote.openapi.ktor.client.generator.domain.ModelSpec
import org.litote.openapi.ktor.client.generator.domain.collectModelRefs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

/** Objects with `properties` and `additionalProperties`, with the compiled `additional-properties-api` snapshot. */
class AdditionalPropertiesTest {
    /** Like the one of the generated clients. */
    private val json = Json { ignoreUnknownKeys = true }

    /** Checks that [text] is read as [value], and [value] written as [text]. */
    private inline fun <reified T> assertJson(
        text: String,
        value: T,
    ) {
        assertEquals(value, json.decodeFromString<T>(text))
        assertEquals(json.parseToJsonElement(text), json.encodeToJsonElement(serializer<T>(), value))
        assertEquals(json.parseToJsonElement(text), json.parseToJsonElement(json.encodeToString(value)))
    }

    @Test
    fun `GIVEN undeclared properties WHEN reading and writing THEN they are next to the declared ones in the JSON`() {
        assertJson(
            """{"id":1,"permissions":{"issues":"read","pages":"write"}}""",
            Integration(id = 1, permissions = Integration.Permissions(issues = "read", additionalProperties = mapOf("pages" to "write"))),
        )
        assertJson("""{"id":1,"permissions":{}}""", Integration(id = 1, permissions = Integration.Permissions()))
        assertJson(
            """{"display_name":"a","other":2}""",
            Settings(displayName = "a", additionalProperties = mapOf("other" to JsonPrimitive(2))),
        )
        assertJson(
            """{"name":"a","left":{"name":"b","leaf":{"name":"c"}}}""",
            Tree("a", mapOf("left" to Tree("b", mapOf("leaf" to Tree("c"))))),
        )
    }

    @Test
    fun `GIVEN deprecated property WHEN reading THEN it is not an additional property`() {
        val permissions = json.decodeFromString<Integration.Permissions>("""{"old_scope":3,"pages":"read"}""")

        assertEquals(Integration.Permissions(additionalProperties = mapOf("pages" to "read")), permissions)
    }

    @Test
    fun `GIVEN declared property named additionalProperties WHEN reading and writing THEN the map has another name`() {
        assertJson(
            """{"additionalProperties":"a","additionalProperties3":4,"other":5}""",
            Clashing(additionalProperties = "a", additionalProperties3 = mapOf("additionalProperties3" to 4, "other" to 5)),
        )
    }

    @Test
    fun `GIVEN undeclared property with the name of the map WHEN reading and writing THEN it is in the map`() {
        assertJson(
            """{"issues":"a","additionalProperties":"b"}""",
            Integration.Permissions(issues = "a", additionalProperties = mapOf("additionalProperties" to "b")),
        )
    }

    @Test
    fun `GIVEN additional property with the name of a declared one WHEN writing THEN the declared one is sent`() {
        val permissions = Integration.Permissions(issues = "read", additionalProperties = mapOf("issues" to "write"))

        assertEquals("""{"issues":"read"}""", json.encodeToString(permissions))
    }

    @Test
    fun `GIVEN oneOf with an undeclared discriminator WHEN reading and writing THEN the discriminator is not in the map`() {
        assertJson<Event>("""{"kind":"opened","by":"a","at":"b"}""", Opened(by = "a", additionalProperties = mapOf("at" to "b")))
        assertJson<Event>(
            """{"kind":"closed","reason":"a","code":1}""",
            Closed(reason = "a", additionalProperties = mapOf("code" to JsonPrimitive(1))),
        )
    }

    @Test
    fun `GIVEN oneOf without discriminator WHEN reading and writing THEN the additional properties are kept`() {
        assertJson<Shape>("""{"radius":1,"color":2}""", Circle(radius = 1, additionalProperties = mapOf("color" to 2)))
        assertJson<Shape>("""{"name":"a"}""", AnyShape(mapOf("name" to "a")))
    }

    @Test
    fun `GIVEN JSON that is not an object WHEN reading THEN it is rejected`() {
        assertFailsWith<SerializationException> { json.decodeFromString<Integration.Permissions>("[]") }
    }

    @Test
    fun `GIVEN additional properties of a model WHEN collecting the references THEN the model is included`() {
        val type = DomainTypeSpec.MapTypeSpec(DomainTypeSpec.ModelReferenceSpec("Value"))
        val property = ModelPropertySpec("additionalProperties", "additionalProperties", type, needsSerialName = false)
        val model = ModelSpec.DataClassSpec("Model", emptyList(), additionalProperties = AdditionalPropertiesSpec(property, emptySet()))

        assertEquals(setOf("Value"), collectModelRefs(model))
    }
}
