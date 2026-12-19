package org.litote.openapi.ktor.client.generator.adapter.renderer

import com.squareup.kotlinpoet.BOOLEAN
import com.squareup.kotlinpoet.ClassName
import com.squareup.kotlinpoet.CodeBlock
import com.squareup.kotlinpoet.FunSpec
import com.squareup.kotlinpoet.KModifier
import com.squareup.kotlinpoet.LIST
import com.squareup.kotlinpoet.MemberName
import com.squareup.kotlinpoet.ParameterSpec
import com.squareup.kotlinpoet.ParameterizedTypeName.Companion.parameterizedBy
import com.squareup.kotlinpoet.PropertySpec
import com.squareup.kotlinpoet.SET
import com.squareup.kotlinpoet.STRING
import com.squareup.kotlinpoet.TypeName
import com.squareup.kotlinpoet.TypeSpec
import com.squareup.kotlinpoet.joinToCode
import org.litote.openapi.ktor.client.generator.domain.SecuritySchemeLocationSpec
import org.litote.openapi.ktor.client.generator.domain.SecuritySchemeSpec
import org.litote.openapi.ktor.client.generator.shared.toUpperSnakeCase

/** Name of the enum of the security schemes, nested in `ClientConfiguration`. */
internal const val SECURITY_SCHEME_ENUM: String = "SecurityScheme"

/** Name of the `ClientConfiguration` function that adds the credentials to a request. */
internal const val AUTHENTICATE_FUNCTION: String = "authenticate"

private const val KTOR_HTTP: String = "io.ktor.http"
private const val REQUEST: String = "request"
private const val REQUIREMENTS: String = "requirements"
private const val SCHEME: String = "scheme"
private const val HAS_CREDENTIALS_FUNCTION: String = "hasCredentials"
private const val ADD_CREDENTIALS_FUNCTION: String = "addCredentials"
private const val ADD_COOKIE_FUNCTION: String = "addCookie"

private val httpRequestBuilderClass: ClassName = ClassName(KTOR_CLIENT_REQUEST, "HttpRequestBuilder")
private val basicAuthMember: MemberName = MemberName(KTOR_CLIENT_REQUEST, "basicAuth")
private val bearerAuthMember: MemberName = MemberName(KTOR_CLIENT_REQUEST, "bearerAuth")
private val httpHeadersClass: ClassName = ClassName(KTOR_HTTP, "HttpHeaders")
private val cookieClass: ClassName = ClassName(KTOR_HTTP, "Cookie")
private val cookieEncodingClass: ClassName = ClassName(KTOR_HTTP, "CookieEncoding")
private val renderCookieHeaderMember: MemberName = MemberName(KTOR_HTTP, "renderCookieHeader")

/** Name of the constant of this scheme in the `SecurityScheme` enum: `apiKeyHeader` gives `API_KEY_HEADER`. */
internal val SecuritySchemeSpec.constantName: String
    get() = paramName.toUpperSnakeCase()

/** The `SecurityScheme` enum class nested in [clientConfigurationClass]. */
internal fun securitySchemeEnumClass(clientConfigurationClass: ClassName): ClassName =
    clientConfigurationClass.nestedClass(SECURITY_SCHEME_ENUM)

/**
 * The statement of an operation that adds the credentials of its [security] requirements to the request
 * (the receiver of the request builder lambda), or null when the operation needs no credentials.
 * The requirements are referenced through a constant of [requirementConstants].
 */
internal fun authenticateStatement(
    security: List<Set<SecuritySchemeSpec>>?,
    requirementConstants: SecurityRequirementConstants,
): CodeBlock? {
    if (security == null) return CodeBlock.of("configuration.%N(this)\n", AUTHENTICATE_FUNCTION)
    // an empty requirement (optional authentication) adds no credential
    val credentialRequirements = security.filter { it.isNotEmpty() }
    if (credentialRequirements.isEmpty()) return null
    return CodeBlock.of(
        "configuration.%N(this, %N)\n",
        AUTHENTICATE_FUNCTION,
        requirementConstants.constantName(credentialRequirements),
    )
}

/**
 * The constants of a client class holding the security requirements of its operations: one per distinct list of
 * requirements, named after its schemes (`[{api_key_header, session}, {basic}]` gives
 * `API_KEY_HEADER_AND_SESSION_OR_BASIC_SECURITY`), so that a request does not build the list again.
 */
internal class SecurityRequirementConstants(
    clientConfigurationClass: ClassName,
) {
    private val enumClass: ClassName = securitySchemeEnumClass(clientConfigurationClass)
    private val constantNames: MutableMap<List<Set<SecuritySchemeSpec>>, String> = linkedMapOf()

    /** The name of the constant holding [requirements], added on first use. */
    fun constantName(requirements: List<Set<SecuritySchemeSpec>>): String =
        constantNames.getOrPut(requirements) {
            val base =
                requirements.joinToString("_OR_") { requirement ->
                    requirement.joinToString("_AND_") { it.constantName }
                } + "_SECURITY"
            val usedNames = constantNames.values.toSet()
            generateSequence(1) { it + 1 }
                .map { index -> if (index == 1) base else "${base}_$index" }
                .first { it !in usedNames }
        }

    /** The private companion object declaring the constants, or null when no operation uses one. */
    fun companionObject(): TypeSpec? {
        if (constantNames.isEmpty()) return null
        val type = LIST.parameterizedBy(SET.parameterizedBy(enumClass))
        return TypeSpec
            .companionObjectBuilder()
            .addModifiers(KModifier.PRIVATE)
            .addProperties(
                constantNames.map { (requirements, name) ->
                    val value =
                        requirements
                            .map { requirement ->
                                CodeBlock.of(
                                    "setOf(%L)",
                                    requirement.map { CodeBlock.of("%T.%N", enumClass, it.constantName) }.joinToCode(),
                                )
                            }.joinToCode()
                    PropertySpec
                        .builder(name, type, KModifier.PRIVATE)
                        .initializer("listOf(%L)", value)
                        .build()
                },
            ).build()
    }
}

/**
 * The name of the `ClientConfiguration` property of each credential parameter of the [schemes]: the parameter name, with a
 * `Credential` suffix (then a number) when it clashes, case-insensitively, with one of the [moduleParameters] added by the
 * modules. The enum constants keep the parameter names, so they do not depend on the modules (in split-by-client mode,
 * the clients reference the constants of a `ClientConfiguration` generated in another subproject).
 */
internal fun credentialPropertyNames(
    schemes: List<SecuritySchemeSpec>,
    moduleParameters: List<String>,
): Map<String, String> {
    val credentialNames = schemes.flatMap { it.credentialParamNames }
    val moduleNames: Set<String> = moduleParameters.map { it.lowercase() }.toSet()
    val usedNames = (credentialNames + moduleParameters).mapTo(mutableSetOf()) { it.lowercase() }
    return credentialNames.associateWith { name ->
        if (name.lowercase() !in moduleNames) {
            name
        } else {
            generateSequence(1) { it + 1 }
                .map { index -> if (index == 1) "${name}Credential" else "${name}Credential$index" }
                .first { it.lowercase() !in usedNames }
                .also { usedNames.add(it.lowercase()) }
        }
    }
}

/**
 * Builds the members of `ClientConfiguration` that add the credentials of the [schemes] to a request:
 * the `SecurityScheme` enum, `authenticate` and its private helpers. [propertyNames] gives the property of each
 * credential parameter ([credentialPropertyNames]).
 */
internal class SecuritySchemeMembers(
    private val schemes: List<SecuritySchemeSpec>,
    clientConfigurationClass: ClassName,
    private val propertyNames: Map<String, String>,
) {
    private fun property(paramName: String): String = propertyNames.getValue(paramName)

    private val enumClass: ClassName = securitySchemeEnumClass(clientConfigurationClass)

    fun enumType(): TypeSpec =
        TypeSpec
            .enumBuilder(enumClass)
            .addKdoc("The security schemes of the API, used by [%N].\n", AUTHENTICATE_FUNCTION)
            .apply {
                schemes.forEach { scheme ->
                    addEnumConstant(
                        scheme.constantName,
                        TypeSpec.anonymousClassBuilder().addKdoc("%L\n", scheme.description()).build(),
                    )
                }
            }.build()

    fun functions(): List<FunSpec> {
        val hasCookies =
            schemes.any { it is SecuritySchemeSpec.ApiKey && it.location == SecuritySchemeLocationSpec.COOKIE }
        return listOfNotNull(authenticate(), hasCredentials(), addCredentials(), if (hasCookies) addCookie() else null)
    }

    /** Ktor `cookie` encodes the value for URLs: an API key must be sent unchanged. */
    private fun addCookie(): FunSpec =
        FunSpec
            .builder(ADD_COOKIE_FUNCTION)
            .addModifiers(KModifier.PRIVATE)
            .addKdoc("Adds the cookie [name] to [%N], with its [value] unencoded.\n", REQUEST)
            .addParameter(REQUEST, httpRequestBuilderClass)
            .addParameter("name", STRING)
            .addParameter("value", STRING)
            .addStatement(
                "val cookie = %M(%T(name, value, encoding = %T.RAW))",
                renderCookieHeaderMember,
                cookieClass,
                cookieEncodingClass,
            ).addStatement("val cookies = %N.headers[%T.Cookie]", REQUEST, httpHeadersClass)
            .addStatement(
                "%N.headers[%T.Cookie] = if (cookies == null) cookie else cookies + %S + cookie",
                REQUEST,
                httpHeadersClass,
                "; ",
            ).build()

    private fun authenticate(): FunSpec {
        val requirementsType: TypeName = LIST.parameterizedBy(SET.parameterizedBy(enumClass)).copy(nullable = true)
        return FunSpec
            .builder(AUTHENTICATE_FUNCTION)
            .addKdoc(
                """
                |Adds to [%N] the credentials of the first of the [%N] (alternatives, each one a set of schemes
                |to use together) whose credentials are all configured. When no requirement can be fulfilled,
                |no credential is added. When [%N] is null, every configured credential is added.
                |A single credential is sent in the `Authorization` header: the first one.
                |
                """.trimMargin(),
                REQUEST,
                REQUIREMENTS,
                REQUIREMENTS,
            ).addParameter(REQUEST, httpRequestBuilderClass)
            .addParameter(ParameterSpec.builder(REQUIREMENTS, requirementsType).defaultValue("null").build())
            .beginControlFlow("val schemes = if (%N == null)", REQUIREMENTS)
            .addStatement("%T.entries.filter(::%N)", enumClass, HAS_CREDENTIALS_FUNCTION)
            .nextControlFlow("else")
            .addStatement("%N.firstOrNull { it.isNotEmpty() && it.all(::%N) }.orEmpty()", REQUIREMENTS, HAS_CREDENTIALS_FUNCTION)
            .endControlFlow()
            .addStatement("schemes.forEach { %N(%N, it) }", ADD_CREDENTIALS_FUNCTION, REQUEST)
            .build()
    }

    private fun hasCredentials(): FunSpec {
        val body = CodeBlock.builder().beginControlFlow("return when (%N)", SCHEME)
        schemes.forEach { scheme ->
            body.addStatement(
                "%T.%N -> %L",
                enumClass,
                scheme.constantName,
                scheme.credentialParamNames.map { CodeBlock.of("%N != null", property(it)) }.joinToCode(" && "),
            )
        }
        return FunSpec
            .builder(HAS_CREDENTIALS_FUNCTION)
            .addModifiers(KModifier.PRIVATE)
            .addParameter(SCHEME, enumClass)
            .returns(BOOLEAN)
            .addCode(body.endControlFlow().build())
            .build()
    }

    private fun addCredentials(): FunSpec {
        val body = CodeBlock.builder().beginControlFlow("when (%N)", SCHEME)
        schemes.forEach { scheme ->
            body.add("%T.%N -> ", enumClass, scheme.constantName).add(scheme.addCredentialsCode()).add("\n")
        }
        return FunSpec
            .builder(ADD_CREDENTIALS_FUNCTION)
            .addModifiers(KModifier.PRIVATE)
            .addParameter(REQUEST, httpRequestBuilderClass)
            .addParameter(SCHEME, enumClass)
            .addCode(body.endControlFlow().build())
            .build()
    }

    private fun noAuthorizationHeader(): CodeBlock = CodeBlock.of("!%N.headers.contains(%T.Authorization)", REQUEST, httpHeadersClass)

    private fun SecuritySchemeSpec.addCredentialsCode(): CodeBlock =
        when (this) {
            is SecuritySchemeSpec.ApiKey -> {
                when (location) {
                    // a value already set (by a parameter of the operation, or by another scheme for Authorization) wins
                    SecuritySchemeLocationSpec.HEADER -> {
                        CodeBlock.of(
                            "if (%N != null && !%N.headers.contains(%S)) %N.$ALIAS_HEADER(%S, %N)",
                            property(paramName),
                            REQUEST,
                            keyName,
                            REQUEST,
                            keyName,
                            property(paramName),
                        )
                    }

                    SecuritySchemeLocationSpec.QUERY -> {
                        CodeBlock.of(
                            "if (%N != null && !%N.url.parameters.contains(%S)) %N.url.parameters.append(%S, %N)",
                            property(paramName),
                            REQUEST,
                            keyName,
                            REQUEST,
                            keyName,
                            property(paramName),
                        )
                    }

                    SecuritySchemeLocationSpec.COOKIE -> {
                        CodeBlock.of("%N?.let { %N(%N, %S, it) }", property(paramName), ADD_COOKIE_FUNCTION, REQUEST, keyName)
                    }
                }
            }

            // a request carries a single Authorization header: the first scheme that sets it wins
            is SecuritySchemeSpec.HttpBasic -> {
                CodeBlock.of(
                    "if (%N != null && %N != null && %L) %N.%M(%N, %N)",
                    property(usernameParamName),
                    property(passwordParamName),
                    noAuthorizationHeader(),
                    REQUEST,
                    basicAuthMember,
                    property(usernameParamName),
                    property(passwordParamName),
                )
            }

            is SecuritySchemeSpec.Token -> {
                CodeBlock.of(
                    "if (%N != null && %L) %N.%M(%N)",
                    property(paramName),
                    noAuthorizationHeader(),
                    REQUEST,
                    bearerAuthMember,
                    property(paramName),
                )
            }
        }
}

/**
 * The `ClientConfiguration` parameters holding the credentials of this scheme, with their KDoc; [propertyNames] gives
 * their names ([credentialPropertyNames]).
 */
internal fun SecuritySchemeSpec.credentialParameters(propertyNames: Map<String, String>): List<Pair<String, String>> =
    when (this) {
        is SecuritySchemeSpec.HttpBasic -> {
            val username = propertyNames.getValue(usernameParamName)
            val password = propertyNames.getValue(passwordParamName)
            listOf(
                username to "The user name of the HTTP Basic authentication, sent with [$password].",
                password to "The password of the HTTP Basic authentication, sent with [$username].",
            )
        }

        else -> {
            listOf(propertyNames.getValue(paramName) to description())
        }
    }

/** A description of the scheme, for the KDoc. Values of the spec are left out: they are not escaped in a KDoc. */
internal fun SecuritySchemeSpec.description(): String =
    when (this) {
        is SecuritySchemeSpec.ApiKey -> "API key, sent in a ${location.name.lowercase()}."
        is SecuritySchemeSpec.HttpBasic -> "HTTP Basic authentication."
        is SecuritySchemeSpec.HttpBearer -> "HTTP Bearer authentication."
        is SecuritySchemeSpec.OAuth2 -> "OAuth 2 access token, sent as a Bearer token."
        is SecuritySchemeSpec.OpenIdConnect -> "OpenID Connect access token, sent as a Bearer token."
    }
