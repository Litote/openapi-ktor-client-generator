package org.litote.openapi.ktor.client.generator.conformance

import org.junit.jupiter.api.AfterAll
import org.junit.jupiter.api.DynamicContainer
import org.junit.jupiter.api.TestFactory
import org.junit.jupiter.api.TestInstance
import org.junit.jupiter.api.parallel.Execution
import org.junit.jupiter.api.parallel.ExecutionMode

/**
 * Calls every operation of the compiled snapshots with a local server that answers with each of its declared responses, and
 * compares the result with the data sent by the server.
 */
@Execution(ExecutionMode.SAME_THREAD)
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class ResponseConformanceTest {
    /** The operations with a bug to fix, and its description. */
    private val knownProblems =
        mapOf(
            "shared-one-of-api get /inline-shape" to
                "An inline oneOf without discriminator is read as the schema with the same variants, which has one",
        )

    private val conformances = mutableListOf<AutoCloseable>()

    @TestFactory
    fun `GIVEN generated clients WHEN a server sends the declared responses THEN they are read without loss`(): List<DynamicContainer> =
        conformanceTests(knownProblems) { file, basePackage -> ResponseConformance(file, basePackage).also { conformances += it } }

    @AfterAll
    fun close() = conformances.forEach { it.close() }
}
