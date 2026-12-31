package org.litote.openapi.ktor.client.generator

import org.junit.jupiter.api.parallel.Isolated
import org.litote.openapi.ktor.client.generator.adapter.parser.OpenApiSpecificationParser
import org.litote.openapi.ktor.client.generator.domain.GenerationSpec
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.PrintStream
import kotlin.test.Test
import kotlin.test.assertEquals

/** What `ignored-elements.json` declares and the generated code cannot do is reported by a warning. */
@Isolated("Reads the console, where the other tests log the same warnings")
class IgnoredElementsTest {
    private fun parse(openApiVersion: String = "3.0.3"): GenerationSpec {
        val file = File.createTempFile("ignored-elements", ".json").apply { deleteOnExit() }
        file.writeText(File("src/test/resources/ignored-elements.json").readText().replace("3.0.3", openApiVersion))
        val config = ApiGeneratorConfiguration(openApiFile = file.path)
        return OpenApiSpecificationParser(config).parse(config.operationFilter)
    }

    /** The warnings logged on the console by [block] that contain [text]. */
    private fun warnings(
        text: String,
        block: () -> Unit,
    ): List<String> {
        val console = System.out
        val output = ByteArrayOutputStream()
        System.setOut(PrintStream(output, true))
        try {
            block()
        } finally {
            System.setOut(console)
        }
        return output
            .toString()
            .lines()
            .filter { "WARN" in it && text in it }
            .map { it.substringAfter(" -- ") }
    }

    private fun parameterNames(operation: String): List<String> =
        parse()
            .clients
            .flatMap { it.operations }
            .first { it.name == operation }
            .parameters
            .map { it.camelCaseName }

    @Test
    fun `GIVEN parameters with the same name WHEN parsing THEN their location is added to the name of the next ones`() {
        // idHeader is the own name of another parameter.
        assertEquals(listOf("id", "idQuery", "idHeader2", "idCookie", "idHeader"), parameterNames("GetUser"))
        assertEquals(listOf("kind", "kindQuery", "userId", "userIdQuery"), parameterNames("ListItems"))
    }

    @Test
    fun `GIVEN servers of paths and operations WHEN parsing THEN the ones that are not the server of the document are reported`() {
        listOf("3.0.3", "3.1.0", "3.2.0").forEach { version ->
            assertEquals(
                listOf(
                    "Server ignored: https://uploads.example.com - use it as the baseUrl of the client that calls post /uploads",
                    "Server ignored: https://other.example.com - use it as the baseUrl of the client that calls put /uploads",
                ).sorted(),
                warnings("Server ignored") { parse(version) }.sorted(),
                version,
            )
        }
    }

    @Test
    fun `GIVEN form with fields and additionalProperties WHEN parsing THEN the loss of the other fields is reported`() {
        val file = File.createTempFile("open-form", ".json").apply { deleteOnExit() }
        file.writeText(
            """
            {
              "openapi": "3.0.3",
              "info": { "title": "form", "version": "1" },
              "paths": { "/uploads": { "post": {
                "operationId": "search",
                "requestBody": { "content": { "application/x-www-form-urlencoded": { "schema": {
                  "type": "object",
                  "properties": { "name": { "type": "string" } },
                  "additionalProperties": { "type": "string" }
                } } } },
                "responses": { "204": { "description": "OK" } }
              } } }
            }
            """.trimIndent(),
        )
        val config = ApiGeneratorConfiguration(openApiFile = file.path)

        assertEquals(
            listOf("Additional properties of the form of Search ignored - only the declared fields are generated"),
            warnings("Additional properties") { OpenApiSpecificationParser(config).parse(config.operationFilter) },
        )
    }
}
