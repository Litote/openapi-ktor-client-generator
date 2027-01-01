package org.litote.openapi.ktor.client.generator

import org.junit.jupiter.api.io.TempDir
import org.litote.openapi.ktor.client.generator.adapter.parser.OpenApiSpecificationParser
import org.litote.openapi.ktor.client.generator.domain.ModelSpec
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals

/** The variants of a `oneOf` that have the schema of this `oneOf` in their `allOf`. */
class UnionInheritanceTest {
    @TempDir
    lateinit var tempDir: File

    private fun ref(name: String) = """{ "${'$'}ref": "#/components/schemas/$name" }"""

    private fun variant(property: String) =
        """{ "allOf": [${ref("Animal")}, { "type": "object", "properties": { "$property": { "type": "string" } } }] }"""

    @Test
    fun `GIVEN variants that inherit from their union WHEN parsing THEN they do not have the properties of the other variants`() {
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
                  "type": "object", "required": ["id"], "properties": { "id": { "type": "string" } },
                  "oneOf": [${ref("Cat")}, ${ref("Dog")}]
                },
                "Cat": ${variant("lives")}, "Dog": ${variant("breed")}
              } }
            }
            """.trimIndent(),
        )
        val properties =
            OpenApiSpecificationParser(ApiGeneratorConfiguration(openApiFile = specification.path))
                .parse { true }
                .models
                .filterIsInstance<ModelSpec.DataClassSpec>()
                .associate { model -> model.name to model.properties.map { it.originalName }.toSet() }

        assertEquals(mapOf("Cat" to setOf("id", "lives"), "Dog" to setOf("id", "breed")), properties)
    }
}
