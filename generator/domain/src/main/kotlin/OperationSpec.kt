package org.litote.openapi.ktor.client.generator.domain

/**
 * A single HTTP operation to be generated as a suspend method in a client class.
 *
 * @param inlineModels Additional inline models (e.g. for inline parameter types) to be
 *   generated as nested classes within the client class.
 * @param security The security requirements of the operation (its own `security`, or the root one): alternatives,
 *   each one a set of [SecuritySchemeSpec] to use together. `null` when the spec declares no `security`,
 *   empty when the operation needs no authentication (`security: []`) or the spec has no supported security scheme.
 */
public data class OperationSpec(
    /** The method name (camelCase). */
    val name: String,
    val path: String,
    val method: String,
    val parameters: List<OperationParameterSpec>,
    val requestBody: RequestBodySpec? = null,
    val responses: List<ResponseEntrySpec>,
    val isSse: Boolean = false,
    val summary: String? = null,
    val inlineModels: List<ModelSpec> = emptyList(),
    val security: List<Set<SecuritySchemeSpec>>? = null,
)
