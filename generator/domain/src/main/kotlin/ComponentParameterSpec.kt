package org.litote.openapi.ktor.client.generator.domain

/**
 * A reusable parameter defined in `components/parameters` and referenced from operations.
 * Its default value generates a `<constName>_DEFAULT_VALUE` constant in the `ClientConfiguration` companion object.
 */
public data class ComponentParameterSpec(
    val originalName: String,
    val constName: String,
    val type: DomainTypeSpec,
    val defaultValue: DefaultValueSpec? = null,
)
