package org.litote.openapi.ktor.client.generator

import org.junit.jupiter.api.io.TempDir
import org.litote.openapi.ktor.client.generator.adapter.parser.OpenApiSpecificationParser
import org.litote.openapi.ktor.client.generator.domain.ModelSpec
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals

/** The values of the discriminator of the classes that are in a `oneOf` of another `oneOf`. */
class NestedDiscriminatorTest {
    @TempDir
    lateinit var tempDir: File

    private fun ref(name: String) = """{ "${'$'}ref": "#/components/schemas/$name" }"""

    private fun discriminatorValues(
        animalMapping: String,
        felineMapping: String,
    ): Map<String, List<String>> {
        val species = """{ "type": "object", "required": ["species"], "properties": { "species": { "type": "string" } } }"""
        val specification = tempDir.resolve("animals.json")
        specification.writeText(
            """
            {
              "openapi": "3.0.3",
              "info": { "title": "animals", "version": "1" },
              "paths": { "/animal": { "get": { "tags": ["animal"], "operationId": "getAnimal", "responses": { "200": {
                "description": "OK", "content": { "application/json": { "schema": ${ref("Animal")} } }
              } } } } },
              "components": { "schemas": {
                "Animal": {
                  "oneOf": [${ref("Feline")}, ${ref("Dog")}],
                  "discriminator": { "propertyName": "species", "mapping": { $animalMapping } }
                },
                "Feline": {
                  "oneOf": [${ref("Cat")}, ${ref("Lion")}],
                  "discriminator": { "propertyName": "species", "mapping": { $felineMapping } }
                },
                "Cat": $species, "Lion": $species, "Dog": $species
              } }
            }
            """.trimIndent(),
        )
        return OpenApiSpecificationParser(ApiGeneratorConfiguration(openApiFile = specification.path))
            .parse { true }
            .models
            .filterIsInstance<ModelSpec.SealedClassSpec>()
            .first { it.name == "Animal" }
            .subtypeHints
            .orEmpty()
            .associate { it.subtypeName to it.discriminatorValues }
    }

    @Test
    fun `GIVEN a nested oneOf with a mapping WHEN parsing THEN its classes have the values of this mapping`() {
        assertEquals(
            mapOf("Cat" to listOf("cat"), "Lion" to listOf("lion"), "Dog" to listOf("dog")),
            discriminatorValues(
                animalMapping = """"dog": "#/components/schemas/Dog"""",
                felineMapping = """"cat": "#/components/schemas/Cat", "lion": "#/components/schemas/Lion"""",
            ),
        )
    }

    @Test
    fun `GIVEN a mapping to a nested oneOf WHEN parsing THEN its classes share the value of the oneOf`() {
        assertEquals(
            mapOf("Cat" to listOf("feline"), "Lion" to listOf("feline"), "Dog" to listOf("Dog")),
            discriminatorValues(animalMapping = """"feline": "#/components/schemas/Feline"""", felineMapping = ""),
        )
    }
}
