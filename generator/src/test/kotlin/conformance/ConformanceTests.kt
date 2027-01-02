package org.litote.openapi.ktor.client.generator.conformance

import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.DynamicContainer
import org.junit.jupiter.api.DynamicTest
import java.io.File
import kotlin.test.assertTrue

/** The specification of each snapshot whose clients are checked. */
private val specifications =
    mapOf(
        "binary-api" to "binary-responses",
        "component-parameter-names-api" to "component-parameter-names",
        "form-objects-api" to "form-objects",
        "ignored-elements-api" to "ignored-elements",
        "inheritance-api" to "inheritance",
        "inline-enums-api" to "inline-enums",
        "inline-response-api" to "inline-responses",
        "inline-variants-api" to "inline-variants",
        "invalid-names-api" to "invalid-names",
        "json-sequence-api" to "json-sequences",
        "mastodon-api" to "mastodon",
        "model-fidelity-api" to "model-fidelity",
        "null-enums-api" to "null-enums",
        "nullable-variants-api" to "nullable-variants",
        "one-of-values-api" to "one-of-values",
        "parameter-styles-api" to "parameter-styles",
        "path-parameters-api" to "path-parameters",
        "range-response-api" to "range-responses",
        "request-one-of-api" to "request-one-of",
        "response-headers-api" to "response-headers",
        "sample-api" to "sample",
        "security-api" to "security",
        "shared-one-of-api" to "shared-one-of",
        "simple-api" to "openapi",
        "sse-api" to "sse-events",
        "string-format-api" to "string-formats",
        "union-parameters-api" to "union-parameters",
        "union-properties-api" to "union-properties",
        "shared-properties-api" to "shared-properties",
        "raw-bodies-api" to "raw-bodies",
        "subtype-selection-api" to "subtype-selection",
        "several-types-api" to "several-types",
        "json-strings-api" to "json-strings",
        "null-items-api" to "null-items",
        "inline-items-api" to "inline-items",
        "variant-kinds-api" to "variant-kinds",
        "any-of-api" to "any-of",
        "explicit-null-api" to "explicit-null",
        "nested-one-of-api" to "nested-one-of",
        "nested-all-of-api" to "nested-all-of",
        "additional-properties-api" to "additional-properties",
        "yaml-api" to "yaml-api",
        "clashing-names-api" to "clashing-names",
        "rare-constructs-api" to "rare-constructs",
        "compositions-api" to "compositions",
    )

/**
 * A test for each operation of the specifications, with the conformance made by [create] from a specification and the package of
 * its clients. The operations of [knownProblems] have a bug to fix.
 */
internal fun conformanceTests(
    knownProblems: Map<String, String>,
    create: (File, String) -> Conformance,
): List<DynamicContainer> =
    specifications.map { [snapshot, specification] ->
        val conformance = create(File("src/test/resources/$specification.json"), snapshot.replace('-', '.'))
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
