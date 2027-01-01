package org.litote.openapi.ktor.client.generator.plugin

import org.gradle.api.internal.project.ProjectInternal
import org.gradle.testfixtures.ProjectBuilder
import org.junit.jupiter.api.io.TempDir
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals

private const val GENERATOR = InitSubprojectTask.PLUGIN_ID

/** Checks the integration with the Android plugins of the modules without Kotlin Multiplatform. */
internal class AndroidPluginTest {
    @TempDir
    lateinit var projectDir: File

    /** Applies [plugins] in this order, and checks that the code of two generators is only in the [expectedSources] of every variant. */
    private fun assertGeneratedSources(
        vararg plugins: String,
        expectedSources: (FakeSources) -> FakeSourceDirectories = { it.kotlin },
    ) {
        val project = ProjectBuilder.builder().withProjectDir(projectDir).build() as ProjectInternal
        plugins.forEach { project.pluginManager.apply(it) }
        val generators = project.extensions.getByType(ApiClientGeneratorsExtension::class.java).generators
        listOf("first", "second").forEach { name ->
            generators.create(name) { it.outputDirectory.set(projectDir.resolve("build/$name")) }
        }

        project.evaluate()

        val variants = project.extensions.getByType(FakeAndroidComponents::class.java).variants
        variants.map { it.sources }.forEach { sources ->
            val directories = expectedSources(sources).directories
            assertEquals(
                listOf("first", "second").map { projectDir.resolve("build/$it/src/main/kotlin") },
                directories.map { it.get().asFile },
            )
            assertEquals(directories, sources.java.directories + sources.kotlin.directories)
            val dependencies = project.files(directories).buildDependencies.getDependencies(null)
            assertEquals(setOf("generateFirst", "generateSecond"), dependencies.map { it.name }.toSet())
        }
    }

    @Test
    fun `GIVEN an Android library WHEN evaluated THEN the generated code is in the sources of every variant`() {
        assertGeneratedSources("com.android.library", GENERATOR)
    }

    @Test
    fun `GIVEN an Android application WHEN evaluated THEN the generated code is in the sources of every variant`() {
        assertGeneratedSources("com.android.application", GENERATOR)
    }

    @Test
    fun `GIVEN the Android plugin applied after the generator WHEN evaluated THEN the generated code is in the sources`() {
        assertGeneratedSources(GENERATOR, "com.android.library")
    }

    @Test
    fun `GIVEN an Android library without built-in Kotlin WHEN evaluated THEN the generated code is in the Java sources`() {
        assertGeneratedSources("com.android.library", "org.jetbrains.kotlin.android", GENERATOR) { it.java }
    }
}
