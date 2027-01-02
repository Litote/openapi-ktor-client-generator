package org.litote.openapi.ktor.client.generator.domain

/**
 * A property of a generated data class or form type.
 */
public data class ModelPropertySpec(
    /** Original property name from OpenAPI (may be snake_case or contain illegal chars). */
    val originalName: String,
    /** camelCase sanitised name used as Kotlin identifier. */
    val camelCaseName: String,
    val type: DomainTypeSpec,
    /** True when a `@SerialName` annotation is required (snake_case or illegal chars). */
    val needsSerialName: Boolean,
    /** Whether the property type is an enum. */
    val isEnum: Boolean = false,
    /**
     * Explicit default value from the OpenAPI schema, if any: the text of a string, the Kotlin literal of a number or a
     * boolean, the constant name of an enum, or the JSON text of a [DomainTypeSpec.JsonTypeSpec] property (`"auto"`, `3`).
     */
    val schemaDefaultValue: String? = null,
    /**
     * Nested models generated inline within this property's parent class:
     * e.g. an inline enum class or an inline nested data class.
     */
    val nestedModels: List<ModelSpec> = emptyList(),
    /** True when this property overrides an interface property. */
    val isOverride: Boolean = false,
    /**
     * True when the property is always in the JSON sent, even with its default value (e.g. null): it is `required`, and neither
     * `readOnly` nor `writeOnly`.
     */
    val isRequired: Boolean = false,
    /**
     * True when the default value of the schema is sent even though the property is not `required`: the property identifies the class.
     * It is a constant, or the discriminator of a sealed parent.
     */
    val isDefaultSent: Boolean = false,
    /**
     * True when the generated type tells apart the absence of the property from an explicit null. The property is then optional, accepts
     * null and is used in a request.
     */
    val isExplicitNull: Boolean = false,
)
