package org.litote.openapi.ktor.client.generator

import org.junit.jupiter.api.parallel.Execution
import org.junit.jupiter.api.parallel.ExecutionMode
import org.litote.openapi.ktor.client.generator.port.ApiTypeMappingConfig
import org.litote.openapi.ktor.client.generator.port.StringFormatType
import java.io.File
import kotlin.test.Test
import kotlin.test.assertTrue
import kotlin.test.fail

/**
 * Snapshot-based tests for validating generated code.
 *
 * These tests compare the generated output against "golden" reference files stored
 * in `src/test/resources/snapshots/`.
 *
 * To update snapshots when intentional changes are made to the generator:
 * - Run tests with `UPDATE_SNAPSHOTS=true ./gradlew :generator:test`
 * - Or set the system property: `-DupdateSnapshots=true`
 *
 * The test will fail if generated code differs from snapshots (unless updating).
 */
@Execution(ExecutionMode.SAME_THREAD)
class SnapshotTest {
    companion object {
        private const val SNAPSHOTS_DIR = "src/test/resources/snapshots"
        private const val OUTPUT_DIR = "build/snapshot-test-output"

        // Same suffix as KotlinTimeInstantModule with the default precision, which is not a generator dependency.
        private const val MILLISECONDS_INSTANT_SUFFIX =
            ".let { kotlin.time.Instant.fromEpochSeconds(it.epochSeconds, it.nanosecondsOfSecond / 1_000_000 * 1_000_000) }.toString()"

        /**
         * Check if we should update snapshots instead of comparing.
         */
        private fun shouldUpdateSnapshots(): Boolean =
            System.getenv("UPDATE_SNAPSHOTS")?.toBoolean() == true ||
                System.getProperty("updateSnapshots")?.toBoolean() == true
    }

    @Test
    fun `GIVEN openapi minimal spec WHEN generating THEN output matches snapshot`() {
        runSnapshotTest(
            snapshotName = "simple-api",
            openApiFile = "src/test/resources/openapi.json",
        )
    }

    @Test
    fun `GIVEN security schemes and requirements WHEN generating THEN output matches snapshot`() {
        runSnapshotTest(
            snapshotName = "security-api",
            openApiFile = "src/test/resources/security.json",
        )
    }

    @Test
    fun `GIVEN names that clash with the generated code WHEN generating THEN output matches snapshot`() {
        runSnapshotTest(
            snapshotName = "clashing-names-api",
            openApiFile = "src/test/resources/clashing-names.json",
        )
    }

    @Test
    fun `GIVEN constructs that few specifications use WHEN generating THEN output matches snapshot`() {
        runSnapshotTest(
            snapshotName = "rare-constructs-api",
            openApiFile = "src/test/resources/rare-constructs.json",
        )
    }

    @Test
    fun `GIVEN allOf that describe a reference or a value WHEN generating THEN output matches snapshot`() {
        runSnapshotTest(
            snapshotName = "compositions-api",
            openApiFile = "src/test/resources/compositions.json",
        )
    }

    @Test
    fun `GIVEN sample spec WHEN generating THEN output matches snapshot`() {
        runSnapshotTest(
            snapshotName = "sample-api",
            openApiFile = "src/test/resources/sample.json",
        )
    }

    @Test
    fun `GIVEN mastodon openapi spec WHEN generating THEN output matches snapshot`() {
        runSnapshotTest(
            snapshotName = "mastodon-api",
            openApiFile = "src/test/resources/mastodon.json",
        )
    }

    @Test
    fun `GIVEN inheritance openapi spec WHEN generating THEN output matches snapshot`() {
        runSnapshotTest(
            snapshotName = "inheritance-api",
            openApiFile = "src/test/resources/inheritance.json",
        )
    }

    @Test
    fun `GIVEN readOnly writeOnly and optional request bodies WHEN generating THEN output matches snapshot`() {
        runSnapshotTest(
            snapshotName = "model-fidelity-api",
            openApiFile = "src/test/resources/model-fidelity.json",
        )
    }

    @Test
    fun `GIVEN range and default responses spec WHEN generating THEN output matches snapshot`() {
        runSnapshotTest(
            snapshotName = "range-response-api",
            openApiFile = "src/test/resources/range-responses.json",
        )
    }

    @Test
    fun `GIVEN yaml openapi spec WHEN generating THEN output matches snapshot`() {
        runSnapshotTest(
            snapshotName = "yaml-api",
            openApiFile = "src/test/resources/yaml-api.json",
        )
    }

    @Test
    fun `GIVEN binary and text responses spec WHEN generating THEN output matches snapshot`() {
        runSnapshotTest(
            snapshotName = "binary-api",
            openApiFile = "src/test/resources/binary-responses.json",
        )
    }

    @Test
    fun `GIVEN json sequence media types spec WHEN generating THEN output matches snapshot`() {
        runSnapshotTest(
            snapshotName = "json-sequence-api",
            openApiFile = "src/test/resources/json-sequences.json",
        )
    }

    @Test
    fun `GIVEN server-sent events spec WHEN generating THEN output matches snapshot`() {
        runSnapshotTest(
            snapshotName = "sse-api",
            openApiFile = "src/test/resources/sse-events.json",
        )
    }

    @Test
    fun `GIVEN inline enums and boolean additionalProperties spec WHEN generating THEN output matches snapshot`() {
        runSnapshotTest(
            snapshotName = "inline-enums-api",
            openApiFile = "src/test/resources/inline-enums.json",
        )
    }

    @Test
    fun `GIVEN oneOf with values spec WHEN generating THEN output matches snapshot`() {
        runSnapshotTest(
            snapshotName = "one-of-values-api",
            openApiFile = "src/test/resources/one-of-values.json",
        )
    }

    @Test
    fun `GIVEN oneOf with inline variants spec WHEN generating THEN output matches snapshot`() {
        runSnapshotTest(
            snapshotName = "inline-variants-api",
            openApiFile = "src/test/resources/inline-variants.json",
        )
    }

    @Test
    fun `GIVEN every parameter style WHEN generating THEN output matches snapshot`() {
        runSnapshotTest(
            snapshotName = "parameter-styles-api",
            openApiFile = "src/test/resources/parameter-styles.json",
        )
    }

    @Test
    fun `GIVEN forms with objects WHEN generating THEN output matches snapshot`() {
        runSnapshotTest(
            snapshotName = "form-objects-api",
            openApiFile = "src/test/resources/form-objects.json",
        )
    }

    @Test
    fun `GIVEN parameters with several types WHEN generating THEN output matches snapshot`() {
        runSnapshotTest(
            snapshotName = "union-parameters-api",
            openApiFile = "src/test/resources/union-parameters.json",
        )
    }

    @Test
    fun `GIVEN raw request bodies WHEN generating THEN output matches snapshot`() {
        runSnapshotTest(
            snapshotName = "raw-bodies-api",
            openApiFile = "src/test/resources/raw-bodies.json",
        )
    }

    @Test
    fun `GIVEN oneOf with subtypes that share properties WHEN generating THEN output matches snapshot`() {
        runSnapshotTest(
            snapshotName = "subtype-selection-api",
            openApiFile = "src/test/resources/subtype-selection.json",
        )
    }

    @Test
    fun `GIVEN schemas with several types WHEN generating THEN output matches snapshot`() {
        runSnapshotTest(
            snapshotName = "several-types-api",
            openApiFile = "src/test/resources/several-types.json",
        )
    }

    @Test
    fun `GIVEN JSON strings as bodies WHEN generating THEN output matches snapshot`() {
        runSnapshotTest(
            snapshotName = "json-strings-api",
            openApiFile = "src/test/resources/json-strings.json",
        )
    }

    @Test
    fun `GIVEN null items of arrays and maps WHEN generating THEN output matches snapshot`() {
        runSnapshotTest(
            snapshotName = "null-items-api",
            openApiFile = "src/test/resources/null-items.json",
        )
    }

    @Test
    fun `GIVEN inline objects in arrays and maps WHEN generating THEN output matches snapshot`() {
        runSnapshotTest(
            snapshotName = "inline-items-api",
            openApiFile = "src/test/resources/inline-items.json",
        )
    }

    @Test
    fun `GIVEN variants that differ by the type of their properties WHEN generating THEN output matches snapshot`() {
        runSnapshotTest(
            snapshotName = "variant-kinds-api",
            openApiFile = "src/test/resources/variant-kinds.json",
        )
    }

    @Test
    fun `GIVEN TRACE operations and parameters with the same name WHEN generating THEN output matches snapshot`() {
        runSnapshotTest(
            snapshotName = "ignored-elements-api",
            openApiFile = "src/test/resources/ignored-elements.json",
        )
    }

    @Test
    fun `GIVEN anyOf generated as sealed interfaces WHEN generating THEN output matches snapshot`() {
        runSnapshotTest(
            snapshotName = "any-of-api",
            openApiFile = "src/test/resources/any-of.json",
            anyOfMode = AnyOfMode.SEALED,
        )
    }

    @Test
    fun `GIVEN the explicit null option WHEN generating THEN output matches snapshot`() {
        runSnapshotTest(
            snapshotName = "explicit-null-api",
            openApiFile = "src/test/resources/explicit-null.json",
            explicitNull = true,
        )
    }

    @Test
    fun `GIVEN oneOf in properties and items WHEN generating THEN output matches snapshot`() {
        runSnapshotTest(
            snapshotName = "nested-one-of-api",
            openApiFile = "src/test/resources/nested-one-of.json",
        )
    }

    @Test
    fun `GIVEN allOf on several levels WHEN generating THEN output matches snapshot`() {
        runSnapshotTest(
            snapshotName = "nested-all-of-api",
            openApiFile = "src/test/resources/nested-all-of.json",
        )
    }

    @Test
    fun `GIVEN objects with properties and additionalProperties WHEN generating THEN output matches snapshot`() {
        runSnapshotTest(
            snapshotName = "additional-properties-api",
            openApiFile = "src/test/resources/additional-properties.json",
        )
    }

    @Test
    fun `GIVEN parameters declared by a path WHEN generating THEN output matches snapshot`() {
        runSnapshotTest(
            snapshotName = "path-parameters-api",
            openApiFile = "src/test/resources/path-parameters.json",
        )
    }

    @Test
    fun `GIVEN references to the id and the anchor of schemas WHEN generating THEN output matches snapshot`() {
        runSnapshotTest(
            snapshotName = "schema-identifiers-api",
            openApiFile = "src/test/resources/schema-identifiers.json",
        )
    }

    @Test
    fun `GIVEN properties declared by the variants of a union WHEN generating THEN output matches snapshot`() {
        runSnapshotTest(
            snapshotName = "union-properties-api",
            openApiFile = "src/test/resources/union-properties.json",
        )
    }

    @Test
    fun `GIVEN properties next to a union of references WHEN generating THEN output matches snapshot`() {
        runSnapshotTest(
            snapshotName = "shared-properties-api",
            openApiFile = "src/test/resources/shared-properties.json",
        )
    }

    @Test
    fun `GIVEN null declared with an enum WHEN generating THEN output matches snapshot`() {
        runSnapshotTest(
            snapshotName = "null-enums-api",
            openApiFile = "src/test/resources/null-enums.json",
        )
    }

    @Test
    fun `GIVEN nullable variants spec WHEN generating THEN output matches snapshot`() {
        runSnapshotTest(
            snapshotName = "nullable-variants-api",
            openApiFile = "src/test/resources/nullable-variants.json",
        )
    }

    @Test
    fun `GIVEN request oneOf spec WHEN generating THEN output matches snapshot`() {
        runSnapshotTest(
            snapshotName = "request-one-of-api",
            openApiFile = "src/test/resources/request-one-of.json",
        )
    }

    @Test
    fun `GIVEN schemas used in several oneOf spec WHEN generating THEN output matches snapshot`() {
        runSnapshotTest(
            snapshotName = "shared-one-of-api",
            openApiFile = "src/test/resources/shared-one-of.json",
        )
    }

    @Test
    fun `GIVEN component parameters with the same name spec WHEN generating THEN output matches snapshot`() {
        runSnapshotTest(
            snapshotName = "component-parameter-names-api",
            openApiFile = "src/test/resources/component-parameter-names.json",
        )
    }

    @Test
    fun `GIVEN invalid names and empty forms spec WHEN generating THEN output matches snapshot`() {
        runSnapshotTest(
            snapshotName = "invalid-names-api",
            openApiFile = "src/test/resources/invalid-names.json",
        )
    }

    @Test
    fun `GIVEN inline response schemas spec WHEN generating THEN output matches snapshot`() {
        runSnapshotTest(
            snapshotName = "inline-response-api",
            openApiFile = "src/test/resources/inline-responses.json",
        )
    }

    @Test
    fun `GIVEN string formats spec with truncated instants WHEN generating THEN output matches snapshot`() {
        runSnapshotTest(
            snapshotName = "string-format-api",
            openApiFile = "src/test/resources/string-formats.json",
            modules =
                listOf(
                    object : ApiGeneratorModule {
                        override fun processTypeMapping(config: ApiTypeMappingConfig) {
                            config.stringFormatTypes["date-time"] =
                                StringFormatType("kotlin.time.Instant", formatSuffix = MILLISECONDS_INSTANT_SUFFIX)
                            config.stringFormatTypes["uuid"] = StringFormatType("kotlin.uuid.Uuid")
                        }
                    },
                ),
        )
    }

    @Test
    fun `GIVEN response headers spec WHEN generating THEN output matches snapshot`() {
        runSnapshotTest(
            snapshotName = "response-headers-api",
            openApiFile = "src/test/resources/response-headers.json",
        )
    }

    @Test
    fun `GIVEN openapi spec in yaml format WHEN generating THEN output matches json spec snapshot`() {
        runSnapshotTest(
            snapshotName = "simple-api",
            openApiFile = "src/test/resources/openapi.yaml",
        )
    }

    /**
     * Runs a snapshot test for a given OpenAPI specification.
     */
    private fun runSnapshotTest(
        snapshotName: String,
        openApiFile: String,
        modules: List<ApiGeneratorModule> = emptyList(),
        anyOfMode: AnyOfMode = AnyOfMode.JSON,
        explicitNull: Boolean = false,
    ) {
        // Given
        val config =
            ApiGeneratorConfiguration(
                openApiFile = openApiFile,
                outputDirectory = "$OUTPUT_DIR/$snapshotName",
                basePackage = snapshotName.replace('-', '.'),
                modules = modules,
                anyOfMode = anyOfMode,
                explicitNull = explicitNull,
            )

        // Clean output directory
        File(config.outputDirectory).deleteRecursively()

        // When
        val result = generate(config)

        // Then
        val errorMessage =
            when (result) {
                is GenerationResult.Failure -> "Generation failed: ${result.message}\nCause: ${result.error}"
                else -> "Generation should succeed"
            }
        assertTrue(result.isSuccess, errorMessage)

        val snapshotDir = File("$SNAPSHOTS_DIR/$snapshotName")
        val outputDir = File(config.outputDirectory)

        if (shouldUpdateSnapshots()) {
            updateSnapshots(outputDir, snapshotDir)
            println("Snapshots updated for '$snapshotName'")
        } else {
            compareWithSnapshots(outputDir, snapshotDir, snapshotName)
        }
    }

    /**
     * Updates the snapshot files from the generated output.
     */
    private fun updateSnapshots(
        outputDir: File,
        snapshotDir: File,
    ) {
        // Delete existing snapshots
        snapshotDir.deleteRecursively()
        snapshotDir.mkdirs()

        // Copy generated files to snapshot directory
        outputDir
            .walkTopDown()
            .filter { it.isFile && it.extension == "kt" }
            .forEach { generatedFile ->
                val relativePath = generatedFile.relativeTo(outputDir)
                val snapshotFile = snapshotDir.resolve(relativePath)
                snapshotFile.parentFile.mkdirs()
                generatedFile.copyTo(snapshotFile, overwrite = true)
            }
    }

    /**
     * Compares generated files against snapshots.
     */
    private fun compareWithSnapshots(
        outputDir: File,
        snapshotDir: File,
        snapshotName: String,
    ) {
        if (!snapshotDir.exists()) {
            fail(
                """
                |Snapshot directory not found: $snapshotDir
                |Run with UPDATE_SNAPSHOTS=true to create initial snapshots:
                |  UPDATE_SNAPSHOTS=true ./gradlew :generator:test --tests "*SnapshotTest*"
                """.trimMargin(),
            )
        }

        val generatedFiles =
            outputDir
                .walkTopDown()
                .filter { it.isFile && it.extension == "kt" }
                .map { it.relativeTo(outputDir).path to it.readText() }
                .toMap()

        val snapshotFiles =
            snapshotDir
                .walkTopDown()
                .filter { it.isFile && it.extension == "kt" }
                .map { it.relativeTo(snapshotDir).path to it.readText() }
                .toMap()

        // Check for missing files in generated output
        val missingInGenerated = snapshotFiles.keys - generatedFiles.keys
        if (missingInGenerated.isNotEmpty()) {
            fail(
                """
                |Files present in snapshot but not generated for '$snapshotName':
                |${missingInGenerated.joinToString("\n") { "  - $it" }}
                """.trimMargin(),
            )
        }

        // Check for extra files in generated output
        val extraInGenerated = generatedFiles.keys - snapshotFiles.keys
        if (extraInGenerated.isNotEmpty()) {
            fail(
                """
                |Files generated but not in snapshot for '$snapshotName':
                |${extraInGenerated.joinToString("\n") { "  - $it" }}
                |Run with UPDATE_SNAPSHOTS=true to update snapshots.
                """.trimMargin(),
            )
        }

        // Compare content of each file
        val differences = mutableListOf<String>()
        for ([path, snapshotContent] in snapshotFiles) {
            val generatedContent =
                generatedFiles[path]
                    ?: error("Generated file not found for path: $path")
            if (snapshotContent != generatedContent) {
                differences.add(buildDiffMessage(path, snapshotContent, generatedContent))
            }
        }

        if (differences.isNotEmpty()) {
            fail(
                """
                |Snapshot mismatch for '$snapshotName':
                |${differences.joinToString("\n\n")}
                |
                |Run with UPDATE_SNAPSHOTS=true to update snapshots if these changes are intentional:
                |  UPDATE_SNAPSHOTS=true ./gradlew :generator:test --tests "*SnapshotTest*"
                """.trimMargin(),
            )
        }
    }

    /**
     * Builds a human-readable diff message for a file.
     */
    private fun buildDiffMessage(
        path: String,
        expected: String,
        actual: String,
    ): String {
        val expectedLines = expected.lines()
        val actualLines = actual.lines()

        val diffLines = mutableListOf<String>()
        diffLines.add("=== $path ===")

        val maxLines = maxOf(expectedLines.size, actualLines.size)
        var diffCount = 0
        val maxDiffs = 10 // Limit number of diffs shown

        for (i in 0 until maxLines) {
            val expectedLine = expectedLines.getOrNull(i)
            val actualLine = actualLines.getOrNull(i)

            if (expectedLine != actualLine && diffCount < maxDiffs) {
                diffCount++
                diffLines.add("Line ${i + 1}:")
                if (expectedLine != null) {
                    diffLines.add("  - (expected) $expectedLine")
                } else {
                    diffLines.add("  - (expected) <missing>")
                }
                if (actualLine != null) {
                    diffLines.add("  + (actual)   $actualLine")
                } else {
                    diffLines.add("  + (actual)   <missing>")
                }
            }
        }

        if (diffCount >= maxDiffs) {
            diffLines.add("... and more differences")
        }

        return diffLines.joinToString("\n")
    }
}
