package org.litote.openapi.ktor.client.generator.domain

/**
 * One entry in the response sealed hierarchy of an operation.
 *
 * A group of responses sharing the same body type and success/failure category, declared with explicit
 * [statusCodes] (`404`), with status code ranges ([statusRanges]: `4` for `4XX`) and/or as the `default` response
 * ([isDefault]). An explicit code takes precedence over a range, and a range over `default`.
 *
 * `default` is a success when the operation declares no other success response: it then covers the `2xx` codes.
 * Otherwise it is a failure covering every status code not declared.
 *
 * [contentTypes] lists the declared non-JSON media types (e.g. `application/octet-stream`, `text/plain`)
 * of a binary or text body, without parameters. It is empty for JSON/YAML bodies.
 *
 * [headers] lists the response headers declared for these responses (union over the grouped responses).
 */
public data class ResponseEntrySpec(
    val statusCodes: List<Int>,
    val bodyType: DomainTypeSpec?,
    val isSuccess: Boolean,
    val contentTypes: List<String> = emptyList(),
    val headers: List<ResponseHeaderSpec> = emptyList(),
    val statusRanges: List<Int> = emptyList(),
    val isDefault: Boolean = false,
)
