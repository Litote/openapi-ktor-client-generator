package org.litote.openapi.ktor.client.generator.plugin

import org.gradle.testfixtures.ProjectBuilder
import org.gradle.testkit.runner.GradleRunner
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.io.TempDir
import java.io.File
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class AnyOfModeOptionTest {
    @TempDir
    lateinit var projectDir: File

    @BeforeEach
    fun writeSpecification() {
        projectDir.resolve("settings.gradle.kts").writeText("rootProject.name = \"test\"")
        projectDir.resolve("src/main/openapi").mkdirs()
        projectDir.resolve("src/main/openapi/test.json").writeText(SPECIFICATION)
    }

    private fun initSubproject(vararg properties: Pair<String, String>) {
        val project = ProjectBuilder.builder().withProjectDir(projectDir).build()
        (properties.toMap() + ("openApiFile" to "src/main/openapi/test.json")).forEach { (name, value) ->
            project.extensions.extraProperties.set(name, value)
        }
        project.pluginManager.apply(GeneratorPlugin::class.java)
        project.tasks
            .named("initApiClientSubproject", InitSubprojectTask::class.java)
            .get()
            .initSubproject()
    }

    private fun buildScripts(): Map<String, String> =
        projectDir
            .walkTopDown()
            .filter { it.name == "build.gradle.kts" }
            .associate { it.parentFile.name to it.readText() }

    @Test
    fun `GIVEN the sealed mode in the DSL WHEN generating THEN an anyOf is a sealed interface`() {
        projectDir.resolve("build.gradle.kts").writeText(
            """
            import org.litote.openapi.ktor.client.generator.AnyOfMode

            plugins {
                id("org.litote.openapi.ktor.client.generator.gradle")
            }
            apiClientGenerator {
                generators {
                    create("test") { anyOfMode = AnyOfMode.SEALED }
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

        assertTrue(projectDir.resolve("build/api-test/src/main/kotlin/org/example/model/ChargeMethod.kt").exists())
    }

    @Test
    fun `GIVEN the sealed mode on the command line WHEN initSubproject THEN every build script uses it`() {
        initSubproject("splitByClient" to "true", "sharedModelGranularity" to "SHARED_PER_GROUP", "anyOfMode" to "SEALED")

        val scripts = buildScripts()
        assertTrue(scripts.keys.containsAll(listOf("shared", "shared-charge-refund", "charge-client", "refund-client")), "${scripts.keys}")
        scripts.values.forEach { assertContains(it, "anyOfMode.set(org.litote.openapi.ktor.client.generator.AnyOfMode.SEALED)") }
    }

    @Test
    fun `GIVEN no mode on the command line WHEN initSubproject THEN the build script does not contain it`() {
        initSubproject()

        assertFalse("anyOfMode" in buildScripts().getValue("test"))
    }

    private companion object {
        fun operation(tag: String): String =
            """{ "get": { "tags": ["$tag"], "operationId": "get$tag", "responses": { "200": { "description": "OK",
            "content": { "application/json": { "schema": { "${'$'}ref": "#/components/schemas/Charge" } } } } } } }"""

        fun schema(property: String): String =
            """{ "type": "object", "required": ["$property"], "properties": { "$property": { "type": "string" } } }"""

        val SPECIFICATION =
            """
            {
              "openapi": "3.1.0",
              "info": { "title": "test", "version": "1" },
              "paths": { "/charges": ${operation("charge")}, "/refunds": ${operation("refund")} },
              "components": { "schemas": {
                "Charge": { "type": "object", "properties": { "method": { "anyOf": [
                  { "${'$'}ref": "#/components/schemas/Card" }, { "${'$'}ref": "#/components/schemas/Account" }
                ] } } },
                "Card": ${schema("last4")},
                "Account": ${schema("iban")}
              } }
            }
            """.trimIndent()
    }
}
