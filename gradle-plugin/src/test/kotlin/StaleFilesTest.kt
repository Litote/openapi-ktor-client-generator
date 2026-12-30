package org.litote.openapi.ktor.client.generator.plugin

import org.gradle.testfixtures.ProjectBuilder
import org.junit.jupiter.api.io.TempDir
import org.litote.openapi.ktor.client.generator.SharedModelGranularity
import org.litote.openapi.ktor.client.generator.SplitGranularity
import java.io.File
import java.nio.file.Files
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** The files that are no longer generated are deleted, and only them. */
internal class StaleFilesTest {
    @TempDir
    lateinit var projectDir: File

    private val outputDirectory get() = projectDir.resolve("output")
    private val sources get() = outputDirectory.resolve("src/main/kotlin")

    private fun generate(
        vararg tags: String,
        taskName: String = "generateTest",
        basePackage: String = "com.example",
        skip: Boolean = false,
    ) {
        val project = ProjectBuilder.builder().withProjectDir(projectDir).build()
        val task = project.tasks.register(taskName, GenerateTask::class.java).get()
        task.openApiFile.set(writeSpec(projectDir.resolve("$taskName.json"), *tags))
        task.outputDirectory.set(outputDirectory)
        task.basePackage.set(basePackage)
        task.skip.set(skip)
        task.splitByClient.set(false)
        task.splitGranularity.set(SplitGranularity.BY_TAG)
        task.sharedModelGranularity.set(SharedModelGranularity.SHARED_ALL)
        task.generate()
    }

    private fun clients(basePackage: String = "com.example"): Set<String> =
        sources
            .resolve(basePackage.replace('.', '/'))
            .walkTopDown()
            .filter { it.name.endsWith("Client.kt") }
            .map { it.name }
            .toSet()

    @Test
    fun `GIVEN client removed from the spec WHEN generating THEN its file is deleted`() {
        generate("Items", "Orders")
        assertEquals(setOf("ItemsClient.kt", "OrdersClient.kt"), clients())

        generate("Items")

        assertEquals(setOf("ItemsClient.kt"), clients())
    }

    @Test
    fun `GIVEN file that is not generated WHEN generating THEN it is kept`() {
        generate("Items", "Orders")
        val manualFile = sources.resolve("com/example/client/Manual.kt").apply { writeText("// manual") }

        generate("Items")

        assertTrue(manualFile.exists())
    }

    @Test
    fun `GIVEN another base package WHEN generating THEN the old package is deleted`() {
        generate("Items")

        generate("Items", basePackage = "com.other")

        assertFalse(sources.resolve("com/example").exists())
        assertEquals(setOf("ItemsClient.kt"), clients("com.other"))
    }

    @Test
    fun `GIVEN two tasks with the same output directory WHEN one no longer generates a file THEN the one of the other is kept`() {
        generate("Items", "Orders", taskName = "generateFirst")
        generate("Items", "Orders", taskName = "generateSecond")

        generate("Items", taskName = "generateFirst")
        assertEquals(setOf("ItemsClient.kt", "OrdersClient.kt"), clients())

        generate("Items", taskName = "generateSecond")
        assertEquals(setOf("ItemsClient.kt"), clients())
    }

    @Test
    fun `GIVEN skipped generation THEN no file is deleted`() {
        generate("Items", "Orders")

        generate("Items", skip = true)

        assertEquals(setOf("ItemsClient.kt", "OrdersClient.kt"), clients())
    }

    @Test
    fun `GIVEN manifest with a path outside the output directory WHEN generating THEN this file is kept`() {
        generate("Items")
        val otherFile = projectDir.resolve("other.kt").apply { writeText("// other") }
        val manifest = outputDirectory.listFiles().orEmpty().single { it.isFile }
        manifest.appendText("../other.kt\n")

        generate("Items")

        assertTrue(otherFile.exists())
    }

    /** A hard link stands for the two names of a file when the file system ignores the case. */
    @Test
    fun `GIVEN generated file whose name only changes of case WHEN both names are the same file THEN it is kept`() {
        val file = sources.resolve("Item.kt").apply { parentFile.mkdirs() }.apply { writeText("// item") }
        val manifest = GeneratedFilesManifest(outputDirectory, "test")
        manifest.update(setOf("src/main/kotlin/Item.kt"))
        val renamedFile = sources.resolve("ITEM.kt")
        if (!renamedFile.exists()) Files.createLink(renamedFile.toPath(), file.toPath())

        manifest.update(setOf("src/main/kotlin/ITEM.kt"))

        assertTrue(file.exists())
    }

    @Test
    fun `GIVEN file whose name only changes of case WHEN they are different files THEN the old one is deleted`() {
        val file = sources.resolve("Item.kt").apply { parentFile.mkdirs() }.apply { writeText("// item") }
        val manifest = GeneratedFilesManifest(outputDirectory, "test")
        manifest.update(setOf("src/main/kotlin/Item.kt"))
        val renamedFile = sources.resolve("ITEM.kt")
        // Not possible when the file system ignores the case.
        if (renamedFile.exists()) return
        renamedFile.writeText("// item")

        manifest.update(setOf("src/main/kotlin/ITEM.kt"))

        assertFalse(file.exists())
        assertTrue(renamedFile.exists())
    }
}
