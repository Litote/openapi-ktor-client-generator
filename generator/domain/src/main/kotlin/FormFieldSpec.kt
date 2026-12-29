package org.litote.openapi.ktor.client.generator.domain

/**
 * A field in a generated multipart or URL-encoded form data class.
 *
 * @param isEnum True when the values (or the items, for an array) are enum constants, sent with their serial name.
 */
public data class FormFieldSpec(
    val originalName: String,
    val parameterName: String,
    val type: DomainTypeSpec,
    val isBinary: Boolean,
    val isOptional: Boolean,
    val isEnum: Boolean = false,
)
