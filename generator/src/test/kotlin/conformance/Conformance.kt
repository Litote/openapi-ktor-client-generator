package org.litote.openapi.ktor.client.generator.conformance

/** Compares the behavior of the clients generated from a specification with it. */
internal interface Conformance : AutoCloseable {
    val operations: List<SpecOperation>

    /** The differences between the generated functions and an operation, empty when there is none. */
    suspend fun problems(operation: SpecOperation): List<String>
}
