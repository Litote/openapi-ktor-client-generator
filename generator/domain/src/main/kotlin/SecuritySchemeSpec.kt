package org.litote.openapi.ktor.client.generator.domain

/** Where the API key is transmitted. */
public enum class SecuritySchemeLocationSpec { HEADER, QUERY, COOKIE }

/**
 * A security scheme of the OpenAPI spec (`components.securitySchemes`) supported by the generated client.
 *
 * Each scheme becomes one or more nullable `String` parameters of the generated `ClientConfiguration`.
 */
public sealed interface SecuritySchemeSpec {
    /** The name of the scheme in `components.securitySchemes`, used by the `security` requirements. */
    public val name: String

    /** The camelCase Kotlin parameter name derived from [name]. */
    public val paramName: String

    /** The names of the `ClientConfiguration` parameters holding the credentials of this scheme. */
    public val credentialParamNames: List<String>
        get() = listOf(paramName)

    /** An API key sent in a header, a query parameter or a cookie named [keyName] (`type: apiKey`). */
    public data class ApiKey(
        override val name: String,
        val keyName: String,
        val location: SecuritySchemeLocationSpec,
        override val paramName: String,
    ) : SecuritySchemeSpec

    /** HTTP Basic authentication (`type: http`, `scheme: basic`): a user name and a password. */
    public data class HttpBasic(
        override val name: String,
        override val paramName: String,
    ) : SecuritySchemeSpec {
        val usernameParamName: String get() = "${paramName}Username"
        val passwordParamName: String get() = "${paramName}Password"

        override val credentialParamNames: List<String>
            get() = listOf(usernameParamName, passwordParamName)
    }

    /** A token sent in an `Authorization: Bearer` header. */
    public sealed interface Token : SecuritySchemeSpec

    /** HTTP Bearer authentication (`type: http`, `scheme: bearer`). */
    public data class HttpBearer(
        override val name: String,
        override val paramName: String,
        val bearerFormat: String? = null,
    ) : Token

    /** OAuth 2 (`type: oauth2`): the access token is obtained by the user of the client. */
    public data class OAuth2(
        override val name: String,
        override val paramName: String,
    ) : Token

    /** OpenID Connect (`type: openIdConnect`): the access token is obtained by the user of the client. */
    public data class OpenIdConnect(
        override val name: String,
        override val paramName: String,
    ) : Token
}

/**
 * Creates an API-key security scheme, as the constructor of the previous `SecuritySchemeSpec` data class did.
 * Kept for compatibility: prefer [SecuritySchemeSpec.ApiKey]. Named like the previous class, it returns the API key
 * type, so that the previous calls and the reads of [SecuritySchemeSpec.ApiKey.keyName] still compile.
 */
@Suppress("ktlint:standard:function-naming")
public fun SecuritySchemeSpec(
    name: String,
    keyName: String,
    location: SecuritySchemeLocationSpec,
    paramName: String,
): SecuritySchemeSpec.ApiKey = SecuritySchemeSpec.ApiKey(name, keyName, location, paramName)
