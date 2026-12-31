package org.litote.openapi.ktor.client.generator

import nested.all.of.api.model.Base
import nested.all.of.api.model.Child
import nested.all.of.api.model.Middle
import org.junit.jupiter.api.io.TempDir
import org.litote.openapi.ktor.client.generator.domain.ModelSpec
import org.litote.openapi.ktor.client.generator.domain.collectModelRefs
import java.io.File
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** `allOf` on several levels, with the compiled `nested-all-of-api` snapshot of `nested-all-of.json`. */
class NestedAllOfTest {
    @TempDir
    lateinit var tempDir: File

    @Test
    fun `GIVEN allOf on two levels THEN the class implements the interface of each level`() {
        val child = Child(id = "a", origin = "b", status = Base.Status.ON, level = Middle.Level.LOW)
        val base: Base = child

        assertEquals("a", base.id)
        assertEquals("b", (base as Middle).origin)
    }

    @Test
    fun `GIVEN interface with a parent WHEN collecting its references THEN the parent is included`() {
        val middle = ModelSpec.InterfaceSpec(name = "Middle", properties = emptyList(), interfaceParentNames = listOf("Base"))

        assertEquals(setOf("Base"), collectModelRefs(middle))
    }

    @Test
    fun `GIVEN schemas that contain each other with allOf WHEN generating THEN their properties are merged`() {
        val specification = tempDir.resolve("loop.json")
        specification.writeText(
            """
            {
              "openapi": "3.1.0",
              "info": { "title": "loop", "version": "1" },
              "paths": { "/first": { "get": { "tags": ["loop"], "operationId": "getFirst", "responses": { "200": {
                "description": "OK",
                "content": { "application/json": { "schema": { "${'$'}ref": "#/components/schemas/First" } } }
              } } } } },
              "components": { "schemas": {
                "First": { "allOf": [{ "${'$'}ref": "#/components/schemas/Second" }, { "properties": { "a": { "type": "string" } } }] },
                "Second": { "allOf": [{ "${'$'}ref": "#/components/schemas/First" }, { "properties": { "b": { "type": "string" } } }] }
              } }
            }
            """.trimIndent(),
        )

        val result = generate(ApiGeneratorConfiguration(openApiFile = specification.path, outputDirectory = tempDir.path))

        assertTrue(result.isSuccess, "$result")
        val first = tempDir.walkTopDown().first { it.name == "First.kt" }.readText()
        assertContains(first, "val a: String?")
        assertContains(first, "val b: String?")
    }
}
