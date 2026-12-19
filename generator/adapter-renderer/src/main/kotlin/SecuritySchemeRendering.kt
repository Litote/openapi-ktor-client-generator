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
import com.squareup.kotlinpoet.SET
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

private const val REQUEST: String = "request"
private const val REQUIREMENTS: String = "requirements"
private const val SCHEME: String = "scheme"
private const val HAS_CREDENTIALS_FUNCTION: String = "hasCredentials"
private const val ADD_CREDENTIALS_FUNCTION: String = "addCredentials"

private val httpRequestBuilderClass: ClassName = ClassName("io.ktor.client.request", "HttpRequestBuilder")
private val basicAuthMember: MemberName = MemberName("io.ktor.client.request", "basicAuth")
private val bearerAuthMember: MemberName = MemberName("io.ktor.client.request", "bearerAuth")

/** Name of the constant of this scheme in the `SecurityScheme` enum: `apiKeyHeader` gives `API_KEY_HEADER`. */
internal val SecuritySchemeSpec.constantName: String
    get() = paramName.toUpperSnakeCase()

/** The `SecurityScheme` enum class nested in [clientConfigurationClass]. */
internal fun securitySchemeEnumClass(clientConfigurationClass: ClassName): ClassName =
    clientConfigurationClass.nestedClass(SECURITY_SCHEME_ENUM)

/**
 * The statement of an operation that adds the credentials of its [security] requirements to the request
 * (the receiver of the request builder lambda), or null when the operation needs no credentials.
 */
internal fun authenticateStatement(
    security: List<Set<SecuritySchemeSpec>>?,
    clientConfigurationClass: ClassName,
): CodeBlock? {
    if (security == null) return CodeBlock.of("configuration.%N(this)\n", AUTHENTICATE_FUNCTION)
    // an empty requirement (optional authentication) adds no credential
    val credentialRequirements = security.filter { it.isNotEmpty() }
    if (credentialRequirements.isEmpty()) return null
    val enumClass = securitySchemeEnumClass(clientConfigurationClass)
    val requirements =
        credentialRequirements.map { requirement ->
            CodeBlock.of(
                "setOf(%L)",
                requirement.map { CodeBlock.of("%T.%N", enumClass, it.constantName) }.joinToCode(),
            )
        }
    return CodeBlock.of("configuration.%N(this, listOf(%L))\n", AUTHENTICATE_FUNCTION, requirements.joinToCode())
}

/**
 * Builds the members of `ClientConfiguration` that add the credentials of the [schemes] to a request:
 * the `SecurityScheme` enum, `authenticate` and its private helpers.
 */
internal class SecuritySchemeMembers(
    private val schemes: List<SecuritySchemeSpec>,
    clientConfigurationClass: ClassName,
) {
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

    fun functions(): List<FunSpec> = listOf(authenticate(), hasCredentials(), addCredentials())

    private fun authenticate(): FunSpec {
        val requirementsType: TypeName = LIST.parameterizedBy(SET.parameterizedBy(enumClass)).copy(nullable = true)
        return FunSpec
            .builder(AUTHENTICATE_FUNCTION)
            .addKdoc(
                """
                |Adds to [%N] the credentials of the first of the [%N] (alternatives, each one a set of schemes
                |to use together) whose credentials are all configured. When no requirement can be fulfilled,
                |no credential is added. When [%N] is null, every configured credential is added.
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
                scheme.credentialParamNames.map { CodeBlock.of("%N != null", it) }.joinToCode(" && "),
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

    private fun SecuritySchemeSpec.addCredentialsCode(): CodeBlock =
        when (this) {
            is SecuritySchemeSpec.ApiKey -> {
                when (location) {
                    SecuritySchemeLocationSpec.HEADER -> {
                        CodeBlock.of("%N?.let { %N.$ALIAS_HEADER(%S, it) }", paramName, REQUEST, keyName)
                    }

                    SecuritySchemeLocationSpec.QUERY -> {
                        CodeBlock.of("%N?.let { %N.url.parameters.append(%S, it) }", paramName, REQUEST, keyName)
                    }

                    SecuritySchemeLocationSpec.COOKIE -> {
                        CodeBlock.of("%N?.let { %N.%M(%S, it) }", paramName, REQUEST, cookieMember, keyName)
                    }
                }
            }

            is SecuritySchemeSpec.HttpBasic -> {
                CodeBlock.of(
                    "if (%N != null && %N != null) %N.%M(%N, %N)",
                    usernameParamName,
                    passwordParamName,
                    REQUEST,
                    basicAuthMember,
                    usernameParamName,
                    passwordParamName,
                )
            }

            is SecuritySchemeSpec.Token -> {
                CodeBlock.of("%N?.let { %N.%M(it) }", paramName, REQUEST, bearerAuthMember)
            }
        }
}

/** The `ClientConfiguration` parameters holding the credentials of this scheme, with their KDoc. */
internal fun SecuritySchemeSpec.credentialParameters(): List<Pair<String, String>> =
    when (this) {
        is SecuritySchemeSpec.HttpBasic -> {
            listOf(
                usernameParamName to "The user name of the HTTP Basic authentication, sent with [$passwordParamName].",
                passwordParamName to "The password of the HTTP Basic authentication, sent with [$usernameParamName].",
            )
        }

        else -> {
            listOf(paramName to description())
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
