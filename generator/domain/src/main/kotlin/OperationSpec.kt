package org.litote.openapi.ktor.client.generator.domain

/**
 * A single HTTP operation to be generated as a suspend method in a client class.
 *
 * @param inlineModels Additional inline models (e.g. for inline parameter types) to be
 *   generated as nested classes within the client class.
 * @param sseEvents The kinds of server-sent events of an SSE operation ([isSse]), when its `text/event-stream` response
 *   declares an `itemSchema`; empty otherwise.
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
    val sseEvents: List<SseEventSpec> = emptyList(),
)
