package org.litote.openapi.ktor.client.generator.adapter.parser

import community.flock.kotlinx.openapi.bindings.Operation
import org.litote.openapi.ktor.client.generator.shared.sanitizeToIdentifier

internal data class ApiOperation(
    val path: String,
    val method: String,
    val operation: Operation,
) {
    /** The method as the start of a name: an additional one, such as `M-SEARCH`, can contain symbols and capitals. */
    val methodName: String get() = method.lowercase().sanitizeToIdentifier()
}
