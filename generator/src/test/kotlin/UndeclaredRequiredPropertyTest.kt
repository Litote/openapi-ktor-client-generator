package org.litote.openapi.ktor.client.generator

import org.junit.jupiter.api.io.TempDir
import org.litote.openapi.ktor.client.generator.adapter.parser.OpenApiSpecificationParser
import org.litote.openapi.ktor.client.generator.domain.ModelSpec
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals

/** The `required` names that the schema does not declare in its `properties`, often by mistake: a server never sends them. */
class UndeclaredRequiredPropertyTest {
    @TempDir
    lateinit var tempDir: File

    /** The properties that select the class `Sessions`, whose required property `sessions` is not declared. */
    private fun selectingProperties(costsKind: String): List<String> {
        val specification = tempDir.resolve("usage.json")
        specification.writeText(
            """
            {
              "openapi": "3.0.3",
              "info": { "title": "usage", "version": "1" },
              "paths": { "/usage": { "get": { "tags": ["usage"], "operationId": "getUsage", "responses": { "200": {
                "description": "OK",
                "content": { "application/json": { "schema": { "${'$'}ref": "#/components/schemas/Usage" } } }
              } } } } },
              "components": { "schemas": {
                "Usage": { "oneOf": [{ "${'$'}ref": "#/components/schemas/Sessions" }, { "${'$'}ref": "#/components/schemas/Costs" }] },
                "Sessions": { "type": "object", "required": ["kind", "sessions"], "properties": {
                  "kind": { "type": "string", "enum": ["sessions"] }, "num_sessions": { "type": "integer" }
                } },
                "Costs": { "type": "object", "required": ["kind"], "properties": {
                  "kind": $costsKind, "amount": { "type": "integer" }
                } }
              } }
            }
            """.trimIndent(),
        )
        return OpenApiSpecificationParser(ApiGeneratorConfiguration(openApiFile = specification.path))
            .parse { true }
            .models
            .filterIsInstance<ModelSpec.SealedClassSpec>()
            .single()
            .subtypeHints
            .orEmpty()
            .first { it.subtypeName == "Sessions" }
            .requiredSerialNames
    }

    @Test
    fun `GIVEN a constant that identifies the class WHEN parsing THEN the undeclared property does not select it`() {
        assertEquals(listOf("kind"), selectingProperties(costsKind = """{ "type": "string", "enum": ["costs"] }"""))
    }

    @Test
    fun `GIVEN no constant that identifies the class WHEN parsing THEN the undeclared property still selects it`() {
        assertEquals(listOf("kind", "sessions"), selectingProperties(costsKind = """{ "type": "string" }"""))
    }
}
