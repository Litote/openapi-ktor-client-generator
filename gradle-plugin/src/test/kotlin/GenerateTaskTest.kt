package org.litote.openapi.ktor.client.generator.plugin

import org.gradle.api.GradleException
import org.gradle.testfixtures.ProjectBuilder
import org.junit.jupiter.api.io.TempDir
import org.litote.openapi.ktor.client.generator.ApiGeneratorModule
import org.litote.openapi.ktor.client.generator.SharedModelGranularity
import org.litote.openapi.ktor.client.generator.SplitGranularity
import org.litote.openapi.ktor.client.generator.domain.GeneratedFileSpec
import org.litote.openapi.ktor.client.generator.module.kotlintimeinstant.InstantPrecision
import org.litote.openapi.ktor.client.generator.module.kotlintimeinstant.KotlinTimeInstantModule
import java.io.File
import java.nio.file.Files
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

internal class GenerateTaskTest {
    @TempDir
    lateinit var tempDir: File

    private fun buildTask(skip: Boolean = true): GenerateTask {
        val project = ProjectBuilder.builder().withProjectDir(tempDir).build()
        val task = project.tasks.register("generateTest", GenerateTask::class.java).get()
        task.openApiFile.set(File("src/test/resources/openapi.json"))
        task.outputDirectory.set(tempDir)
        task.basePackage.set("com.example")
        task.skip.set(skip)
        task.splitByClient.set(false)
        task.splitGranularity.set(SplitGranularity.BY_TAG)
        task.sharedModelGranularity.set(SharedModelGranularity.SHARED_ALL)
        task.allowedPaths.set(emptySet())
        task.additionalSharedGroupPackages.set(emptyMap())
        return task
    }

    private fun writeSpec(): File =
        tempDir.resolve("openapi.json").also {
            it.writeText(
                """
                {
                  "openapi": "3.0.0",
                  "info": { "title": "Test", "version": "1.0" },
                  "paths": {
                    "/items": {
                      "get": {
                        "tags": ["Items"],
                        "operationId": "listItems",
                        "responses": { "200": { "description": "ok" } }
                      }
                    }
                  }
                }
                """.trimIndent(),
            )
        }

    @Test
    fun `GIVEN unknown module id WHEN generating THEN the task fails and lists the available modules`() {
        val task = buildTask(skip = false)
        task.modulesIds.addAll("UnknownEnumValueModule", "BasicAuthModule")

        val message = assertFailsWith<GradleException> { task.generate() }.message.orEmpty()

        assertTrue("Unknown module in modulesIds: BasicAuthModule." in message, message)
        assertTrue("UnknownEnumValueModule" in message, message)
    }

    @Test
    fun `GIVEN unknown module id WHEN the generation is skipped THEN the task succeeds`() {
        val task = buildTask(skip = true)
        task.modulesIds.add("NonExistentModule")

        task.generate()
    }

    @Test
    fun `GIVEN customModules WHEN generating THEN custom module transforms are applied`() {
        val specFile = writeSpec()
        val outputDir = Files.createTempDirectory("generate-task-custom-module-test").toFile()
        try {
            val headerComment = "// custom module header"
            val project = ProjectBuilder.builder().withProjectDir(tempDir).build()
            val task = project.tasks.register("generateCustom", GenerateTask::class.java).get()
            task.openApiFile.set(specFile)
            task.outputDirectory.set(outputDir)
            task.basePackage.set("com.example")
            task.skip.set(false)
            task.splitByClient.set(false)
            task.splitGranularity.set(SplitGranularity.BY_TAG)
            task.sharedModelGranularity.set(SharedModelGranularity.SHARED_ALL)
            task.allowedPaths.set(emptySet())
            task.additionalSharedGroupPackages.set(emptyMap())
            task.customModules.add(
                object : ApiGeneratorModule {
                    override fun transformFile(file: GeneratedFileSpec): GeneratedFileSpec =
                        file.copy(content = "$headerComment\n" + file.content)
                },
            )

            task.generate()

            val generatedFiles = outputDir.walkTopDown().filter { it.isFile && it.extension == "kt" }.toList()
            assertTrue(generatedFiles.isNotEmpty(), "Should generate at least one file")
            assertTrue(
                generatedFiles.all { it.readText().startsWith(headerComment) },
                "All generated files should start with the custom module header",
            )
        } finally {
            outputDir.deleteRecursively()
        }
    }

    @Test
    fun `GIVEN userAgent WHEN generating THEN ClientConfiguration uses it as default User-Agent`() {
        val outputDir = Files.createTempDirectory("generate-task-user-agent-test").toFile()
        try {
            val task = buildTask(skip = false)
            task.openApiFile.set(writeSpec())
            task.outputDirectory.set(outputDir)
            task.userAgent.set("MyApp/1.0 (+https://example.com)")

            task.generate()

            val clientConfiguration = outputDir.walkTopDown().first { it.name == "ClientConfiguration.kt" }
            assertTrue(
                clientConfiguration.readText().contains("userAgent: String? = \"MyApp/1.0 (+https://example.com)\""),
                "ClientConfiguration should use the configured User-Agent as default value",
            )
        } finally {
            outputDir.deleteRecursively()
        }
    }

    @Test
    fun `GIVEN platform engine WHEN generating THEN ClientConfiguration lets Ktor select the engine`() {
        val outputDir = Files.createTempDirectory("generate-task-engine-test").toFile()
        try {
            val task = buildTask(skip = false)
            task.openApiFile.set(writeSpec())
            task.outputDirectory.set(outputDir)
            task.engine.set("platform")

            task.generate()

            val clientConfiguration = outputDir.walkTopDown().first { it.name == "ClientConfiguration.kt" }
            assertTrue(
                clientConfiguration.readText().contains("engine: HttpClientEngineFactory<*>? = null"),
                "ClientConfiguration should not set a default engine",
            )
        } finally {
            outputDir.deleteRecursively()
        }
    }

    @Test
    fun `GIVEN customModules THEN their classes and cache keys are inputs of the task`() {
        val task = buildTask()
        task.customModules.add(KotlinTimeInstantModule(InstantPrecision.SECONDS))
        val moduleWithoutKey = object : ApiGeneratorModule {}
        task.customModules.add(moduleWithoutKey)

        assertEquals(listOf(KotlinTimeInstantModule::class.java, moduleWithoutKey.javaClass), task.customModuleTypes)
        assertEquals(listOf("SECONDS", "null"), task.customModuleKeys)
    }
}
