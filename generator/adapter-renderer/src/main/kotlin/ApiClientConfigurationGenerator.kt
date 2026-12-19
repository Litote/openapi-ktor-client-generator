package org.litote.openapi.ktor.client.generator.adapter.renderer

import com.squareup.kotlinpoet.ClassName
import com.squareup.kotlinpoet.CodeBlock
import com.squareup.kotlinpoet.FileSpec
import com.squareup.kotlinpoet.FunSpec
import com.squareup.kotlinpoet.KModifier
import com.squareup.kotlinpoet.LambdaTypeName
import com.squareup.kotlinpoet.MemberName
import com.squareup.kotlinpoet.ParameterSpec
import com.squareup.kotlinpoet.ParameterizedTypeName
import com.squareup.kotlinpoet.ParameterizedTypeName.Companion.parameterizedBy
import com.squareup.kotlinpoet.PropertySpec
import com.squareup.kotlinpoet.STAR
import com.squareup.kotlinpoet.TypeName
import com.squareup.kotlinpoet.TypeSpec
import com.squareup.kotlinpoet.UNIT
import com.squareup.kotlinpoet.asTypeName
import com.squareup.kotlinpoet.joinToCode
import io.ktor.client.HttpClient
import io.ktor.client.HttpClientConfig
import io.ktor.client.engine.HttpClientEngineFactory
import kotlinx.serialization.json.Json
import org.litote.openapi.ktor.client.generator.ApiGeneratorConfiguration
import org.litote.openapi.ktor.client.generator.adapter.writer.KotlinPoetFileWriter
import org.litote.openapi.ktor.client.generator.domain.ClientConfigurationSpec
import org.litote.openapi.ktor.client.generator.domain.SecuritySchemeLocationSpec
import org.litote.openapi.ktor.client.generator.domain.SecuritySchemeSpec
import org.litote.openapi.ktor.client.generator.port.ApiConfigurationGeneratorConfig
import org.litote.openapi.ktor.client.generator.port.ApiConfigurationRenderer
import org.litote.openapi.ktor.client.generator.port.ApiFileSystemWriter
import org.litote.openapi.ktor.client.generator.port.StringFormatType
import org.litote.openapi.ktor.client.generator.stringFormatTypes

public class ApiClientConfigurationGenerator public constructor(
    private val clientConfiguration: ClientConfigurationSpec,
    private val configuration: ApiGeneratorConfiguration,
    private val fileSystemWriter: ApiFileSystemWriter = KotlinPoetFileWriter(),
) : ApiConfigurationRenderer,
    ApiConfigurationGeneratorConfig {
    private val stringFormatTypes: Map<String, StringFormatType> = configuration.modules.stringFormatTypes()

    private companion object {
        const val EMPTY_LAMBDA: String = "{}"
        val engineFactoryType: ParameterizedTypeName =
            HttpClientEngineFactory::class.asTypeName().parameterizedBy(STAR)
        val httpClientConfigType: LambdaTypeName =
            LambdaTypeName.get(
                receiver = HttpClientConfig::class.asTypeName().parameterizedBy(STAR),
                returnType = UNIT,
            )
        val loggingClass: ClassName = ClassName("io.ktor.client.plugins.logging", "Logging")
        val logLevelClass: ClassName = ClassName("io.ktor.client.plugins.logging", "LogLevel")
        val contentNegotiationClass: ClassName =
            ClassName("io.ktor.client.plugins.contentnegotiation", "ContentNegotiation")
        val jsonMember: MemberName = MemberName("io.ktor.serialization.kotlinx.json", "json")
        val contentTypeClass: ClassName = ClassName("io.ktor.http", "ContentType")
        val userAgentMember: MemberName = MemberName("io.ktor.client.plugins", "UserAgent")
        val sseClass: ClassName = ClassName("io.ktor.client.plugins.sse", "SSE")
        val nullableStringType: TypeName = String::class.asTypeName().copy(nullable = true)
        val stringMapType: ParameterizedTypeName =
            Map::class.asTypeName().parameterizedBy(String::class.asTypeName(), String::class.asTypeName())
        const val INSTALL_PLUGIN: String = "install(%T)"
        const val SERVER_VARIABLES: String = "serverVariables"
        const val DEFAULT_SERVER_VARIABLES: String = "DEFAULT_SERVER_VARIABLES"
        const val SERVER_URL_TEMPLATE: String = "SERVER_URL_TEMPLATE"
        const val SERVER_URL_FUNCTION: String = "serverUrl"
        val exceptionLoggerType: LambdaTypeName =
            LambdaTypeName.get(
                receiver = Throwable::class.asTypeName(),
                returnType = UNIT,
            )
    }

    /** The default engine, or null when Ktor selects the engine of the platform. */
    private val engineMember: MemberName? =
        configuration.engine.takeUnless { it == ApiGeneratorConfiguration.PLATFORM_ENGINE }?.let { engine ->
            val separator = engine.lastIndexOf('.')
            require(separator > 0 && separator < engine.length - 1) {
                "engine must be the fully qualified name of an HttpClientEngineFactory or " +
                    "\"${ApiGeneratorConfiguration.PLATFORM_ENGINE}\", found \"$engine\""
            }
            MemberName(engine.substring(0, separator), engine.substring(separator + 1))
        }
    private val engineType: TypeName = engineFactoryType.copy(nullable = engineMember == null)

    private val securitySchemes: List<SecuritySchemeSpec> = clientConfiguration.securitySchemes
    private val hasServerVariables: Boolean = clientConfiguration.serverVariables.isNotEmpty()
    private val headerApiKeys: List<SecuritySchemeSpec.ApiKey> =
        securitySchemes.filterIsInstance<SecuritySchemeSpec.ApiKey>().filter {
            it.location == SecuritySchemeLocationSpec.HEADER
        }

    /**
     * The API keys sent in a header or the query: `defaultHttpClientConfig` keeps a parameter for each of them, as in the
     * previous versions, so that the existing calls still compile and still send the keys.
     */
    private val defaultConfigApiKeys: List<SecuritySchemeSpec.ApiKey> =
        securitySchemes.filterIsInstance<SecuritySchemeSpec.ApiKey>().filter {
            it.location != SecuritySchemeLocationSpec.COOKIE
        }

    /** Lowercase names of the headers that carry credentials: masked in the logs. */
    private val sensitiveHeaders: List<String> =
        (listOf("authorization", "cookie", "set-cookie") + headerApiKeys.map { it.keyName.lowercase() }).distinct()

    /**
     * The property of each credential parameter of the [securitySchemes]: computed once the modules have added their
     * [additionalStringParameters].
     */
    private val credentialPropertyNames: Map<String, String> by lazy {
        credentialPropertyNames(securitySchemes, additionalStringParameters)
    }

    /** The constructor parameters holding the credentials of the [securitySchemes]. */
    private val credentialParameters: List<Pair<String, String>> by lazy {
        securitySchemes.flatMap { it.credentialParameters(credentialPropertyNames) }
    }

    private fun buildDefaultConfigLambda(): CodeBlock {
        val builder =
            CodeBlock
                .builder()
                .beginControlFlow("{")
                .beginControlFlow(INSTALL_PLUGIN, loggingClass)
                .addStatement("level = %N", "logLevel")
                .addStatement(
                    "sanitizeHeader { header -> header.lowercase() in setOf(%L) }",
                    sensitiveHeaders.map { CodeBlock.of("%S", it) }.joinToCode(),
                ).endControlFlow()
                .beginControlFlow(INSTALL_PLUGIN, contentNegotiationClass)
                .addStatement("%M(%N)", jsonMember, "json")

        if (clientConfiguration.hasYamlContentType) {
            val yamlConverterClass = ClassName(configuration.clientPackage, "YamlContentConverter")
            builder
                .addStatement(
                    "register(%T(%S, %S), %T(%N))",
                    contentTypeClass,
                    "application",
                    "yaml",
                    yamlConverterClass,
                    "json",
                ).addStatement(
                    "register(%T(%S, %S), %T(%N))",
                    contentTypeClass,
                    "application",
                    "x-yaml",
                    yamlConverterClass,
                    "json",
                )
        }

        builder.endControlFlow()
        // The `sse` functions of Ktor fail when the plugin is not installed.
        if (clientConfiguration.hasSseOperations) builder.addStatement(INSTALL_PLUGIN, sseClass)
        builder
            .beginControlFlow("%M", MemberName("io.ktor.client.plugins", "defaultRequest"))
            .addStatement("url(%N)", "baseUrl")
        defaultConfigApiKeys.forEach { scheme ->
            if (scheme.location == SecuritySchemeLocationSpec.HEADER) {
                builder.addStatement("%N?.let { %L(%S, it) }", scheme.paramName, ALIAS_HEADER, scheme.keyName)
            } else {
                builder.addStatement("%N?.let { url.parameters.append(%S, it) }", scheme.paramName, scheme.keyName)
            }
        }
        builder
            .endControlFlow()
            .beginControlFlow("if (%N != null)", "userAgent")
            .beginControlFlow("install(%M)", userAgentMember)
            .addStatement("agent = %N", "userAgent")
            .endControlFlow()
            .endControlFlow()
            .addStatement("%N()", "httpClientAuthorization")
            .endControlFlow()

        return builder.build()
    }

    private fun buildDefaultHttpClientConfig(): FunSpec {
        val funBuilder =
            FunSpec
                .builder("defaultHttpClientConfig")
                .addParameter("baseUrl", String::class)
                .addParameter("json", Json::class)
                .addParameter("logLevel", logLevelClass)

        if (defaultConfigApiKeys.isNotEmpty()) {
            funBuilder.addKdoc(
                "%L\n",
                "The API key parameters are kept for compatibility: a key passed here is added to every request.\n" +
                    "Prefer the properties of ClientConfiguration, sent according to the security of each operation.",
            )
        }
        defaultConfigApiKeys.forEach { scheme ->
            funBuilder.addParameter(
                ParameterSpec
                    .builder(scheme.paramName, nullableStringType)
                    .defaultValue("null")
                    .build(),
            )
        }

        funBuilder
            .addParameter(
                ParameterSpec
                    .builder("userAgent", nullableStringType)
                    .defaultValue("null")
                    .build(),
            ).addParameter(
                ParameterSpec
                    .builder("httpClientAuthorization", httpClientConfigType)
                    .build(),
            )

        return funBuilder
            .returns(httpClientConfigType)
            .addStatement("return %L", buildDefaultConfigLambda())
            .build()
    }

    // mutable properties for modules
    override val jsonDefaultValueProperties: MutableMap<String, String> = mutableMapOf("ignoreUnknownKeys" to "true")
    override var exceptionLoggingDefaultValue: String = "{ printStackTrace() }"
    override var httpClientAuthorizationDefaultValue: String = EMPTY_LAMBDA
    override val httpClientAuthorizationStatements: MutableList<String> = mutableListOf()
    override val additionalStringParameters: MutableList<String> = mutableListOf()
    override var logLevelDefaultValue: String = "LogLevel.HEADERS"
    override val additionalImports: MutableList<Pair<String, String>> = mutableListOf()
    // end mutable properties for modules

    private val jsonDefaultValue: CodeBlock
        get() =
            CodeBlock
                .builder()
                .add(
                    "%T { ${
                        jsonDefaultValueProperties.entries.joinToString(
                            separator = "\n",
                            prefix = "\n",
                            postfix = "\n",
                        ) {
                            "${it.key} = ${it.value}"
                        }
                    } }",
                    Json::class,
                ).build()

    /**
     * Default value of the `httpClientAuthorization` parameter: [httpClientAuthorizationDefaultValue]
     * followed by the [httpClientAuthorizationStatements] added by the modules.
     */
    private val httpClientAuthorizationDefault: CodeBlock
        get() {
            if (httpClientAuthorizationStatements.isEmpty()) {
                return CodeBlock.of("%L", httpClientAuthorizationDefaultValue)
            }
            val builder = CodeBlock.builder().add("{\n").indent()
            if (httpClientAuthorizationDefaultValue.trim() != EMPTY_LAMBDA) {
                builder
                    .addStatement("val defaultAuthorization: %T = %L", httpClientConfigType, httpClientAuthorizationDefaultValue)
                    .addStatement("defaultAuthorization()")
            }
            httpClientAuthorizationStatements.forEach { builder.addStatement("%L", it) }
            return builder.unindent().add("}").build()
        }

    internal fun buildConstructor(): FunSpec {
        val builder =
            FunSpec
                .constructorBuilder()
                .apply {
                    if (hasServerVariables) {
                        addParameter(
                            ParameterSpec
                                .builder(SERVER_VARIABLES, stringMapType)
                                .defaultValue("%N", DEFAULT_SERVER_VARIABLES)
                                .build(),
                        )
                    }
                }.addParameter(
                    ParameterSpec
                        .builder("baseUrl", String::class)
                        .apply {
                            if (hasServerVariables) {
                                defaultValue("%N(%N)", SERVER_URL_FUNCTION, SERVER_VARIABLES)
                            } else {
                                defaultValue("%S", clientConfiguration.serverUrl)
                            }
                        }.build(),
                ).addParameter(
                    ParameterSpec
                        .builder("logLevel", logLevelClass)
                        .defaultValue("%L", logLevelDefaultValue)
                        .build(),
                )

        credentialParameters.forEach { (paramName, _) ->
            builder.addParameter(
                ParameterSpec
                    .builder(paramName, nullableStringType)
                    .defaultValue("null")
                    .build(),
            )
        }

        additionalStringParameters.forEach { paramName ->
            builder.addParameter(
                ParameterSpec
                    .builder(paramName, String::class.asTypeName().copy(nullable = true))
                    .defaultValue("null")
                    .build(),
            )
        }

        val userAgent = configuration.userAgent
        builder
            .addParameter(
                ParameterSpec
                    .builder("userAgent", nullableStringType)
                    .apply { if (userAgent == null) defaultValue("null") else defaultValue("%S", userAgent) }
                    .build(),
            ).addParameter(
                ParameterSpec
                    .builder("engine", engineType)
                    .apply { if (engineMember == null) defaultValue("null") else defaultValue("%M", engineMember) }
                    .build(),
            ).addParameter(
                ParameterSpec
                    .builder("json", Json::class)
                    .defaultValue(jsonDefaultValue)
                    .build(),
            ).addParameter(
                ParameterSpec
                    .builder("httpClientAuthorization", httpClientConfigType)
                    .defaultValue(httpClientAuthorizationDefault)
                    .build(),
            )

        val httpClientConfigDefaultValue =
            CodeBlock.of(
                // after the API key parameters of defaultHttpClientConfig, the arguments are named
                if (defaultConfigApiKeys.isEmpty()) {
                    "%N(%N, %N, %N, %N, %N)"
                } else {
                    "%N(%N, %N, %N, userAgent = %N, httpClientAuthorization = %N)"
                },
                "defaultHttpClientConfig",
                "baseUrl",
                "json",
                "logLevel",
                "userAgent",
                "httpClientAuthorization",
            )

        builder
            .addParameter(
                ParameterSpec
                    .builder("httpClientConfig", httpClientConfigType)
                    .defaultValue(httpClientConfigDefaultValue)
                    .build(),
            ).addParameter(
                ParameterSpec
                    .builder("client", HttpClient::class)
                    .apply {
                        if (engineMember == null) {
                            defaultValue(
                                "%N?.let { %T(it) { %N() } } ?: %T { %N() }",
                                "engine",
                                HttpClient::class,
                                "httpClientConfig",
                                HttpClient::class,
                                "httpClientConfig",
                            )
                        } else {
                            defaultValue("%T(%N) { %N() }", HttpClient::class, "engine", "httpClientConfig")
                        }
                    }.build(),
            ).addParameter(
                ParameterSpec
                    .builder("exceptionLogger", exceptionLoggerType)
                    .defaultValue(exceptionLoggingDefaultValue)
                    .build(),
            )

        return builder.build()
    }

    internal fun buildCompanion(): TypeSpec {
        val companionBuilder = TypeSpec.companionObjectBuilder()

        companionBuilder.addProperty(
            PropertySpec
                .builder("defaultClientConfiguration", ClassName("", "ClientConfiguration"))
                .delegate("lazy { %L() }", "ClientConfiguration")
                .build(),
        )

        clientConfiguration.componentParameters.forEach { spec ->
            val specDefaultValue = spec.defaultValue
            if (specDefaultValue != null) {
                val typeName =
                    spec.type.toTypeName(configuration.resolvedModelPackage, configuration.modelPackageOverrides, stringFormatTypes)
                val formatType = spec.type.stringFormatType(stringFormatTypes)
                // Only add const if the type supports it (primitives); mapped string formats get a parsed val
                if (isConstSupported(typeName) || formatType != null) {
                    companionBuilder.addProperty(
                        PropertySpec
                            .builder("${spec.constName}_DEFAULT_VALUE", typeName)
                            .apply { if (formatType == null) addModifiers(KModifier.CONST) }
                            .initializer(specDefaultValue.toCodeBlock(formatType))
                            .build(),
                    )
                }
            }
        }

        if (hasServerVariables) {
            addServerVariables(companionBuilder)
        }
        companionBuilder.addFunction(buildDefaultHttpClientConfig())
        return companionBuilder.build()
    }

    /** Adds the template of the server URL, the default values of its variables and the function that substitutes them. */
    private fun addServerVariables(companionBuilder: TypeSpec.Builder) {
        companionBuilder
            .addProperty(
                PropertySpec
                    .builder(SERVER_URL_TEMPLATE, String::class, KModifier.CONST)
                    .addKdoc("The URL of the server, with a `{name}` placeholder for each server variable.\n")
                    .initializer("%S", clientConfiguration.serverUrl)
                    .build(),
            ).addProperty(
                PropertySpec
                    .builder(DEFAULT_SERVER_VARIABLES, stringMapType)
                    .addKdoc("The default value of each server variable, by name.\n")
                    .initializer(
                        "mapOf(%L)",
                        clientConfiguration.serverVariables
                            .map { (name, value) -> CodeBlock.of("%S to %S", name, value) }
                            .joinToCode(),
                    ).build(),
            ).addFunction(
                FunSpec
                    .builder(SERVER_URL_FUNCTION)
                    .addKdoc(
                        "Returns [%N] with the given values of the server variables, and the default values of the others.\n",
                        SERVER_URL_TEMPLATE,
                    ).addParameter(
                        ParameterSpec
                            .builder(SERVER_VARIABLES, stringMapType)
                            .defaultValue("%N", DEFAULT_SERVER_VARIABLES)
                            .build(),
                    ).returns(String::class)
                    .addStatement("val unknown = %N.keys - %N.keys", SERVER_VARIABLES, DEFAULT_SERVER_VARIABLES)
                    .addStatement(
                        "require(unknown.isEmpty()) { %S + unknown + %S + %N.keys }",
                        "Unknown server variables: ",
                        ". Known variables: ",
                        DEFAULT_SERVER_VARIABLES,
                    ).addStatement(
                        "return (%N + %N).entries.fold(%N) { url, (name, value) -> url.replace(%S + name + %S, value) }",
                        DEFAULT_SERVER_VARIABLES,
                        SERVER_VARIABLES,
                        SERVER_URL_TEMPLATE,
                        "{",
                        "}",
                    ).build(),
            )
    }

    internal fun buildClientConfiguration(
        constructor: FunSpec,
        companion: TypeSpec,
    ): TypeSpec {
        val builder =
            TypeSpec
                .classBuilder("ClientConfiguration")
                .primaryConstructor(constructor)
                .apply {
                    if (hasServerVariables) {
                        addProperty(PropertySpec.builder(SERVER_VARIABLES, stringMapType).initializer(SERVER_VARIABLES).build())
                    }
                }.addProperty(
                    PropertySpec
                        .builder("baseUrl", String::class)
                        .initializer("baseUrl")
                        .build(),
                ).addProperty(
                    PropertySpec
                        .builder("logLevel", logLevelClass)
                        .initializer("logLevel")
                        .build(),
                )

        credentialParameters.forEach { (paramName, kdoc) ->
            builder.addProperty(
                PropertySpec
                    .builder(paramName, nullableStringType)
                    .initializer(paramName)
                    .addKdoc("%L\n", kdoc)
                    .build(),
            )
        }

        additionalStringParameters.forEach { paramName ->
            builder.addProperty(
                PropertySpec
                    .builder(paramName, String::class.asTypeName().copy(nullable = true))
                    .initializer(paramName)
                    .build(),
            )
        }

        builder
            .addProperty(
                PropertySpec
                    .builder("userAgent", nullableStringType)
                    .initializer("userAgent")
                    .build(),
            ).addProperty(
                PropertySpec
                    .builder("engine", engineType)
                    .initializer("engine")
                    .build(),
            ).addProperty(
                PropertySpec
                    .builder("json", Json::class)
                    .initializer("json")
                    .build(),
            ).addProperty(
                PropertySpec
                    .builder("httpClientAuthorization", httpClientConfigType)
                    .initializer("httpClientAuthorization")
                    .build(),
            ).addProperty(
                PropertySpec
                    .builder("httpClientConfig", httpClientConfigType)
                    .initializer("httpClientConfig")
                    .build(),
            ).addProperty(
                PropertySpec
                    .builder("client", HttpClient::class)
                    .initializer("client")
                    .build(),
            ).addProperty(
                PropertySpec
                    .builder("exceptionLogger", exceptionLoggerType)
                    .initializer("exceptionLogger")
                    .build(),
            )

        if (securitySchemes.isNotEmpty()) {
            val members =
                SecuritySchemeMembers(
                    securitySchemes,
                    ClassName(configuration.clientPackage, "ClientConfiguration"),
                    credentialPropertyNames,
                )
            builder.addType(members.enumType()).addFunctions(members.functions())
        }

        return builder.addType(companion).build()
    }

    internal fun writeFile(clientConfiguration: TypeSpec) {
        val fileSpec =
            FileSpec
                .builder(configuration.clientPackage, "ClientConfiguration")
                .apply {
                    if (headerApiKeys.isNotEmpty()) {
                        addAliasedImport(headerMember, ALIAS_HEADER)
                    }
                    additionalImports.forEach { (packageName, simpleName) ->
                        addImport(packageName, simpleName)
                    }
                }.addType(clientConfiguration)
                .build()
        fileSystemWriter.write(fileSpec.toGeneratedFile(), configuration.outputDirectory)
    }

    override fun render() {
        val constructor = buildConstructor()
        val companion = buildCompanion()
        val clientConfiguration = buildClientConfiguration(constructor, companion)
        writeFile(clientConfiguration)
        OperationResponseGenerator(
            clientPackage = configuration.clientPackage,
            outputDirectory = configuration.outputDirectory,
            // a sealed type requires its implementations in the same module and package
            sealed = !configuration.splitByClient && configuration.configPackage == configuration.clientPackage,
            fileSystemWriter = fileSystemWriter,
        ).render()
        StringFormatSerializersGenerator(
            clientPackage = configuration.clientPackage,
            outputDirectory = configuration.outputDirectory,
            stringFormatTypes = stringFormatTypes,
            fileSystemWriter = fileSystemWriter,
        ).render()
        if (this.clientConfiguration.hasYamlContentType) {
            YamlContentConverterGenerator(
                clientPackage = configuration.clientPackage,
                outputDirectory = configuration.outputDirectory,
                fileSystemWriter = fileSystemWriter,
            ).render()
        }
    }
}
