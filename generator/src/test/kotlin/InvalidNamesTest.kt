package org.litote.openapi.ktor.client.generator

import invalid.names.api.model.BillingAlert_2
import invalid.names.api.model.Reactions
import kotlinx.serialization.json.Json
import org.litote.openapi.ktor.client.generator.adapter.parser.OpenApiSpecificationParser
import org.litote.openapi.ktor.client.generator.domain.DomainTypeSpec
import org.litote.openapi.ktor.client.generator.domain.GenerationSpec
import org.litote.openapi.ktor.client.generator.domain.OperationSpec
import org.litote.openapi.ktor.client.generator.domain.propertyFieldNames
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** The classes of `invalid.names.api` are the compiled `invalid-names-api` snapshot of `invalid-names.json`. */
class InvalidNamesTest {
    private val config = ApiGeneratorConfiguration(openApiFile = "src/test/resources/invalid-names.json")

    private val spec: GenerationSpec by lazy { OpenApiSpecificationParser(config).parse(config.operationFilter) }

    private fun operation(name: String): OperationSpec = spec.clients.flatMap { it.operations }.first { it.name == name }

    @Test
    fun `GIVEN schema names with a dot WHEN parsing THEN models have valid and unique names`() {
        val names = spec.models.map { it.name }

        assertTrue(names.containsAll(listOf("BillingAlert", "BillingAlert_2", "BillingAlertKind")), names.toString())
        assertTrue(names.none { "." in it }, names.toString())
        assertEquals(DomainTypeSpec.ModelReferenceSpec("BillingAlert_2"), operation("AlertsCreate").responses.first().bodyType)
    }

    @Test
    fun `GIVEN operation ids with a slash, a dot or a hash WHEN parsing THEN operations have valid names`() {
        val names = spec.clients.flatMap { it.operations }.map { it.name }

        assertEquals(listOf("AlertsListAll", "AlertsCreate", "AlertsMetadata", "AlertsAny", "GetA", "GetB", "GetAlertShareV2"), names)
    }

    @Test
    fun `GIVEN form without field WHEN parsing THEN the operation has no request body`() {
        assertNull(operation("AlertsListAll").requestBody)
        assertNull(operation("AlertsMetadata").requestBody)
    }

    @Test
    fun `GIVEN form without field and a JSON media type WHEN parsing THEN the JSON body is used`() {
        val requestBody = assertNotNull(operation("AlertsCreate").requestBody)

        assertEquals(DomainTypeSpec.JsonTypeSpec(), requestBody.type)
        assertEquals(setOf("application/json"), requestBody.contentTypes)
        assertEquals("request", requestBody.parameterName)
    }

    @Test
    fun `GIVEN properties with the same Kotlin name WHEN naming THEN every property has its own name`() {
        assertEquals(
            listOf("plus1", "minus1", "heart", "commercialAtId", "id", "asterisk"),
            propertyFieldNames(listOf("+1", "-1", "heart", "@id", "id", "*")).values.toList(),
        )
        assertEquals(listOf("createdAt", "name"), propertyFieldNames(listOf("created_at", "name")).values.toList())
    }

    @Test
    fun `GIVEN parameter named configuration WHEN parsing THEN it does not hide the configuration of the client`() {
        val parameter = operation("AlertsAny").parameters.single()

        assertEquals("configuration", parameter.originalName)
        assertEquals("configurationParameter", parameter.camelCaseName)
    }

    @Test
    fun `GIVEN json WHEN decoding a model with invalid names THEN the values of the spec are read`() {
        val alert =
            Json
                .decodeFromString<BillingAlert_2>(
                    """{"id":"1","kind":"b","reactions":{"+1":3,"-1":2,"@id":"x","id":"y"},"level":"high","_links":{"self":"s"}}""",
                )

        assertEquals("b", alert.kind?.serialName())
        assertEquals(Reactions(plus1 = 3, minus1 = 2, commercialAtId = "x", id = "y"), alert.reactions)
        assertEquals("high", alert.level?.serialName())
        assertEquals(BillingAlert_2.Links(self = "s"), alert.links)
    }
}
