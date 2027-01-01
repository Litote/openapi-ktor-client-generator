package org.litote.openapi.ktor.client.generator

import org.junit.jupiter.api.io.TempDir
import org.litote.openapi.ktor.client.generator.adapter.parser.OpenApiSpecificationParser
import org.litote.openapi.ktor.client.generator.domain.ModelSpec
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals

/** The optional properties that are sent even with their default value, since they identify their class. */
class DefaultIdentifierTest {
    @TempDir
    lateinit var tempDir: File

    /** The properties of [model] whose default value is sent. */
    private fun sentDefaults(model: String): List<String> {
        val specification = tempDir.resolve("defaults.json")
        specification.writeText(
            """
            {
              "openapi": "3.1.0",
              "info": { "title": "defaults", "version": "1" },
              "paths": { "/tool": { "get": { "tags": ["tool"], "operationId": "getTool", "responses": { "200": {
                "description": "OK",
                "content": { "application/json": { "schema": { "${'$'}ref": "#/components/schemas/Tool" } } }
              } } } } },
              "components": { "schemas": {
                "Tool": {
                  "oneOf": [{ "${'$'}ref": "#/components/schemas/Search" }, { "${'$'}ref": "#/components/schemas/Code" }],
                  "discriminator": { "propertyName": "type", "mapping": {
                    "web": "#/components/schemas/Search", "local": "#/components/schemas/Search", "code": "#/components/schemas/Code"
                  } }
                },
                "Search": { "type": "object", "properties": {
                  "type": { "type": "string", "enum": ["web", "local"], "default": "web" },
                  "sort": { "type": "string", "enum": ["asc", "desc"], "default": "asc" }
                } },
                "Code": { "type": "object", "properties": {
                  "type": { "type": "string", "const": "code", "default": "code" },
                  "version": { "type": "integer", "const": 2, "default": 2 },
                  "limit": { "type": "integer", "default": 10 },
                  "state": { "type": "string", "const": "done", "default": "done", "readOnly": true }
                } }
              } }
            }
            """.trimIndent(),
        )
        return OpenApiSpecificationParser(ApiGeneratorConfiguration(openApiFile = specification.path))
            .parse { true }
            .models
            .filterIsInstance<ModelSpec.DataClassSpec>()
            .first { it.name == model }
            .properties
            .filter { it.isDefaultSent }
            .map { it.originalName }
    }

    @Test
    fun `GIVEN a discriminator with several values WHEN parsing THEN its default value is sent`() {
        assertEquals(listOf("type"), sentDefaults("Search"))
    }

    @Test
    fun `GIVEN constants WHEN parsing THEN their default value is sent unless they are readOnly`() {
        assertEquals(listOf("type", "version"), sentDefaults("Code"))
    }
}
