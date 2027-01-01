package org.litote.openapi.ktor.client.generator.plugin

import org.gradle.api.internal.project.ProjectInternal
import org.gradle.testfixtures.ProjectBuilder
import org.gradle.testkit.runner.internal.PluginUnderTestMetadataReading
import org.jetbrains.kotlin.gradle.dsl.KotlinJvmProjectExtension
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension
import org.jetbrains.kotlin.gradle.dsl.KotlinProjectExtension
import org.junit.jupiter.api.io.TempDir
import java.io.File
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals

/** Checks the integration with the Kotlin Gradle plugin, whose version is the one of the user. */
internal class KotlinPluginTest {
    @TempDir
    lateinit var projectDir: File

    private val generatedSources get() = projectDir.resolve("build/generated/src/main/kotlin")

    /** Applies the Kotlin plugin [kotlinPluginId] and the generator, then evaluates the project. */
    private fun evaluateProject(
        kotlinPluginId: String,
        configureKotlin: (ProjectInternal) -> Unit = {},
    ): ProjectInternal {
        val project = ProjectBuilder.builder().withProjectDir(projectDir).build() as ProjectInternal
        project.pluginManager.apply(kotlinPluginId)
        project.pluginManager.apply(GeneratorPlugin::class.java)
        configureKotlin(project)
        project.extensions.getByType(ApiClientGeneratorsExtension::class.java).generators.create("test") {
            it.outputDirectory.set(projectDir.resolve("build/generated"))
        }
        project.evaluate()
        return project
    }

    /** The tasks that any task reading the sources of [sourceSet] depends on, whatever its name. */
    private fun KotlinProjectExtension.sourceDependencies(sourceSet: String): Set<String> =
        sourceSets
            .getByName(sourceSet)
            .kotlin.buildDependencies
            .getDependencies(null)
            .map { it.name }
            .toSet()

    private fun KotlinProjectExtension.sourceDirectories(sourceSet: String): Set<File> = sourceSets.getByName(sourceSet).kotlin.srcDirs

    @Test
    fun `GIVEN the runtime classpath of the plugin THEN it does not impose a version of the Kotlin Gradle plugin`() {
        val kotlinPlugins =
            PluginUnderTestMetadataReading
                .readImplementationClasspath()
                .map { it.name }
                .filter { it.startsWith("kotlin-gradle-plugin") }

        assertEquals(emptyList(), kotlinPlugins)
    }

    @Test
    fun `GIVEN a Kotlin JVM project WHEN evaluated THEN the generated code is in the main source set`() {
        val project = evaluateProject("org.jetbrains.kotlin.jvm")

        val kotlin = project.extensions.getByType(KotlinJvmProjectExtension::class.java)
        assertContains(kotlin.sourceDirectories("main"), generatedSources)
        assertContains(kotlin.sourceDependencies("main"), "generateTest")
    }

    @Test
    fun `GIVEN a Kotlin Multiplatform project WHEN evaluated THEN the generated code is in the commonMain source set`() {
        val project =
            evaluateProject("org.jetbrains.kotlin.multiplatform") {
                it.extensions.getByType(KotlinMultiplatformExtension::class.java).jvm()
            }

        val kotlin = project.extensions.getByType(KotlinMultiplatformExtension::class.java)
        assertContains(kotlin.sourceDirectories("commonMain"), generatedSources)
        assertContains(kotlin.sourceDependencies("commonMain"), "generateTest")
    }

    @Test
    fun `GIVEN an Android target WHEN evaluated THEN the preparation of its ART profile depends on the generation`() {
        val artProfileTask = "prepareAndroidMainArtProfile"
        val project = evaluateProject("org.jetbrains.kotlin.multiplatform") { it.tasks.register(artProfileTask) }

        val task = project.tasks.getByName(artProfileTask)
        assertContains(task.taskDependencies.getDependencies(task).map { it.name }, "generateTest")
    }
}
