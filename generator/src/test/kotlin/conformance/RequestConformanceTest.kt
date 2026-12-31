package org.litote.openapi.ktor.client.generator.conformance

import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.AfterAll
import org.junit.jupiter.api.DynamicContainer
import org.junit.jupiter.api.DynamicTest
import org.junit.jupiter.api.TestFactory
import org.junit.jupiter.api.TestInstance
import org.junit.jupiter.api.parallel.Execution
import org.junit.jupiter.api.parallel.ExecutionMode
import java.io.File
import kotlin.test.assertTrue

/**
 * Calls every operation of the compiled snapshots, and compares the requests received by a local server with the specification:
 * compiling the generated code does not show that a parameter is missing, for example.
 */
@Execution(ExecutionMode.SAME_THREAD)
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class RequestConformanceTest {
    private val specifications =
        mapOf(
            "binary-api" to "binary-responses",
            "component-parameter-names-api" to "component-parameter-names",
            "form-objects-api" to "form-objects",
            "inheritance-api" to "inheritance",
            "inline-enums-api" to "inline-enums",
            "inline-response-api" to "inline-responses",
            "inline-variants-api" to "inline-variants",
            "invalid-names-api" to "invalid-names",
            "json-sequence-api" to "json-sequences",
            "mastodon-api" to "mastodon",
            "model-fidelity-api" to "model-fidelity",
            "nullable-variants-api" to "nullable-variants",
            "one-of-values-api" to "one-of-values",
            "parameter-styles-api" to "parameter-styles",
            "path-parameters-api" to "path-parameters",
            "range-response-api" to "range-responses",
            "request-one-of-api" to "request-one-of",
            "sample-api" to "sample",
            "security-api" to "security",
            "shared-one-of-api" to "shared-one-of",
            "simple-api" to "openapi",
            "sse-api" to "sse-events",
            "string-format-api" to "string-formats",
            "union-parameters-api" to "union-parameters",
            "raw-bodies-api" to "raw-bodies",
            "yaml-api" to "yaml-api",
        )

    /** The operations with a bug to fix, and its description. */
    private val knownProblems =
        mapOf(
            "mastodon-api post /api/v1/statuses" to "The subtype of a oneOf is the first one whose required properties are present",
        )

    private val conformances = mutableListOf<RequestConformance>()

    @TestFactory
    fun `GIVEN generated clients WHEN calling their operations THEN the requests follow the specification`(): List<DynamicContainer> =
        specifications.map { [snapshot, specification] ->
            val conformance = RequestConformance(File("src/test/resources/$specification.json"), snapshot.replace('-', '.'))
            conformances += conformance
            DynamicContainer.dynamicContainer(
                snapshot,
                conformance.operations.map { operation ->
                    DynamicTest.dynamicTest(operation.label) {
                        runTest {
                            val label = "$snapshot ${operation.label}"
                            val problems = conformance.problems(operation)
                            if (label in knownProblems) {
                                assertTrue(problems.isNotEmpty(), "No problem any more, remove it from knownProblems: $label")
                            } else {
                                assertTrue(problems.isEmpty(), problems.joinToString("\n", prefix = "$label\n"))
                            }
                        }
                    }
                },
            )
        }

    @AfterAll
    fun close() = conformances.forEach { it.close() }
}
