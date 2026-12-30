package org.litote.openapi.ktor.client.generator

import java.io.File
import java.nio.file.Files
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals

/** Models only used by the fields of a form, in split-by-client mode. */
class SplitFormTest {
    private val outputDirectory: File = Files.createTempDirectory("split-form").toFile()

    @AfterTest
    fun deleteOutput() {
        outputDirectory.deleteRecursively()
    }

    private fun generatedModels(targetClientName: String?): Set<String> {
        generate(
            ApiGeneratorConfiguration(
                openApiFile = "src/test/resources/split-form.json",
                outputDirectory = outputDirectory.absolutePath,
                basePackage = "org.example",
                splitByClient = true,
                targetClientName = targetClientName,
            ),
        )
        return outputDirectory
            .walkTopDown()
            .filter { it.isFile && it.parentFile.name == "model" }
            .map { it.name }
            .toSet()
    }

    @Test
    fun `GIVEN model only used by the form of a client WHEN generating the client THEN the model is generated with it`() {
        assertEquals(setOf("Role.kt"), generatedModels("UserClient"))
    }

    @Test
    fun `GIVEN model used by a form and another client WHEN generating the shared code THEN only this model is generated`() {
        assertEquals(setOf("Status.kt"), generatedModels(null))
    }
}
