package org.litote.openapi.ktor.client.generator

import org.litote.openapi.ktor.client.generator.adapter.parser.OpenApiSpecificationParser
import org.litote.openapi.ktor.client.generator.domain.DomainTypeSpec
import org.litote.openapi.ktor.client.generator.domain.GenerationSpec
import org.litote.openapi.ktor.client.generator.domain.ModelSpec
import kotlin.test.Test
import kotlin.test.assertEquals

/** References to the `$id` and the `$anchor` of the component schemas (OpenAPI 3.1 and later), as in the Petstore 3.1 example. */
class SchemaIdentifiersTest {
    private val spec: GenerationSpec by lazy {
        val configuration = ApiGeneratorConfiguration(openApiFile = "src/test/resources/schema-identifiers.json")
        OpenApiSpecificationParser(configuration).parse { true }
    }

    private fun propertyTypes(model: String): Map<String, DomainTypeSpec> =
        spec.models
            .filterIsInstance<ModelSpec.DataClassSpec>()
            .first { it.name == model }
            .properties
            .associate { it.originalName to it.type }

    private fun model(name: String): DomainTypeSpec = DomainTypeSpec.ModelReferenceSpec(name, nullable = true)

    private val nullableLong = DomainTypeSpec.PrimitiveSpec(DomainTypeSpec.PrimitiveSpec.KindSpec.LONG, nullable = true)

    @Test
    fun `GIVEN references to an id WHEN parsing THEN the type is the component schema`() {
        val types = propertyTypes("Pet")

        assertEquals(model("PetDetails"), types["details"])
        assertEquals(DomainTypeSpec.ListTypeSpec(DomainTypeSpec.ModelReferenceSpec("Category"), nullable = true), types["categories"])
        val responses =
            spec.clients
                .single()
                .operations
                .single()
                .responses
        assertEquals(DomainTypeSpec.ModelReferenceSpec("Error"), responses.first { it.isDefault }.bodyType)
    }

    @Test
    fun `GIVEN references relative to the id of their schema WHEN parsing THEN they are resolved from it`() {
        assertEquals(model("Category"), propertyTypes("PetDetails")["category"])
        assertEquals(model("Error"), propertyTypes("Error")["cause"])
    }

    @Test
    fun `GIVEN references to an anchor WHEN parsing THEN the type is the one of the nested schema`() {
        assertEquals(nullableLong, propertyTypes("Pet")["detailsId"])
        assertEquals(nullableLong, propertyTypes("PetDetails")["parentId"])
        assertEquals(model("Place"), propertyTypes("Pet")["place"])
        assertEquals(model("Place"), propertyTypes("Place")["inside"])
    }
}
