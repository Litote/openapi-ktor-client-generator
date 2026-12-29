package org.litote.openapi.ktor.client.generator

import org.litote.openapi.ktor.client.generator.adapter.parser.OpenApiSpecificationParser
import org.litote.openapi.ktor.client.generator.domain.ClientConfigurationSpec
import org.litote.openapi.ktor.client.generator.domain.DomainTypeSpec
import org.litote.openapi.ktor.client.generator.domain.GenerationSpec
import org.litote.openapi.ktor.client.generator.domain.ModelSpec
import org.litote.openapi.ktor.client.generator.domain.ParameterLocationSpec
import org.litote.openapi.ktor.client.generator.domain.SecuritySchemeLocationSpec
import org.litote.openapi.ktor.client.generator.domain.SecuritySchemeSpec
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class GenerationSpecTest {
    // region helpers

    private fun parse(fileName: String): GenerationSpec {
        val config =
            ApiGeneratorConfiguration(
                openApiFile = "src/test/resources/$fileName",
                outputDirectory = "build/openapi-spec-test",
            )
        return OpenApiSpecificationParser(config).parse(config.operationFilter)
    }

    // endregion

    @Test
    fun `GIVEN minimal openapi WHEN parsing THEN GenerationSpec has expected client and models`() {
        (val clients, val models) = parse("openapi.json")

        assertEquals(1, clients.size, "Should have one client (untagged)")
        assertTrue(models.isNotEmpty(), "Should have models")
    }

    @Test
    fun `GIVEN minimal openapi WHEN parsing THEN client has operations`() {
        val spec = parse("openapi.json")
        val client = spec.clients.first()

        assertTrue(client.operations.isNotEmpty(), "Client should have at least one operation")
    }

    @Test
    fun `GIVEN minimal openapi WHEN parsing THEN models include TestRequest and TestResponse`() {
        val spec = parse("openapi.json")
        val modelNames = spec.models.map { it.name }.toSet()

        assertTrue("TestRequest" in modelNames, "Should include TestRequest")
        assertTrue("TestResponse" in modelNames, "Should include TestResponse")
    }

    @Test
    fun `GIVEN minimal openapi WHEN parsing THEN TestResponse has id as Long and name as String`() {
        val spec = parse("openapi.json")
        val testResponse = spec.models.filterIsInstance<ModelSpec.DataClassSpec>().first { it.name == "TestResponse" }

        val idProp = testResponse.properties.first { it.originalName == "id" }
        val nameProp = testResponse.properties.first { it.originalName == "name" }

        assertEquals(DomainTypeSpec.PrimitiveSpec(DomainTypeSpec.PrimitiveSpec.KindSpec.LONG), idProp.type)
        assertEquals(DomainTypeSpec.PrimitiveSpec(DomainTypeSpec.PrimitiveSpec.KindSpec.STRING), nameProp.type)
    }

    @Test
    fun `GIVEN minimal openapi WHEN parsing THEN clientConfiguration has no securitySchemes`() {
        val spec = parse("openapi.json")
        assertTrue(spec.clientConfiguration.securitySchemes.isEmpty())
    }

    @Test
    fun `GIVEN sample openapi with security WHEN parsing THEN clientConfiguration has two api key schemes`() {
        val spec = parse("sample.json")

        val apiKeySchemes = spec.clientConfiguration.securitySchemes.filterIsInstance<SecuritySchemeSpec.ApiKey>()
        assertEquals(2, spec.clientConfiguration.securitySchemes.size)
        assertEquals(2, apiKeySchemes.size)

        (val headerSchemeName = name, val headerKeyName = keyName) =
            apiKeySchemes.first { it.location == SecuritySchemeLocationSpec.HEADER }
        assertEquals("api_key_header", headerSchemeName)
        assertEquals("X-Api-Key", headerKeyName)

        (val querySchemeName = name, val queryKeyName = keyName) =
            apiKeySchemes.first { it.location == SecuritySchemeLocationSpec.QUERY }
        assertEquals("api_key_query_param", querySchemeName)
        assertEquals("api_key", queryKeyName)
    }

    @Test
    fun `GIVEN sample openapi with security WHEN parsing THEN clientConfiguration serverUrl is set`() {
        val spec = parse("sample.json")
        assertTrue(spec.clientConfiguration.serverUrl.isNotBlank())
    }

    @Test
    fun `GIVEN inheritance openapi WHEN parsing THEN Status is a SealedClassSpec`() {
        val spec = parse("inheritance.json")
        val statusModel = spec.models.first { it.name == "Status" }
        assertIs<ModelSpec.SealedClassSpec>(statusModel)
    }

    @Test
    fun `GIVEN inheritance openapi WHEN parsing THEN subtypes reference sealed parent`() {
        val spec = parse("inheritance.json")
        val textStatus = spec.models.filterIsInstance<ModelSpec.DataClassSpec>().first { it.name == "TextStatus" }
        assertEquals(listOf("Status"), textStatus.sealedParentNames)
    }

    @Test
    fun `GIVEN minimal openapi WHEN parsing THEN operation parameters have correct location`() {
        val spec = parse("openapi.json")
        val client = spec.clients.first()
        val operation = client.operations.first()

        // testId path param
        val pathParam = operation.parameters.firstOrNull { it.location == ParameterLocationSpec.PATH }
        assertNotNull(pathParam, "Should have a path parameter")
        assertEquals("testId", pathParam.originalName)
    }

    @Test
    fun `GIVEN minimal openapi WHEN parsing THEN operation has request body`() {
        val spec = parse("openapi.json")
        val client = spec.clients.first()
        val operation = client.operations.first { it.requestBody != null }

        assertNotNull(operation.requestBody)
        val requestBody = operation.requestBody
        assertNotNull(requestBody)
        assertEquals("request", requestBody.parameterName)
    }

    @Test
    fun `GIVEN minimal openapi WHEN parsing THEN operation has response entries`() {
        val spec = parse("openapi.json")
        val client = spec.clients.first()
        val operation = client.operations.first()

        assertTrue(operation.responses.isNotEmpty(), "Should have at least one response entry")
        assertTrue(operation.responses.any { it.isSuccess }, "Should have at least one success response")
    }

    @Test
    fun `GIVEN DomainTypeSpec WHEN asNullable called THEN returns nullable variant`() {
        val stringType = DomainTypeSpec.PrimitiveSpec(DomainTypeSpec.PrimitiveSpec.KindSpec.STRING)
        val nullableString = stringType.asNullable()

        assertTrue(nullableString.nullable)
        assertEquals(DomainTypeSpec.PrimitiveSpec(DomainTypeSpec.PrimitiveSpec.KindSpec.STRING, nullable = true), nullableString)
    }

    @Test
    fun `GIVEN DomainTypeSpec ModelReference WHEN asNullable called THEN returns nullable variant`() {
        val ref = DomainTypeSpec.ModelReferenceSpec("TestResponse")
        val nullableRef = ref.asNullable()

        assertTrue(nullableRef.nullable)
        assertEquals(DomainTypeSpec.ModelReferenceSpec("TestResponse", nullable = true), nullableRef)
    }

    @Test
    fun `GIVEN DomainTypeSpec WHEN asNonNullable called THEN returns non-nullable variant for all subtypes`() {
        val cases =
            listOf(
                DomainTypeSpec.PrimitiveSpec(DomainTypeSpec.PrimitiveSpec.KindSpec.STRING, nullable = true),
                DomainTypeSpec.ListTypeSpec(DomainTypeSpec.PrimitiveSpec(DomainTypeSpec.PrimitiveSpec.KindSpec.INT), nullable = true),
                DomainTypeSpec.SetTypeSpec(DomainTypeSpec.PrimitiveSpec(DomainTypeSpec.PrimitiveSpec.KindSpec.INT), nullable = true),
                DomainTypeSpec.MapTypeSpec(DomainTypeSpec.PrimitiveSpec(DomainTypeSpec.PrimitiveSpec.KindSpec.STRING), nullable = true),
                DomainTypeSpec.ModelReferenceSpec("Foo", nullable = true),
                DomainTypeSpec.InlineTypeSpec("Bar", nullable = true),
                DomainTypeSpec.JsonTypeSpec(nullable = true),
            )
        cases.forEach { spec ->
            val result = spec.asNonNullable()
            assertTrue(!result.nullable, "Expected non-nullable for $spec")
        }
    }

    @Test
    fun `GIVEN DomainTypeSpec WHEN asNullable called on all subtypes THEN all return nullable`() {
        val cases =
            listOf(
                DomainTypeSpec.ListTypeSpec(DomainTypeSpec.PrimitiveSpec(DomainTypeSpec.PrimitiveSpec.KindSpec.INT)),
                DomainTypeSpec.SetTypeSpec(DomainTypeSpec.PrimitiveSpec(DomainTypeSpec.PrimitiveSpec.KindSpec.DOUBLE)),
                DomainTypeSpec.MapTypeSpec(DomainTypeSpec.PrimitiveSpec(DomainTypeSpec.PrimitiveSpec.KindSpec.STRING)),
                DomainTypeSpec.InlineTypeSpec("MyEnum", isEnum = true),
                DomainTypeSpec.JsonTypeSpec(),
            )
        cases.forEach { spec ->
            val result = spec.asNullable()
            assertTrue(result.nullable, "Expected nullable for $spec")
        }
    }

    @Test
    fun `GIVEN DomainTypeSpec WHEN isString and isPrimitive checked THEN correct values returned`() {
        val stringSpec = DomainTypeSpec.PrimitiveSpec(DomainTypeSpec.PrimitiveSpec.KindSpec.STRING)
        val intSpec = DomainTypeSpec.PrimitiveSpec(DomainTypeSpec.PrimitiveSpec.KindSpec.INT)
        val modelRef = DomainTypeSpec.ModelReferenceSpec("Foo")

        assertTrue(stringSpec.isString)
        assertTrue(stringSpec.isPrimitive)
        assertTrue(!intSpec.isString)
        assertTrue(intSpec.isPrimitive)
        assertTrue(!modelRef.isString)
        assertTrue(!modelRef.isPrimitive)
    }

    @Test
    fun `GIVEN ClientConfigurationSpec WHEN created THEN holds correct data`() {
        (val serverUrl, val securitySchemes) =
            ClientConfigurationSpec(
                serverUrl = "https://api.example.com/",
                securitySchemes = emptyList(),
                componentParameters = emptyList(),
            )

        assertEquals("https://api.example.com/", serverUrl)
        assertTrue(securitySchemes.isEmpty())
    }

    @Test
    fun `GIVEN operation filter excluding a path WHEN parsing THEN oneOf request and response models of that path are not generated`() {
        val config =
            ApiGeneratorConfiguration(
                openApiFile = "src/test/resources/mastodon.json",
                outputDirectory = "build/openapi-spec-test",
                operationFilter = { it.path == "/api/v1/accounts/{id}" },
            )
        val spec = OpenApiSpecificationParser(config).parse(config.operationFilter)
        val modelNames = spec.models.map { it.name }.toSet()

        assertTrue("CreateStatusRequest" !in modelNames, "Request oneOf of a filtered-out path must not be generated")
        assertTrue("CreateStatusResponse" !in modelNames, "Response oneOf of a filtered-out path must not be generated")
        spec.models.filterIsInstance<ModelSpec.DataClassSpec>().forEach { (val sealedParentNames, val name) ->
            sealedParentNames.forEach { parent ->
                assertTrue(parent in modelNames, "Sealed parent $parent of $name must be generated")
            }
        }
    }

    @Test
    fun `GIVEN operation filter including a path WHEN parsing THEN oneOf request and response models of that path are generated`() {
        val config =
            ApiGeneratorConfiguration(
                openApiFile = "src/test/resources/mastodon.json",
                outputDirectory = "build/openapi-spec-test",
                operationFilter = { (val path, val method) -> path == "/api/v1/statuses" && method == "post" },
            )
        val spec = OpenApiSpecificationParser(config).parse(config.operationFilter)
        val modelNames = spec.models.map { it.name }.toSet()

        assertTrue("CreateStatusRequest" in modelNames)
        val response = spec.models.filterIsInstance<ModelSpec.SealedClassSpec>().first { it.name == "CreateStatusResponse" }
        response.subtypeHints.orEmpty().forEach { hint ->
            assertTrue(hint.subtypeName in modelNames, "Subtype ${hint.subtypeName} must be generated")
        }
    }
}
