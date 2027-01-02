package org.litote.openapi.ktor.client.generator.plugin

import org.gradle.testkit.runner.GradleRunner
import org.junit.jupiter.api.io.TempDir
import java.io.File
import kotlin.test.Test
import kotlin.test.assertContains

class ExplicitNullOptionTest {
    @TempDir
    lateinit var projectDir: File

    @Test
    fun `GIVEN the explicit null option in the DSL WHEN generating THEN the requests use Optional`() {
        val body = """{ "application/json": { "schema": { "${'$'}ref": "#/components/schemas/Update" } } }"""
        val operation = """{ "requestBody": { "content": $body }, "responses": { "204": { "description": "OK" } } }"""
        val schema = """{ "type": "object", "properties": { "name": { "type": ["string", "null"] } } }"""
        projectDir.resolve("settings.gradle.kts").writeText("rootProject.name = \"test\"")
        projectDir.resolve("src/main/openapi").mkdirs()
        projectDir.resolve("src/main/openapi/test.json").writeText(
            """
            { "openapi": "3.1.0", "info": { "title": "test", "version": "1" },
              "paths": { "/x": { "patch": $operation } }, "components": { "schemas": { "Update": $schema } } }
            """.trimIndent(),
        )
        projectDir.resolve("build.gradle.kts").writeText(
            """
            plugins {
                id("org.litote.openapi.ktor.client.generator.gradle")
            }
            apiClientGenerator {
                generators {
                    create("test") { explicitNull = true }
                }
            }
            """.trimIndent(),
        )

        GradleRunner
            .create()
            .withProjectDir(projectDir)
            .withPluginClasspath()
            .withArguments("generateTest")
            .build()

        val update = projectDir.resolve("build/api-test/src/main/kotlin/org/example/model/Update.kt").readText()
        assertContains(update, "val name: Optional<String?> = Optional.Absent")
    }
}
