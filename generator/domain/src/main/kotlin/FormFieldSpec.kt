package org.litote.openapi.ktor.client.generator.domain

/**
 * A field in a generated multipart or URL-encoded form data class.
 *
 * @param isBinary True when the value (or the items, for an array) are files.
 * @param isEnum True when the values (or the items, for an array) are enum constants, sent with their serial name.
 * @param style The style declared by the `encoding` of a URL-encoded form, null when there is none: the objects are then
 *   sent as JSON, and the arrays with one value per item.
 * @param explode Whether each item of an array, or each property of an object, is a separate field. Only used with a [style].
 * @param isObject True when the value is always an object (declared properties or map).
 */
public data class FormFieldSpec(
    val originalName: String,
    val parameterName: String,
    val type: DomainTypeSpec,
    val isBinary: Boolean,
    val isOptional: Boolean,
    val isEnum: Boolean = false,
    val style: ParameterStyleSpec? = null,
    val explode: Boolean = true,
    val isObject: Boolean = false,
)
