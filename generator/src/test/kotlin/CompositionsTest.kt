package org.litote.openapi.ktor.client.generator

import org.litote.openapi.ktor.client.generator.adapter.parser.OpenApiSpecificationParser
import org.litote.openapi.ktor.client.generator.domain.DomainTypeSpec
import org.litote.openapi.ktor.client.generator.domain.GenerationSpec
import org.litote.openapi.ktor.client.generator.domain.ModelSpec
import java.nio.file.Files
import java.nio.file.Path
import kotlin.io.path.createTempFile
import kotlin.io.path.readText
import kotlin.io.path.writeText
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

/** More code points than SnakeYAML accepts by default. */
private const val LARGE_COMMENT_SIZE = 3_200_000

/** The clients generated from `compositions.json` are also checked by the conformance tests. */
class CompositionsTest {
    private fun parse(file: String): GenerationSpec {
        val configuration = ApiGeneratorConfiguration(openApiFile = file)
        return OpenApiSpecificationParser(configuration).parse(configuration.operationFilter)
    }

    private fun GenerationSpec.propertyTypes(model: String): Map<String, DomainTypeSpec> =
        assertIs<ModelSpec.DataClassSpec>(models.first { it.name == model }).properties.associate { it.originalName to it.type }

    private fun model(
        name: String,
        nullable: Boolean = false,
    ) = DomainTypeSpec.ModelReferenceSpec(name, nullable = nullable)

    @Test
    fun `GIVEN allOf with a single reference WHEN parsing THEN the type is the one of the reference`() {
        val types = parse("src/test/resources/compositions.json").propertyTypes("Owner")

        assertEquals(model("Pet"), types["pet"])
        assertEquals(model("Pet", nullable = true), types["nullablePet"])
        assertEquals(model("Pet", nullable = true), types["describedPet"])
        assertEquals(DomainTypeSpec.ListTypeSpec(model("Pet"), nullable = true), types["pets"])
        assertEquals(model("Animal", nullable = true), types["animal"])
        assertEquals(model("Level"), types["level"])
        assertEquals(DomainTypeSpec.PrimitiveSpec(DomainTypeSpec.PrimitiveSpec.KindSpec.STRING), types["code"])
        assertEquals(DomainTypeSpec.PrimitiveSpec(DomainTypeSpec.PrimitiveSpec.KindSpec.STRING, nullable = true), types["text"])
        assertEquals(DomainTypeSpec.JsonTypeSpec(nullable = true), types["mixed"])
    }

    @Test
    fun `GIVEN a type with null next to the reference WHEN parsing THEN a required property is nullable`() {
        val pet = """{ "type": "object", "properties": { "name": { "type": "string" } } }"""
        val reference = """{ "${'$'}ref": "#/components/schemas/Pet" }"""
        val owner =
            """{ "type": "object", "required": ["pet"], "properties": { "pet": { "type": ["object", "null"], "allOf": [$reference] } } }"""
        val content = """{ "application/json": { "schema": { "${'$'}ref": "#/components/schemas/Owner" } } }"""

        val spec =
            parseSpecification(
                """{ "/x": { "get": { "responses": { "200": { "description": "", "content": $content } } } } }""",
                """{ "Owner": $owner, "Pet": $pet }""",
            )

        assertEquals(model("Pet", nullable = true), spec.propertyTypes("Owner")["pet"])
    }

    @Test
    fun `GIVEN a YAML specification of more than 3 MB WHEN parsing THEN it is read`() {
        val file = createTempFile("large", ".yaml")
        try {
            val content = Path.of("src/test/resources/openapi.yaml").readText()
            file.writeText("# ${"x".repeat(LARGE_COMMENT_SIZE)}\n$content")

            assertEquals(parse("src/test/resources/openapi.yaml"), parse(file.toString()))
        } finally {
            Files.delete(file)
        }
    }
}
