package org.litote.openapi.ktor.client.generator.plugin

import org.gradle.testfixtures.ProjectBuilder
import org.gradle.testkit.runner.GradleRunner
import org.junit.jupiter.api.io.TempDir
import java.io.File
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertFails
import kotlin.test.assertTrue

/** Checks the granularity options of the DSL and of the command line. */
internal class GranularityOptionsTest {
    @TempDir
    lateinit var projectDir: File

    @BeforeTest
    fun createProject() {
        projectDir.resolve("settings.gradle.kts").writeText("rootProject.name = \"test\"\n")
        writeSpec(projectDir.resolve("src/main/openapi/test.json").also { it.parentFile.mkdirs() }, "Items")
        writeBuildScript()
    }

    private fun writeBuildScript(generatorConfig: String = "") {
        projectDir.resolve("build.gradle.kts").writeText(
            """
            import org.litote.openapi.ktor.client.generator.SharedModelGranularity
            import org.litote.openapi.ktor.client.generator.SplitGranularity

            plugins { id("org.litote.openapi.ktor.client.generator.gradle") }

            apiClientGenerator { generators { create("test") { $generatorConfig } } }
            """.trimIndent(),
        )
    }

    /** Configures `initApiClientSubproject` in the test process, with [properties] given as `-P` options. */
    private fun initSubprojectTask(vararg properties: Pair<String, String>): InitSubprojectTask {
        val project = ProjectBuilder.builder().withProjectDir(projectDir).build()
        properties.forEach { (name, value) -> project.extensions.extraProperties.set(name, value) }
        project.pluginManager.apply(GeneratorPlugin::class.java)
        return project.tasks.named("initApiClientSubproject", InitSubprojectTask::class.java).get()
    }

    private fun Throwable.messages(): String = generateSequence(this) { it.cause }.joinToString("\n") { it.message.orEmpty() }

    @Test
    fun `GIVEN granularities set with the enums WHEN generating THEN they are applied`() {
        writeBuildScript(
            "splitByClient = true; targetClientName = \"ItemsClient\"; " +
                "splitGranularity = SplitGranularity.BY_TAG; sharedModelGranularity = SharedModelGranularity.SHARED_PER_GROUP",
        )

        GradleRunner
            .create()
            .withProjectDir(projectDir)
            .withPluginClasspath()
            .withArguments("generateTest")
            .build()

        assertTrue(projectDir.resolve("build/api-test/src/main/kotlin/org/example/client/ItemsClient.kt").exists())
    }

    @Test
    fun `GIVEN granularities on the command line WHEN initSubproject THEN the build scripts use the enums`() {
        initSubprojectTask(
            "openApiFile" to "src/main/openapi/test.json",
            "splitByClient" to "true",
            "splitGranularity" to "BY_TAG_AND_PATH",
            "sharedModelGranularity" to "SHARED_PER_GROUP",
        ).initSubproject()

        val script = projectDir.resolve("shared/build.gradle.kts").readText()
        assertContains(script, "splitGranularity.set(org.litote.openapi.ktor.client.generator.SplitGranularity.BY_TAG_AND_PATH)")
        assertContains(
            script,
            "sharedModelGranularity.set(org.litote.openapi.ktor.client.generator.SharedModelGranularity.SHARED_PER_GROUP)",
        )
    }

    @Test
    fun `GIVEN an unknown split granularity on the command line WHEN initSubproject THEN the error lists the accepted values`() {
        val error = assertFails { initSubprojectTask("splitGranularity" to "BY_PATH") }

        assertContains(
            error.messages(),
            "Invalid value 'BY_PATH' for -PsplitGranularity, expected one of: BY_TAG, BY_TAG_AND_PATH, BY_TAG_AND_OPERATION",
        )
    }

    @Test
    fun `GIVEN an unknown shared model granularity on the command line WHEN initSubproject THEN the error lists the accepted values`() {
        val error = assertFails { initSubprojectTask("sharedModelGranularity" to "PER_GROUP") }

        assertContains(
            error.messages(),
            "Invalid value 'PER_GROUP' for -PsharedModelGranularity, expected one of: SHARED_ALL, SHARED_PER_GROUP",
        )
    }
}
