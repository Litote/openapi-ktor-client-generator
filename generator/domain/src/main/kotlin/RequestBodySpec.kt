package org.litote.openapi.ktor.client.generator.domain

/**
 * The request body of an operation.
 *
 * @param inlineModels Models that must be generated inline within the client class
 *   (form data class, optional file helper class, inline request object).
 * @param isRequired False when the OpenAPI request body declares `required: false`: the parameter is then
 *   nullable with a `null` default, and the body is sent only when it is not null. An undeclared `required`
 *   keeps the body mandatory.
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
)
