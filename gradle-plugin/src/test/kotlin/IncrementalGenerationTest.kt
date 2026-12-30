package org.litote.openapi.ktor.client.generator.plugin

import org.gradle.testkit.runner.GradleRunner
import org.gradle.testkit.runner.TaskOutcome
import org.junit.jupiter.api.io.TempDir
import java.io.File
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals

/** Runs real builds, to check when Gradle generates the code again. */
internal class IncrementalGenerationTest {
    @TempDir
    lateinit var projectDir: File

    private val clientFile get() = projectDir.resolve("build/api-test/src/main/kotlin/org/example/client/ItemsClient.kt")

    @BeforeTest
    fun createProject() {
        projectDir.resolve("settings.gradle.kts").writeText(
            """
            rootProject.name = "test"
            buildCache { local { directory = file("build-cache") } }
            """.trimIndent(),
        )
        writeSpec(projectDir.resolve("src/main/openapi/test.json").also { it.parentFile.mkdirs() }, "Items")
    }

    /**
     * Declares a module that adds a header to each file: the property `header` of the build, then [codeVersion]. The code of the
     * module contains [codeVersion]; [cacheKey] is a Kotlin expression.
     */
    private fun writeBuildScript(
        codeVersion: String,
        cacheKey: String?,
    ) {
        projectDir.resolve("build.gradle.kts").writeText(
            """
            import org.litote.openapi.ktor.client.generator.ApiGeneratorModule
            import org.litote.openapi.ktor.client.generator.domain.GeneratedFileSpec

            plugins { id("org.litote.openapi.ktor.client.generator.gradle") }

            class CodeVersion { fun text(): String = "$codeVersion" }

            class HeaderModule(private val header: String) : ApiGeneratorModule {
                ${cacheKey?.let { "override val cacheKey: String get() = $it" }.orEmpty()}
                override fun transformFile(file: GeneratedFileSpec): GeneratedFileSpec =
                    file.copy(content = "// " + header + " " + CodeVersion().text() + "\n" + file.content)
            }

            apiClientGenerator {
                generators {
                    create("test") { customModules.add(HeaderModule(providers.gradleProperty("header").get())) }
                }
            }
            """.trimIndent(),
        )
    }

    private fun generate(vararg arguments: String): TaskOutcome? =
        GradleRunner
            .create()
            .withProjectDir(projectDir)
            .withPluginClasspath()
            .withArguments("generateTest", "--build-cache", "--stacktrace", *arguments)
            .build()
            .task(":generateTest")
            ?.outcome

    @Test
    fun `GIVEN custom module with a cacheKey WHEN nothing changes THEN the code is not generated again`() {
        writeBuildScript(codeVersion = "v1", cacheKey = "header")

        assertEquals(TaskOutcome.SUCCESS, generate("-Pheader=a"))
        assertEquals(TaskOutcome.UP_TO_DATE, generate("-Pheader=a"))
        projectDir.resolve("build").deleteRecursively()
        assertEquals(TaskOutcome.FROM_CACHE, generate("-Pheader=a"))
    }

    @Test
    fun `GIVEN custom module with a cacheKey WHEN the key changes THEN the code is generated again`() {
        writeBuildScript(codeVersion = "v1", cacheKey = "header")
        generate("-Pheader=a")

        assertEquals(TaskOutcome.SUCCESS, generate("-Pheader=b"))
        assertContains(clientFile.readText(), "// b v1")
    }

    @Test
    fun `GIVEN custom module with a cacheKey WHEN only the code that it uses changes THEN the code is generated again`() {
        writeBuildScript(codeVersion = "v1", cacheKey = "header")
        generate("-Pheader=a")
        writeBuildScript(codeVersion = "v2", cacheKey = "header")

        assertEquals(TaskOutcome.SUCCESS, generate("-Pheader=a"))
        assertContains(clientFile.readText(), "// a v2")
    }

    @Test
    fun `GIVEN custom module without cacheKey THEN the code is always generated`() {
        writeBuildScript(codeVersion = "v1", cacheKey = null)
        generate("-Pheader=a")

        assertEquals(TaskOutcome.SUCCESS, generate("-Pheader=b"))
        assertContains(clientFile.readText(), "// b v1")
        projectDir.resolve("build").deleteRecursively()
        assertEquals(TaskOutcome.SUCCESS, generate("-Pheader=b"))
    }

    /** The module is not declared in the build script: Gradle cannot load such a class with the injected classpath of TestKit. */
    @Test
    fun `GIVEN custom module WHEN the configuration cache is reused THEN the module is applied`() {
        projectDir.resolve("build.gradle.kts").writeText(
            """
            import org.litote.openapi.ktor.client.generator.module.kotlintimeinstant.InstantPrecision
            import org.litote.openapi.ktor.client.generator.module.kotlintimeinstant.KotlinTimeInstantModule

            plugins { id("org.litote.openapi.ktor.client.generator.gradle") }

            apiClientGenerator {
                generators {
                    create("test") { customModules.add(KotlinTimeInstantModule(InstantPrecision.SECONDS)) }
                }
            }
            """.trimIndent(),
        )
        generate("--configuration-cache")
        projectDir.resolve("build").deleteRecursively()
        projectDir.resolve("build-cache").deleteRecursively()

        assertEquals(TaskOutcome.SUCCESS, generate("--configuration-cache"))
        assertContains(clientFile.resolveSibling("StringFormatSerializers.kt").readText(), "fromEpochSeconds(it.epochSeconds)")
    }
}
