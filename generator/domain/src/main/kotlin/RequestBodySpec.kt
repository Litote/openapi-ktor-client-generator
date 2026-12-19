package org.litote.openapi.ktor.client.generator.domain

/**
 * The request body of an operation.
 *
 * @param inlineModels Models that must be generated inline within the client class
 *   (form data class, optional file helper class, inline request object).
 * @param isRequired False when the OpenAPI request body declares `required: false`: the parameter is then
 *   nullable with a `null` default, and the body is sent only when it is not null. An undeclared `required`
 *   keeps the body mandatory.
 * @param isJsonSequence True when the body is a sequence of JSON items (`application/x-ndjson`, `application/jsonl`,
 *   `application/json-seq`, ...): [type] is then a [DomainTypeSpec.ListTypeSpec] of the item type, each item being
 *   sent as one record of the first media type of [contentTypes].
 * @param representations The media types in which the body can be sent with the same [type] (JSON, YAML, JSON
 *   sequences), the default one first. Empty when there is only one: the client then always sends the body the same way.
 */
public data class RequestBodySpec(
    val parameterName: String,
    val type: DomainTypeSpec,
    val contentTypes: Set<String>,
    val isMultipartFormData: Boolean,
    val isUrlEncodedForm: Boolean,
    val formFields: List<FormFieldSpec> = emptyList(),
    val inlineModels: List<ModelSpec> = emptyList(),
    val isRequired: Boolean = true,
    val isJsonSequence: Boolean = false,
    val representations: List<RequestBodyRepresentationSpec> = emptyList(),
)
