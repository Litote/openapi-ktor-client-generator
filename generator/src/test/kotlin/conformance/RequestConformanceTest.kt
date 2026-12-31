package org.litote.openapi.ktor.client.generator.conformance

import org.junit.jupiter.api.AfterAll
import org.junit.jupiter.api.DynamicContainer
import org.junit.jupiter.api.TestFactory
import org.junit.jupiter.api.TestInstance
import org.junit.jupiter.api.parallel.Execution
import org.junit.jupiter.api.parallel.ExecutionMode

/**
 * Calls every operation of the compiled snapshots, and compares the requests received by a local server with the specification:
 * compiling the generated code does not show that a parameter is missing, for example.
 */
@Execution(ExecutionMode.SAME_THREAD)
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class RequestConformanceTest {
    /** The operations with a bug to fix, and its description. */
    private val knownProblems = emptyMap<String, String>()

    private val conformances = mutableListOf<AutoCloseable>()

    @TestFactory
    fun `GIVEN generated clients WHEN calling their operations THEN the requests follow the specification`(): List<DynamicContainer> =
        conformanceTests(knownProblems) { file, basePackage -> RequestConformance(file, basePackage).also { conformances += it } }

    @AfterAll
    fun close() = conformances.forEach { it.close() }
}
