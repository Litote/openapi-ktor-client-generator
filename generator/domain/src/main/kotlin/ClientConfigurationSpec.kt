package org.litote.openapi.ktor.client.generator.domain

/**
 * Specification for the generated `ClientConfiguration` class.
 *
 * @param serverUrl the URL of the first server, a template when it has [serverVariables] (`https://{hostname}/`)
 * @param serverVariables the default value of each variable of [serverUrl], by name
 * @param hasSseOperations true when an operation returns server-sent events: the Ktor `SSE` plugin is then installed
 * @param securitySchemes the supported security schemes of the spec
 */
public data class ClientConfigurationSpec(
    val serverUrl: String,
    val securitySchemes: List<SecuritySchemeSpec>,
    val componentParameters: List<ComponentParameterSpec>,
    val hasYamlContentType: Boolean = false,
    val serverVariables: Map<String, String> = emptyMap(),
    val hasSseOperations: Boolean = false,
) {
    /** The API-key schemes of [securitySchemes], the only ones supported by the previous versions. */
    val apiKeySchemes: List<SecuritySchemeSpec.ApiKey>
        get() = securitySchemes.filterIsInstance<SecuritySchemeSpec.ApiKey>()
}
