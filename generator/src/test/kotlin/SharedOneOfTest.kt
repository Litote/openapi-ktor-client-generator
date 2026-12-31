package org.litote.openapi.ktor.client.generator

import kotlinx.serialization.json.Json
import org.litote.openapi.ktor.client.generator.adapter.parser.OpenApiSpecificationParser
import org.litote.openapi.ktor.client.generator.application.GenerationSpecPartitioner
import org.litote.openapi.ktor.client.generator.domain.DomainTypeSpec
import org.litote.openapi.ktor.client.generator.domain.GenerationSpec
import org.litote.openapi.ktor.client.generator.domain.ModelSpec
import shared.one.of.api.model.Circle
import shared.one.of.api.model.CreateDmResponse
import shared.one.of.api.model.DmChannel
import shared.one.of.api.model.GetChannelResponse
import shared.one.of.api.model.GetErrorResponse
import shared.one.of.api.model.GroupChannel
import shared.one.of.api.model.GuildChannel
import shared.one.of.api.model.ReplaceChannelResponse
import shared.one.of.api.model.RoundShape
import shared.one.of.api.model.RuleError
import shared.one.of.api.model.Shape
import shared.one.of.api.model.ThreadChannel
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** The classes of `shared.one.of.api` are the compiled `shared-one-of-api` snapshot of `shared-one-of.json`. */
class SharedOneOfTest {
    private val config = ApiGeneratorConfiguration(openApiFile = "src/test/resources/shared-one-of.json")

    private val spec: GenerationSpec by lazy { OpenApiSpecificationParser(config).parse(config.operationFilter) }

    private fun responseType(operation: String): DomainTypeSpec? =
        spec.clients
            .flatMap { it.operations }
            .first { it.name == operation }
            .responses
            .first()
            .bodyType

    private fun modelType(name: String): DomainTypeSpec = DomainTypeSpec.ModelReferenceSpec(name)

    @Test
    fun `GIVEN schema in several oneOf WHEN parsing THEN it has all the sealed parents`() {
        val channel = spec.models.filterIsInstance<ModelSpec.DataClassSpec>().first { it.name == "DmChannel" }

        assertEquals(
            setOf("GetChannelResponse", "Update-channelResponse", "ReplaceChannelRequest", "ReplaceChannelResponse", "CreateDmResponse"),
            channel.sealedParentNames.toSet(),
        )
    }

    @Test
    fun `GIVEN operations with the same oneOf WHEN parsing THEN each one returns its own type`() {
        assertEquals(modelType("GetChannelResponse"), responseType("GetChannel"))
        assertEquals(modelType("Update-channelResponse"), responseType("UpdateChannel"))
        assertEquals(modelType("ReplaceChannelResponse"), responseType("ReplaceChannel"))
        assertEquals(modelType("CreateDmResponse"), responseType("CreateDm"))
    }

    @Test
    fun `GIVEN inline oneOf with discriminator WHEN parsing THEN the schema with the same subtypes and a discriminator is used`() {
        assertEquals(modelType("Shape"), responseType("ReplaceInlineShape"))
    }

    @Test
    fun `GIVEN inline oneOf without discriminator WHEN parsing THEN the schema with a discriminator is not used`() {
        assertEquals(modelType("GetInlineShapeResponse"), responseType("GetInlineShape"))
    }

    @Test
    fun `GIVEN inline oneOf of a property with the subtypes of a schema that nothing else uses WHEN parsing THEN the schema is used`() {
        val owner = spec.models.filterIsInstance<ModelSpec.DataClassSpec>().first { it.name == "Owner" }

        assertTrue(spec.models.any { it.name == "UnusedAnimal" })
        assertEquals(modelType("UnusedAnimal"), owner.properties.single().type)
    }

    @Test
    fun `GIVEN json WHEN decoding the responses THEN the same class is read through each parent`() {
        val dm = """{"id":"1","recipient":"r"}"""

        assertEquals(DmChannel(id = "1", recipient = "r"), Json.decodeFromString<GetChannelResponse>(dm))
        assertEquals(DmChannel(id = "1", recipient = "r"), Json.decodeFromString<ReplaceChannelResponse>(dm))
        assertEquals(DmChannel(id = "1", recipient = "r"), Json.decodeFromString<CreateDmResponse>(dm))
        assertEquals(GuildChannel(id = "1", guild = "g"), Json.decodeFromString<GetChannelResponse>("""{"id":"1","guild":"g"}"""))
        assertEquals(ThreadChannel("1"), Json.decodeFromString<GetChannelResponse>("""{"id":"1"}"""))
        assertEquals(
            GroupChannel(id = "1", recipients = listOf("r")),
            Json.decodeFromString<CreateDmResponse>("""{"id":"1","recipients":["r"]}"""),
        )
    }

    @Test
    fun `GIVEN subtypes without required property WHEN decoding THEN the last one is used`() {
        assertEquals(RuleError(message = "m", rule = "r"), Json.decodeFromString<GetErrorResponse>("""{"message":"m","rule":"r"}"""))
    }

    @Test
    fun `GIVEN json with discriminator WHEN decoding THEN the same class is read through each parent`() {
        val circle = """{"kind":"circle","radius":2}"""

        assertEquals(Circle(2), Json.decodeFromString<Shape>(circle))
        assertEquals(Circle(2), Json.decodeFromString<RoundShape>(circle))
        assertEquals(circle, Json.encodeToString<Shape>(Circle(2)))
    }

    @Test
    fun `GIVEN subtype shared by the oneOf of two clients WHEN partitioning THEN parents and subtypes stay together`() {
        val partitioned = GenerationSpecPartitioner().partition(spec)
        val shared = partitioned.sharedGroups.single()
        val sharedNames =
            shared.spec.models
                .map { it.name }
                .toSet()

        assertEquals(setOf("ChannelClient", "DmClient"), shared.clientGroup)
        assertEquals(
            setOf(
                "GuildChannel",
                "DmChannel",
                "ThreadChannel",
                "GroupChannel",
                "Topic",
                "GetChannelResponse",
                "Update-channelResponse",
                "ReplaceChannelRequest",
                "ReplaceChannelResponse",
                "CreateDmResponse",
            ),
            sharedNames,
        )
    }
}
