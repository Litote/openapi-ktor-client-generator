package org.litote.openapi.ktor.client.generator.adapter.renderer

import com.squareup.kotlinpoet.BYTE_ARRAY
import com.squareup.kotlinpoet.ClassName
import com.squareup.kotlinpoet.CodeBlock
import com.squareup.kotlinpoet.FunSpec
import com.squareup.kotlinpoet.KModifier
import com.squareup.kotlinpoet.LambdaTypeName
import com.squareup.kotlinpoet.MemberName
import com.squareup.kotlinpoet.ParameterSpec
import com.squareup.kotlinpoet.ParameterizedTypeName.Companion.parameterizedBy
import com.squareup.kotlinpoet.PropertySpec
import com.squareup.kotlinpoet.STRING
import com.squareup.kotlinpoet.TypeSpec
import com.squareup.kotlinpoet.TypeVariableName
import com.squareup.kotlinpoet.UNIT
import org.litote.openapi.ktor.client.generator.domain.DomainTypeSpec
import org.litote.openapi.ktor.client.generator.domain.FormFieldSpec
import org.litote.openapi.ktor.client.generator.domain.OperationParameterSpec
import org.litote.openapi.ktor.client.generator.domain.OperationSpec
import org.litote.openapi.ktor.client.generator.domain.ParameterStyleSpec
import org.litote.openapi.ktor.client.generator.domain.RequestBodySpec
import org.litote.openapi.ktor.client.generator.port.StringFormatType
import org.litote.openapi.ktor.client.generator.shared.capitalize
import org.litote.openapi.ktor.client.generator.shared.uncapitalize

/**
 * Builds individual API operations (methods) for a client class.
 */
internal class OperationBuilder(
    private val modelGenerator: ApiModelGenerator,
    private val responseBuilder: ResponseBuilder,
    private val clientConfigurationClass: ClassName,
    private val modelPackage: String,
    private val clientPackage: String,
    private val modelPackageOverrides: Map<String, String> = emptyMap(),
    private val stringFormatTypes: Map<String, StringFormatType> = emptyMap(),
) {
    private data class OperationParameters(
        val pathParameters: List<OperationParameterSpec>,
        val queryParameters: List<OperationParameterSpec>,
        val headerParameters: List<OperationParameterSpec>,
        val cookieParameters: List<OperationParameterSpec>,
        val trimmedPath: CodeBlock,
        /** The method to set when Ktor has no function for it, null otherwise. */
        val customMethod: String?,
        /** The statement that adds the credentials to the request, or null when the operation needs none. */
        val authentication: CodeBlock?,
    )

    /**
     * What sets an overload of an operation apart from its regular method.
     *
     * @property flowRequestBody true when the body is a `Flow` of the items of its JSON sequence
     * @property kdoc a paragraph appended to the KDoc of the operation
     */
    private data class OperationOverload(
        val flowRequestBody: Boolean = false,
        val kdoc: String? = null,
    )

    private data class RequestBodyContext(
        val requestBody: RequestBodySpec?,
        val hasJsonContentType: Boolean,
        val hasYamlContentType: Boolean,
        /** The enum of the media types of the body, when it can be sent in several ones (`RequestBodySpec.representations`). */
        val contentTypeEnum: ClassName? = null,
        /** The JSON sequence media type of a body given as a `Flow` of items, null when the body is not a `Flow`. */
        val flowMediaType: String? = null,
    )

    private data class ResponseBuildContext(
        val sealedClass: ClassName,
        val entries: List<RenderedResponseEntry>,
        val baseName: String,
        val acceptContentTypes: List<String>,
    ) {
        val unknownFailureClass: ClassName get() = sealedClass.peerClass("${baseName}ResponseUnknownFailure")
    }

    private companion object {
        /** The `2XX` and `3XX` status code ranges, never decoded with the schema of a failure `default` response. */
        private val UNKNOWN_RANGES_WITH_DEFAULT = listOf(2, 3)
        private const val KTOR_HTTP = "io.ktor.http"
        private const val KTOR_REQUEST = "io.ktor.client.request"
        private const val KTOR_FORMS = "io.ktor.client.request.forms"
        private const val CALL_WITH_MEDIA_TYPE = "%M(%T.parse(%S))"
        private const val UNKNOWN_FAILURE = "%T(response.status.value, response.headers, %L)"
        private const val APPEND_PARAMETER = "parameters.append(%S, %L)\n"
        private const val IF_NOT_NULL = "if (%N != null)"

        val bodyMember = MemberName("io.ktor.client.call", "body")
        val bodyAsChannelMember = MemberName("io.ktor.client.statement", "bodyAsChannel")
        val setBodyMember = MemberName(KTOR_REQUEST, "setBody")
        val contentTypeMember = MemberName(KTOR_HTTP, "contentType")
        val acceptMember = MemberName(KTOR_REQUEST, "accept")
        val contentTypeClass = ClassName(KTOR_HTTP, "ContentType")
        val formDataMember = MemberName(KTOR_FORMS, "formData")
        val formDataContentClass = ClassName(KTOR_FORMS, "FormDataContent")
        val multiPartFormDataContentClass = ClassName(KTOR_FORMS, "MultiPartFormDataContent")
        val textContentClass = ClassName("io.ktor.http.content", "TextContent")
        val channelWriterContentClass = ClassName("io.ktor.http.content", "ChannelWriterContent")
        val writeStringUtf8Member = MemberName("io.ktor.utils.io", "writeStringUtf8")
        val flowClass = ClassName("kotlinx.coroutines.flow", "Flow")
        val parametersClass = ClassName(KTOR_HTTP, "Parameters")
        val headersClass = ClassName(KTOR_HTTP, "Headers")
        val httpHeadersClass = ClassName(KTOR_HTTP, "HttpHeaders")
        val httpMethodClass = ClassName(KTOR_HTTP, "HttpMethod")
        val sseMember = MemberName("io.ktor.client.plugins.sse", "sse")
        val clientSseSessionClass = ClassName("io.ktor.client.plugins.sse", "ClientSSESession")
        val cancellationExceptionClass = ClassName("kotlin.coroutines.cancellation", "CancellationException")
        const val ALIAS_HEADER = "setHeader"
        const val STREAMING_SUFFIX = "Streaming"
        const val CATCH_EXCEPTION = "catch(e: %T)"
        val exceptionClass = ClassName("kotlin", "Exception")

        /** The methods that have their own function in Ktor. */
        val KTOR_METHODS = setOf("get", "put", "post", "delete", "options", "head", "patch")

        /** The methods with a field in lowercase in the path items. */
        val PATH_ITEM_METHODS = KTOR_METHODS + setOf("trace", "query")
        const val BLOCK_INVOKED = "blockInvoked"
        const val RECEIVED_RESPONSE = "receivedResponse"
        val httpResponseClass = ClassName("io.ktor.client.statement", "HttpResponse")
        const val REQUEST_CONTENT_TYPE = "requestContentType"
        val FLOW_REQUEST_OVERLOAD = OperationOverload(flowRequestBody = true, kdoc = FLOW_REQUEST_KDOC)
        const val TYPED_SSE_KDOC =
            "\nReturns the server-sent events of the stream, decoded according to their `event` field. The request is sent " +
                "when the flow is collected. An error (a response that is not a 2xx event stream, an event that cannot be " +
                "decoded) is thrown by the collection, not passed to `exceptionLogger`.\n"
        const val FLOW_REQUEST_KDOC =
            "\nSends each item of [request] as soon as it is emitted. The flow is collected again if the request is sent again " +
                "(retry, redirect).\n"
        const val MEDIA_TYPE_PROPERTY = "mediaType"
        const val ENUM_VALUE_SUFFIX = ".serialName()"
        private val nonIdentifierChars = Regex("[^A-Za-z0-9]+")

        /** The enum constant of a media type: `application/x-ndjson` -> `APPLICATION_X_NDJSON`. */
        fun mediaTypeConstantName(mediaType: String): String = mediaType.replace(nonIdentifierChars, "_").uppercase()
    }

    /**
     * Builds an operation: its types and abstract declaration are added to the client interface,
     * its implementation to the client class.
     */
    fun buildOperation(
        context: ClientGenerationContext,
        operationInfo: OperationSpec,
        interfaceBuilder: TypeSpec.Builder,
        clientBuilder: TypeSpec.Builder,
        clientName: String,
    ) {
        val responseBaseName = operationInfo.name
        val functionName = responseBaseName.uncapitalize()

        // Request body - build form type and add to client
        val requestBody = operationInfo.requestBody
        requestBody?.let {
            if (it.isMultipartFormData || it.isUrlEncodedForm) {
                buildFormBodyDefinition(it, responseBaseName, interfaceBuilder)
            }
        }

        val interfaceClass = ClassName(clientPackage, clientName)

        // Inline models (e.g. inline request body objects)
        operationInfo.inlineModels.forEach { modelSpec ->
            modelGenerator.buildModel(modelSpec, interfaceClass)?.let { interfaceBuilder.addType(it) }
        }

        val parameters = operationInfo.parameters
        val pathParameters = parameters.filter { it.isPath }
        val queryParameters = parameters.filter { it.isQuery }
        val headerParameters = parameters.filter { it.isHeader }
        val cookieParameters = parameters.filter { it.isCookie }

        if (pathParameters.isNotEmpty()) context.hasPathComponents = true
        if (headerParameters.isNotEmpty()) context.hasHeaders = true
        parameters.forEach { param -> param.serializationHelper()?.let { context.parameterHelpers.add(it) } }
        requestBody?.formFields?.forEach { field ->
            field.serializationHelper(requestBody.isMultipartFormData)?.let { context.parameterHelpers.add(it) }
        }

        val trimmedPath = buildPathExpression(operationInfo.path, pathParameters)
        val operationParams =
            OperationParameters(
                pathParameters = pathParameters,
                queryParameters = queryParameters,
                headerParameters = headerParameters,
                cookieParameters = cookieParameters,
                trimmedPath = trimmedPath,
                customMethod = operationInfo.customMethod,
                authentication = authenticateStatement(operationInfo.security, context.securityRequirementConstants),
            )

        val requestBodyCtx = requestBodyContext(requestBody, interfaceClass, operationInfo)
        requestBodyCtx.contentTypeEnum?.let { enumClass ->
            requestBody?.let { interfaceBuilder.addType(buildRequestContentTypeEnum(enumClass, it)) }
        }
        if (operationInfo.isSse) {
            context.hasSseOperations = true
            buildSseOperation(
                operationInfo = operationInfo,
                interfaceBuilder = interfaceBuilder,
                interfaceClass = interfaceClass,
                clientBuilder = clientBuilder,
                functionName = functionName,
                params = operationParams,
                requestBodyCtx = requestBodyCtx,
            )
            return
        }

        context.hasUnknownFailures = true
        val acceptContentTypes = operationInfo.successContentTypes()
        operationInfo.responses.filter { it.isJsonSequence }.forEach { entry ->
            if (entry.isJsonTextSequence) context.hasJsonTextSequenceResponses = true else context.hasJsonSequenceResponses = true
        }
        if (operationInfo.responses.any { it.isJsonString(stringFormatTypes) }) context.hasJsonStringResponses = true

        val responseSealedName = "${responseBaseName}Response"
        val responseSealedClass = interfaceClass.nestedClass(responseSealedName)
        val responseEntries =
            responseBuilder.buildResponseTypes(
                operationInfo.responses,
                interfaceBuilder,
                responseBaseName,
                responseSealedClass,
                modelPackage,
                modelPackageOverrides,
            )

        val methodMember = MemberName(KTOR_REQUEST, if (operationInfo.customMethod != null) "request" else operationInfo.method)
        val funBuilder =
            declareOperation(interfaceBuilder, interfaceClass, operationInfo, functionName, operationParams) {
                returns(responseSealedClass)
            }

        funBuilder.addCode(
            buildFunctionBody(
                methodMember = methodMember,
                operationParams = operationParams,
                requestBodyCtx = requestBodyCtx,
                responseCtx =
                    ResponseBuildContext(
                        sealedClass = responseSealedClass,
                        entries = responseEntries,
                        baseName = responseBaseName,
                        acceptContentTypes = acceptContentTypes,
                    ),
            ),
        )

        clientBuilder.addFunction(funBuilder.build())

        requestBody?.jsonSequenceMediaType()?.let { mediaType ->
            val flowRequestBodyCtx =
                RequestBodyContext(
                    requestBody = requestBody,
                    hasJsonContentType = false,
                    hasYamlContentType = false,
                    flowMediaType = mediaType,
                )
            val flowFunBuilder =
                declareOperation(interfaceBuilder, interfaceClass, operationInfo, functionName, operationParams, FLOW_REQUEST_OVERLOAD) {
                    returns(responseSealedClass)
                }
            flowFunBuilder.addCode(
                buildFunctionBody(
                    methodMember = methodMember,
                    operationParams = operationParams,
                    requestBodyCtx = flowRequestBodyCtx,
                    responseCtx =
                        ResponseBuildContext(
                            sealedClass = responseSealedClass,
                            entries = responseEntries,
                            baseName = responseBaseName,
                            acceptContentTypes = acceptContentTypes,
                        ),
                ),
            )
            clientBuilder.addFunction(flowFunBuilder.build())
        }

        if (operationInfo.hasStreamableSuccessBody()) {
            buildStreamingOperation(
                operationInfo = operationInfo,
                interfaceBuilder = interfaceBuilder,
                interfaceClass = interfaceClass,
                clientBuilder = clientBuilder,
                functionName = functionName,
                operationParams = operationParams,
                requestBodyCtx = requestBodyCtx,
            )
        }
    }

    /**
     * The method of an operation without its own Ktor function (`TRACE`, `QUERY` and the additional ones of OpenAPI 3.2): the generic
     * one is called. The case of the additional ones is the one to send.
     */
    private val OperationSpec.customMethod: String? get() = if (method in KTOR_METHODS) null else httpMethod

    private val OperationSpec.httpMethod: String get() = if (method in PATH_ITEM_METHODS) method.uppercase() else method

    private fun OperationSpec.successContentTypes(): List<String> =
        responses
            .filter { it.isSuccess }
            .flatMap { it.contentTypes }
            .distinct()

    /** The media type of the JSON sequence in which the body can be sent: its own, else its first such representation. */
    private fun RequestBodySpec.jsonSequenceMediaType(): String? =
        if (isJsonSequence) contentTypes.first() else representations.firstOrNull { it.isJsonSequence }?.mediaType

    private fun OperationSpec.hasStreamableSuccessBody(): Boolean = responses.any { it.isSuccess && it.isStreamable }

    private fun requestBodyContext(
        requestBody: RequestBodySpec?,
        interfaceClass: ClassName,
        operationInfo: OperationSpec,
    ): RequestBodyContext {
        val requestContentTypes = requestBody?.contentTypes
        return RequestBodyContext(
            requestBody = requestBody,
            contentTypeEnum = requestContentTypeClass(interfaceClass, operationInfo),
            hasJsonContentType = requestContentTypes?.any { it.equals("application/json", ignoreCase = true) } == true,
            hasYamlContentType =
                requestContentTypes?.any {
                    it.equals("application/yaml", ignoreCase = true) || it.equals("application/x-yaml", ignoreCase = true)
                } == true,
        )
    }

    /**
     * Builds the streaming variant of an operation with a binary or JSON sequence success body:
     * `<operation>Streaming(..., block)` reads that body as a `ByteReadChannel` or as a `Flow` of its items,
     * which are only valid inside `block` (Ktor `prepare<Method>(...).execute { }`).
     */
    private fun buildStreamingOperation(
        operationInfo: OperationSpec,
        interfaceBuilder: TypeSpec.Builder,
        interfaceClass: ClassName,
        clientBuilder: TypeSpec.Builder,
        functionName: String,
        operationParams: OperationParameters,
        requestBodyCtx: RequestBodyContext,
    ) {
        val streamingBaseName = operationInfo.name + STREAMING_SUFFIX
        val responseSealedClass = interfaceClass.nestedClass("${streamingBaseName}Response")
        val responseEntries =
            responseBuilder.buildResponseTypes(
                operationInfo.responses,
                interfaceBuilder,
                streamingBaseName,
                responseSealedClass,
                modelPackage,
                modelPackageOverrides,
                streaming = true,
            )
        val resultType = TypeVariableName("T")
        val blockType =
            LambdaTypeName
                .get(parameters = arrayOf(responseSealedClass), returnType = resultType)
                .copy(suspending = true)
        val funBuilder =
            declareOperation(interfaceBuilder, interfaceClass, operationInfo, functionName + STREAMING_SUFFIX, operationParams) {
                addTypeVariable(resultType)
                addParameter(ParameterSpec.builder("block", blockType).build())
                returns(resultType)
            }
        val prepareMember =
            MemberName(KTOR_REQUEST, "prepare" + if (operationInfo.customMethod != null) "Request" else operationInfo.method.capitalize())
        funBuilder.addCode(
            buildStreamingFunctionBody(
                prepareMember = prepareMember,
                operationParams = operationParams,
                requestBodyCtx = requestBodyCtx,
                responseCtx =
                    ResponseBuildContext(
                        sealedClass = responseSealedClass,
                        entries = responseEntries,
                        baseName = streamingBaseName,
                        acceptContentTypes = operationInfo.successContentTypes(),
                    ),
            ),
        )
        clientBuilder.addFunction(funBuilder.build())
    }

    private fun buildFormBodyDefinition(
        requestBody: RequestBodySpec,
        responseBaseName: String,
        interfaceBuilder: TypeSpec.Builder,
    ) {
        val typeName = "${responseBaseName}Form"
        val fileClassName = ClassName("", "${typeName}File")
        val fields = requestBody.formFields

        val fileTypeSpec =
            if (fields.any { it.isBinary }) {
                buildFormFileType(fileClassName)
            } else {
                null
            }

        val typeSpec =
            TypeSpec
                .classBuilder(typeName)
                .addModifiers(KModifier.DATA)
                .primaryConstructor(
                    FunSpec
                        .constructorBuilder()
                        .apply {
                            fields.forEach { (val type, val parameterName, val isOptional) ->
                                val fieldTypeName = type.toTypeName(modelPackage, modelPackageOverrides, stringFormatTypes)
                                addParameter(
                                    ParameterSpec
                                        .builder(parameterName, fieldTypeName)
                                        .apply {
                                            if (isOptional) defaultValue("null")
                                        }.build(),
                                )
                            }
                        }.build(),
                ).apply {
                    fields.forEach { (val type, val parameterName) ->
                        val fieldTypeName = type.toTypeName(modelPackage, modelPackageOverrides, stringFormatTypes)
                        addProperty(
                            PropertySpec
                                .builder(parameterName, fieldTypeName)
                                .initializer(parameterName)
                                .build(),
                        )
                    }
                }.build()

        interfaceBuilder.addType(typeSpec)
        fileTypeSpec?.let { interfaceBuilder.addType(it) }
    }

    private fun buildFormFileType(fileClassName: ClassName): TypeSpec =
        TypeSpec
            .classBuilder(fileClassName.simpleName)
            .addModifiers(KModifier.DATA)
            .primaryConstructor(
                FunSpec
                    .constructorBuilder()
                    .addParameter("bytes", BYTE_ARRAY)
                    .addParameter("contentType", contentTypeClass)
                    .addParameter(
                        ParameterSpec
                            .builder("filename", STRING)
                            .defaultValue("%S", "upload")
                            .build(),
                    ).build(),
            ).addProperty(
                PropertySpec
                    .builder("bytes", BYTE_ARRAY)
                    .initializer("bytes")
                    .build(),
            ).addProperty(
                PropertySpec
                    .builder("contentType", contentTypeClass)
                    .initializer("contentType")
                    .build(),
            ).addProperty(
                PropertySpec
                    .builder("filename", STRING)
                    .initializer("filename")
                    .build(),
            ).build()

    /** The enum of the media types of the request body, null when it can be sent in only one. */
    private fun requestContentTypeClass(
        interfaceClass: ClassName,
        operationInfo: OperationSpec,
    ): ClassName? =
        operationInfo.requestBody
            ?.takeIf { it.representations.size > 1 }
            ?.let { interfaceClass.nestedClass("${operationInfo.name}RequestContentType") }

    /** `enum class <Operation>RequestContentType(val mediaType: String)`, one constant per representation of the body. */
    private fun buildRequestContentTypeEnum(
        enumClass: ClassName,
        requestBody: RequestBodySpec,
    ): TypeSpec =
        TypeSpec
            .enumBuilder(enumClass)
            .primaryConstructor(FunSpec.constructorBuilder().addParameter(MEDIA_TYPE_PROPERTY, STRING).build())
            .addProperty(PropertySpec.builder(MEDIA_TYPE_PROPERTY, STRING).initializer(MEDIA_TYPE_PROPERTY).build())
            .apply {
                requestBody.representations.forEach { representation ->
                    addEnumConstant(
                        mediaTypeConstantName(representation.mediaType),
                        TypeSpec.anonymousClassBuilder().addSuperclassConstructorParameter("%S", representation.mediaType).build(),
                    )
                }
            }.build()

    /** Adds the request body parameter and, when the body can be sent in several media types, `requestContentType`. */
    private fun addRequestBodyParameters(
        builder: FunSpec.Builder,
        operationInfo: OperationSpec,
        interfaceClass: ClassName,
        withDefaults: Boolean,
        flowRequestBody: Boolean,
    ) {
        (val type, val parameterName, val isRequired, val representations) = operationInfo.requestBody ?: return
        val requestTypeName = type.toTypeName(modelPackage, modelPackageOverrides, stringFormatTypes, interfaceClass)
        val flowItemType = (type as? DomainTypeSpec.ListTypeSpec)?.element?.takeIf { flowRequestBody }
        if (flowItemType != null) {
            val itemTypeName = flowItemType.toTypeName(modelPackage, modelPackageOverrides, stringFormatTypes, interfaceClass)
            builder.addParameter(parameterName, flowClass.parameterizedBy(itemTypeName))
            return
        }
        if (isRequired) {
            builder.addParameter(parameterName, requestTypeName)
        } else {
            builder.addParameter(
                ParameterSpec
                    .builder(parameterName, requestTypeName.copy(nullable = true))
                    .apply { if (withDefaults) defaultValue("null") }
                    .build(),
            )
        }
        requestContentTypeClass(interfaceClass, operationInfo)?.let { enumClass ->
            val default = mediaTypeConstantName(representations.first().mediaType)
            builder.addParameter(
                ParameterSpec
                    .builder(REQUEST_CONTENT_TYPE, enumClass)
                    .apply { if (withDefaults) defaultValue("%T.%N", enumClass, default) }
                    .build(),
            )
        }
    }

    /**
     * Adds the abstract declaration of the operation to the client interface, with the KDoc and the default values,
     * and returns the builder of its override, whose parameters have no default values.
     */
    private fun declareOperation(
        interfaceBuilder: TypeSpec.Builder,
        interfaceClass: ClassName,
        operationInfo: OperationSpec,
        functionName: String,
        params: OperationParameters,
        overload: OperationOverload = OperationOverload(),
        configure: FunSpec.Builder.() -> Unit,
    ): FunSpec.Builder {
        fun signature(withDefaults: Boolean): FunSpec.Builder =
            FunSpec
                .builder(functionName)
                .addModifiers(KModifier.SUSPEND)
                .apply {
                    addRequestBodyParameters(this, operationInfo, interfaceClass, withDefaults, overload.flowRequestBody)
                    addParameters(this, params.pathParameters, withDefaults, interfaceClass)
                    addParameters(this, params.queryParameters, withDefaults, interfaceClass)
                    addParameters(this, params.headerParameters, withDefaults, interfaceClass)
                    addParameters(this, params.cookieParameters, withDefaults, interfaceClass)
                    configure()
                }

        interfaceBuilder.addFunction(
            signature(withDefaults = true)
                .addModifiers(KModifier.ABSTRACT)
                .apply {
                    operationInfo.summary?.let { addKdoc("%L\n", it) }
                    overload.kdoc?.let { addKdoc(it) }
                }.build(),
        )
        return signature(withDefaults = false).addModifiers(KModifier.OVERRIDE)
    }

    private fun buildSseOperation(
        operationInfo: OperationSpec,
        interfaceBuilder: TypeSpec.Builder,
        interfaceClass: ClassName,
        clientBuilder: TypeSpec.Builder,
        functionName: String,
        params: OperationParameters,
        requestBodyCtx: RequestBodyContext,
    ) {
        val blockType =
            LambdaTypeName
                .get(
                    receiver = clientSseSessionClass,
                    returnType = UNIT,
                ).copy(suspending = true)

        val funBuilder =
            declareOperation(interfaceBuilder, interfaceClass, operationInfo, functionName, params) {
                addParameter(ParameterSpec.builder("block", blockType).build())
            }

        funBuilder.addCode(buildSseFunctionBody(params, operationInfo.httpMethod, requestBodyCtx))

        clientBuilder.addFunction(funBuilder.build())

        if (operationInfo.sseEvents.isNotEmpty()) {
            buildTypedSseOperation(operationInfo, interfaceBuilder, interfaceClass, clientBuilder, functionName, params, requestBodyCtx)
        }
    }

    /**
     * Builds the overload of an SSE operation whose stream declares an `itemSchema`: it returns a cold `Flow` of the
     * events of the operation, decoded according to their `event` field.
     */
    private fun buildTypedSseOperation(
        operationInfo: OperationSpec,
        interfaceBuilder: TypeSpec.Builder,
        interfaceClass: ClassName,
        clientBuilder: TypeSpec.Builder,
        functionName: String,
        params: OperationParameters,
        requestBodyCtx: RequestBodyContext,
    ) {
        val eventTypes =
            SseEventTypes(operationInfo, interfaceClass.nestedClass("${operationInfo.name}Event")) {
                it.toTypeName(modelPackage, modelPackageOverrides, stringFormatTypes, interfaceClass)
            }
        interfaceBuilder.addType(eventTypes.buildTypes())
        val funBuilder =
            declareOperation(
                interfaceBuilder,
                interfaceClass,
                operationInfo,
                functionName,
                params,
                OperationOverload(kdoc = TYPED_SSE_KDOC),
            ) {
                modifiers.remove(KModifier.SUSPEND)
                returns(flowClass.parameterizedBy(eventTypes.eventClass))
            }
        val body = CodeBlock.builder().beginControlFlow("return %M", channelFlowMember)
        beginSseCall(body, params, operationInfo.httpMethod, requestBodyCtx)
        body
            .beginControlFlow("incoming.collect { %N ->", SERVER_SENT_EVENT)
            .addStatement("send(%L)", eventTypes.decoding())
            .endControlFlow()
            .endControlFlow()
            .endControlFlow()
        clientBuilder.addFunction(funBuilder.addCode(body.build()).build())
    }

    private fun buildSseFunctionBody(
        params: OperationParameters,
        method: String,
        requestBodyCtx: RequestBodyContext,
    ): CodeBlock {
        val builder = CodeBlock.builder()
        builder.beginControlFlow("try")
        beginSseCall(builder, params, method, requestBodyCtx)
        builder.addStatement("block()")
        builder.endControlFlow()
        builder.endControlFlow()
        addCancellationRethrow(builder)
        builder.beginControlFlow(CATCH_EXCEPTION, exceptionClass)
        addExceptionLogging(builder)
        builder.endControlFlow()
        return builder.build()
    }

    /**
     * Opens `configuration.client.sse(...) {`, with the method, the parameters and the body of the operation (Ktor sends
     * a `GET` otherwise): the caller closes the block.
     */
    private fun beginSseCall(
        builder: CodeBlock.Builder,
        params: OperationParameters,
        method: String,
        requestBodyCtx: RequestBodyContext,
    ) {
        val trimmedPath = params.trimmedPath
        val isGet = method.equals("get", ignoreCase = true)
        val hasRequestConfig =
            !isGet ||
                params.authentication != null ||
                requestBodyCtx.requestBody != null ||
                params.headerParameters.isNotEmpty() ||
                params.queryParameters.isNotEmpty() ||
                params.cookieParameters.isNotEmpty()
        if (hasRequestConfig) {
            builder.beginControlFlow(
                "configuration.client.%M(urlString = %L, request = {",
                sseMember,
                trimmedPath,
            )
            if (!isGet) builder.addStatement("this.method = %T.parse(%S)", httpMethodClass, method)
            addRegularHeaderParams(builder, params.headerParameters)
            addCookieParams(builder, params.cookieParameters)
            addQueryParams(builder, params.queryParameters)
            params.authentication?.let(builder::add)
            addRequestBodyCode(builder, requestBodyCtx)
            builder.endControlFlow()
            builder.beginControlFlow(")")
        } else {
            builder.beginControlFlow(
                "configuration.client.%M(urlString = %L)",
                sseMember,
                trimmedPath,
            )
        }
    }

    /**
     * Rethrows [kotlin.coroutines.cancellation.CancellationException] so that coroutine cancellation
     * is not swallowed by the generic exception handler.
     */
    private fun addCancellationRethrow(builder: CodeBlock.Builder) {
        builder.beginControlFlow("catch(e: %T)", cancellationExceptionClass)
        builder.addStatement("throw e")
        builder.endControlFlow()
    }

    private fun addQueryParams(
        builder: CodeBlock.Builder,
        queryParameters: List<OperationParameterSpec>,
    ) {
        if (queryParameters.isEmpty()) return
        builder.beginControlFlow("url")
        queryParameters.forEach { param ->
            addIfNotNull(builder, param) { builder.add(queryStatement(param)) }
        }
        builder.endControlFlow()
    }

    private fun queryStatement(param: OperationParameterSpec): CodeBlock {
        val name = param.originalName
        return when {
            param.isJson -> {
                CodeBlock.of(APPEND_PARAMETER, name, param.jsonCode())
            }

            param.isObject -> {
                when {
                    param.style == ParameterStyleSpec.DEEP_OBJECT -> {
                        CodeBlock.of("parameters.$APPEND_DEEP_OBJECT(%S, %L)\n", name, param.jsonElementCode())
                    }

                    param.style == ParameterStyleSpec.FORM && param.explode -> {
                        CodeBlock.of("parameters.$APPEND_EXPLODED_OBJECT(%L)\n", param.jsonObjectCode())
                    }

                    else -> {
                        CodeBlock.of(APPEND_PARAMETER, name, param.delimitedObjectCode(param.style.delimiter()))
                    }
                }
            }

            param.isJsonValue -> {
                when {
                    param.style == ParameterStyleSpec.DEEP_OBJECT -> {
                        CodeBlock.of("parameters.$APPEND_DEEP_OBJECT(%S, %L)\n", name, param.jsonElementCode())
                    }

                    param.style == ParameterStyleSpec.FORM && param.explode -> {
                        CodeBlock.of("parameters.appendAll(%S, %L.$TO_PARAMETER_VALUES())\n", name, param.jsonElementCode())
                    }

                    else -> {
                        CodeBlock.of(APPEND_PARAMETER, name, param.jsonTextCode(param.style.delimiter()))
                    }
                }
            }

            param.isArray && param.style == ParameterStyleSpec.DEEP_OBJECT -> {
                CodeBlock.of("parameters.appendAll(%S, %N%L)\n", "$name[]", param.camelCaseName, param.elementMapping())
            }

            param.isArray && param.style == ParameterStyleSpec.FORM && param.explode -> {
                CodeBlock.of("parameters.appendAll(%S, %N%L)\n", name, param.camelCaseName, param.elementMapping())
            }

            param.isArray -> {
                CodeBlock.of(APPEND_PARAMETER, name, param.joinedArrayCode(param.style.delimiter()))
            }

            else -> {
                CodeBlock.of("parameters.append(%S, %N${param.toStringSuffix(stringFormatTypes)})\n", name, param.camelCaseName)
            }
        }
    }

    private fun addCookieParams(
        builder: CodeBlock.Builder,
        cookieParameters: List<OperationParameterSpec>,
    ) {
        cookieParameters.forEach { param ->
            val value =
                when {
                    param.isJson -> param.jsonCode()
                    param.isObject -> param.delimitedObjectCode(",")
                    param.isJsonValue -> param.jsonTextCode(",")
                    param.isArray -> param.joinedArrayCode(",")
                    else -> CodeBlock.of("%N${param.toStringSuffix(stringFormatTypes)}", param.camelCaseName)
                }
            addIfNotNull(builder, param) {
                builder.addStatement("%M(%S, %L)", cookieMember, param.originalName, value)
            }
        }
    }

    private fun addIfNotNull(
        builder: CodeBlock.Builder,
        param: OperationParameterSpec,
        addCode: () -> Unit,
    ) {
        if (param.isOptional) {
            builder.beginControlFlow(IF_NOT_NULL, param.camelCaseName)
            addCode()
            builder.endControlFlow()
        } else {
            addCode()
        }
    }

    /** Mapping appended to an array parameter to get strings, e.g. `.map { it.serialName() }`. */
    private fun OperationParameterSpec.elementMapping(): String {
        val element =
            when (val arrayType = type) {
                is DomainTypeSpec.ListTypeSpec -> arrayType.element
                is DomainTypeSpec.SetTypeSpec -> arrayType.element
                else -> return ""
            }
        val formatType = element.stringFormatType(stringFormatTypes)
        return when {
            isEnumArray -> ".map { it.serialName() }"
            formatType != null -> ".map { value -> value${formatType.formatSuffix} }"
            element.isString -> ""
            else -> ".map { it.toString() }"
        }
    }

    private fun OperationParameterSpec.joinedArrayCode(delimiter: String): CodeBlock =
        CodeBlock.of("%N.joinToString(%S)${joinTransform(stringFormatTypes)}", camelCaseName, delimiter)

    private fun OperationParameterSpec.jsonElementCode(): CodeBlock =
        CodeBlock.of("configuration.json.%M(%N)", encodeToJsonElementMember, camelCaseName)

    /** The JSON text of the value. A string format is first converted to the string sent by its module. */
    private fun OperationParameterSpec.jsonCode(): CodeBlock {
        val suffix = if (type.stringFormatType(stringFormatTypes) == null) "" else toStringSuffix(stringFormatTypes)
        return CodeBlock.of("configuration.json.encodeToString(%N$suffix)", camelCaseName)
    }

    /** The text of any JSON value, without the quotes of a string. The items of an array are joined. */
    private fun OperationParameterSpec.jsonTextCode(delimiter: String): CodeBlock =
        CodeBlock.of("%L.$TO_PARAMETER_VALUES().joinToString(%S)", jsonElementCode(), delimiter)

    private fun OperationParameterSpec.jsonObjectCode(): CodeBlock = CodeBlock.of("%L.%M", jsonElementCode(), jsonObjectMember)

    private fun OperationParameterSpec.delimitedObjectCode(
        separator: String,
        keyValueSeparator: String = separator,
    ): CodeBlock =
        if (keyValueSeparator == separator) {
            CodeBlock.of("%L.$TO_DELIMITED_STRING(%S)", jsonObjectCode(), separator)
        } else {
            CodeBlock.of("%L.$TO_DELIMITED_STRING(%S, %S)", jsonObjectCode(), separator, keyValueSeparator)
        }

    private fun addParameters(
        funBuilder: FunSpec.Builder,
        parameters: List<OperationParameterSpec>,
        withDefaults: Boolean,
        interfaceClass: ClassName,
    ) {
        parameters.forEach { param ->
            val paramTypeName = param.type.toTypeName(modelPackage, modelPackageOverrides, stringFormatTypes, interfaceClass)
            val builder = ParameterSpec.builder(param.camelCaseName, paramTypeName)
            when {
                !withDefaults -> {
                    // Overrides cannot redeclare default values: they are inherited from the interface.
                }

                param.constDefaultName != null -> {
                    builder.defaultValue(
                        "%T.%L",
                        clientConfigurationClass,
                        param.constDefaultName,
                    )
                }

                param.defaultValue != null -> {
                    param.defaultValue?.let { builder.defaultValue(it.toCodeBlock(param.type.stringFormatType(stringFormatTypes))) }
                }

                param.isOptional -> {
                    builder.defaultValue("null")
                }
            }
            funBuilder.addParameter(builder.build())
        }
    }

    private fun buildPathExpression(
        path: String,
        pathParameters: List<OperationParameterSpec>,
    ): CodeBlock {
        val relativePath = path.trimStart('/')
        val builder = CodeBlock.builder().add("%S", relativePath)
        pathParameters.forEach { param ->
            // A variable at the start of the path, or next to other characters, does not follow a slash.
            val variable = "{${param.originalName}}"
            val prefix = if ("/$variable" in relativePath) "/" else ""
            val suffix = param.toStringSuffix(stringFormatTypes)
            val text =
                when {
                    param.isJson -> param.jsonCode()
                    param.isObject -> param.delimitedObjectCode(",", if (param.explode) "=" else ",")
                    param.isJsonValue -> param.jsonTextCode(",")
                    else -> null
                }
            val value =
                if (text == null) {
                    CodeBlock.of("%L", "\"$prefix\${${CodeBlock.of("%N", param.camelCaseName)}$suffix.encodeURLPathPart()}\"")
                } else {
                    CodeBlock.of("%S + %L.encodeURLPathPart()", prefix, text)
                }
            builder.add(".replace(%S, ", "$prefix$variable")
            if (param.isOptional) {
                builder.add("if(%N == null) \"\" else %L", param.camelCaseName, value)
            } else {
                builder.add("%L", value)
            }
            builder.add(")")
        }
        return builder.build()
    }

    private fun buildFunctionBody(
        methodMember: MemberName,
        operationParams: OperationParameters,
        requestBodyCtx: RequestBodyContext,
        responseCtx: ResponseBuildContext,
    ): CodeBlock {
        val builder = CodeBlock.builder()
        builder.addStatement("var %N: %T? = null", RECEIVED_RESPONSE, httpResponseClass)
        builder.beginControlFlow("try")
        builder.beginControlFlow("val response = configuration.client.%M(%L)", methodMember, operationParams.trimmedPath)
        addRequestConfiguration(builder, operationParams, requestBodyCtx, responseCtx.acceptContentTypes)
        builder.endControlFlow()
        builder.addStatement("%N = response", RECEIVED_RESPONSE)
        builder.beginControlFlow("return when (response.status.value)")
        addResponseCases(builder, responseCtx)
        builder.endControlFlow()
        builder.endControlFlow()
        addCancellationRethrow(builder)
        builder.beginControlFlow(CATCH_EXCEPTION, exceptionClass)
        addExceptionLogging(builder)
        builder.add("return ")
        addFailedCall(builder, responseCtx, CodeBlock.of("%N?.let { %N(it) }", RECEIVED_RESPONSE, RAW_BODY_TEXT))
        builder.add("\n")
        builder.endControlFlow()
        return builder.build()
    }

    /**
     * Body of the streaming variant: the response is built inside `execute`, then passed to `block`.
     * An exception thrown before `block` is invoked is logged and reported as an unknown failure;
     * once `block` is invoked, exceptions are propagated, so that `block` is never invoked twice.
     */
    private fun buildStreamingFunctionBody(
        prepareMember: MemberName,
        operationParams: OperationParameters,
        requestBodyCtx: RequestBodyContext,
        responseCtx: ResponseBuildContext,
    ): CodeBlock {
        val builder = CodeBlock.builder()
        builder.addStatement("var %N: %T? = null", RECEIVED_RESPONSE, httpResponseClass)
        builder.addStatement("var %N = false", BLOCK_INVOKED)
        builder.beginControlFlow("try")
        builder.beginControlFlow("return configuration.client.%M(%L)", prepareMember, operationParams.trimmedPath)
        addRequestConfiguration(builder, operationParams, requestBodyCtx, responseCtx.acceptContentTypes)
        builder.unindent()
        builder.add("}.execute { response ->\n")
        builder.indent()
        builder.addStatement("%N = response", RECEIVED_RESPONSE)
        builder.beginControlFlow("val result: %T = when (response.status.value)", responseCtx.sealedClass)
        addResponseCases(builder, responseCtx, streaming = true)
        builder.endControlFlow()
        builder.addStatement("%N = true", BLOCK_INVOKED)
        builder.addStatement("block(result)")
        builder.endControlFlow()
        builder.endControlFlow()
        addCancellationRethrow(builder)
        builder.beginControlFlow(CATCH_EXCEPTION, exceptionClass)
        builder.addStatement("if (%N) throw e", BLOCK_INVOKED)
        addExceptionLogging(builder)
        builder.add("return block(")
        // The body cannot be read any more: the response is released when `execute` returns.
        addFailedCall(builder, responseCtx, CodeBlock.of("null"))
        builder.add(")\n")
        builder.endControlFlow()
        return builder.build()
    }

    /** The unknown failure of a call stopped by the exception `e`: it has a status only when a response was received. */
    private fun addFailedCall(
        builder: CodeBlock.Builder,
        responseCtx: ResponseBuildContext,
        rawBody: CodeBlock,
    ) {
        builder.add("%T(\n", responseCtx.unknownFailureClass).indent()
        builder.add("statusCode = %N?.status?.value,\n", RECEIVED_RESPONSE)
        builder.add("headers = %N?.headers ?: %T.Empty,\n", RECEIVED_RESPONSE, headersClass)
        builder.add("rawBody = %L,\n", rawBody)
        builder.add("cause = e,\n")
        builder.unindent().add(")")
    }

    private fun addExceptionLogging(builder: CodeBlock.Builder) {
        builder.addStatement("configuration.exceptionLogger(e)")
    }

    private fun addRequestConfiguration(
        builder: CodeBlock.Builder,
        operationParams: OperationParameters,
        requestBodyCtx: RequestBodyContext,
        acceptContentTypes: List<String>,
    ) {
        // `this`, since the operation can have a parameter named `method`.
        operationParams.customMethod?.let { builder.addStatement("this.method = %T.parse(%S)", httpMethodClass, it) }
        acceptContentTypes.forEach { contentType ->
            builder.addStatement(CALL_WITH_MEDIA_TYPE, acceptMember, contentTypeClass, contentType)
        }
        addRegularHeaderParams(builder, operationParams.headerParameters)
        addCookieParams(builder, operationParams.cookieParameters)
        addQueryParams(builder, operationParams.queryParameters)
        // after the parameters, so that an Authorization header parameter is not sent twice
        operationParams.authentication?.let(builder::add)
        addRequestBodyCode(builder, requestBodyCtx)
    }

    private fun addRegularHeaderParams(
        builder: CodeBlock.Builder,
        headerParameters: List<OperationParameterSpec>,
    ) {
        headerParameters.forEach { param ->
            val value =
                when {
                    param.isJson -> param.jsonCode()

                    param.isObject -> param.delimitedObjectCode(",", if (param.explode) "=" else ",")

                    param.isJsonValue -> param.jsonTextCode(",")

                    param.isArray -> param.joinedArrayCode(",")

                    param.isEnum -> CodeBlock.of("%N.serialName()", param.camelCaseName)

                    param.type.stringFormatType(
                        stringFormatTypes,
                    ) != null -> CodeBlock.of("%N${param.toStringSuffix(stringFormatTypes)}", param.camelCaseName)

                    else -> CodeBlock.of("%N", param.camelCaseName)
                }
            addIfNotNull(builder, param) {
                builder.addStatement("$ALIAS_HEADER(%S, %L)", param.originalName, value)
            }
        }
    }

    private fun addRequestBodyCode(
        builder: CodeBlock.Builder,
        requestBodyCtx: RequestBodyContext,
    ) {
        val requestBody = requestBodyCtx.requestBody ?: return
        if (requestBodyCtx.flowMediaType != null) {
            addJsonSequenceFlowBody(builder, requestBody, requestBodyCtx.flowMediaType)
            return
        }
        if (!requestBody.isRequired) builder.beginControlFlow(IF_NOT_NULL, requestBody.parameterName)
        when {
            requestBody.isMultipartFormData -> {
                builder.add(
                    CodeBlock
                        .builder()
                        .add("%M(%T(%M {\n", setBodyMember, multiPartFormDataContentClass, formDataMember)
                        .add(buildMultipartFormData(requestBody))
                        .add("}))\n")
                        .build(),
                )
            }

            requestBody.isUrlEncodedForm -> {
                builder.add(
                    CodeBlock
                        .builder()
                        .add("%M(%T(%T.build {\n", setBodyMember, formDataContentClass, parametersClass)
                        .add(buildUrlEncodedFormData(requestBody))
                        .add("}))\n")
                        .build(),
                )
            }

            requestBodyCtx.contentTypeEnum != null -> {
                addRepresentationsBody(builder, requestBody, requestBodyCtx.contentTypeEnum)
            }

            requestBody.isJsonSequence -> {
                addJsonSequenceBody(builder, requestBody, requestBody.contentTypes.first())
            }

            else -> {
                addValueBody(builder, requestBody)
                when {
                    requestBodyCtx.hasJsonContentType -> {
                        builder.addStatement("%M(%T.Application.Json)", contentTypeMember, contentTypeClass)
                    }

                    requestBodyCtx.hasYamlContentType -> {
                        builder.addStatement(
                            "%M(%T(%S, %S))",
                            contentTypeMember,
                            contentTypeClass,
                            "application",
                            "yaml",
                        )
                    }

                    else -> {
                        addOtherContentType(builder, requestBody)
                    }
                }
            }
        }
        if (!requestBody.isRequired) builder.endControlFlow()
    }

    /** Sends the parameter as is, encoded by Ktor, except for a JSON string that Ktor would send without quotes. */
    private fun addValueBody(
        builder: CodeBlock.Builder,
        requestBody: RequestBodySpec,
    ) {
        val value = if (requestBody.isJsonString(stringFormatTypes)) "configuration.json.encodeToString(%N)" else "%N"
        builder.addStatement("%M($value)", setBodyMember, requestBody.parameterName)
    }

    /** The media type of a raw body, or of a JSON one declared as `application/<name>+json` or with any media type. */
    private fun addOtherContentType(
        builder: CodeBlock.Builder,
        requestBody: RequestBodySpec,
    ) {
        val contentTypes = requestBody.contentTypes
        val contentType = contentTypes.firstOrNull { it.endsWith("+json") } ?: contentTypes.firstOrNull { '*' !in it }
        if (contentType != null) {
            builder.addStatement(CALL_WITH_MEDIA_TYPE, contentTypeMember, contentTypeClass, contentType)
        } else if (contentTypes.isNotEmpty()) {
            builder.addStatement("%M(%T.Application.Json)", contentTypeMember, contentTypeClass)
        }
    }

    /** Sends the body in the media type chosen with the `requestContentType` parameter. */
    private fun addRepresentationsBody(
        builder: CodeBlock.Builder,
        requestBody: RequestBodySpec,
        contentTypeEnum: ClassName,
    ) {
        builder.beginControlFlow("when (%N)", REQUEST_CONTENT_TYPE)
        requestBody.representations.forEach { (val mediaType, val isJsonSequence) ->
            builder.beginControlFlow("%T.%N ->", contentTypeEnum, mediaTypeConstantName(mediaType))
            if (isJsonSequence) {
                addJsonSequenceBody(builder, requestBody, mediaType)
            } else {
                addValueBody(builder, requestBody)
                builder.addStatement(CALL_WITH_MEDIA_TYPE, contentTypeMember, contentTypeClass, mediaType)
            }
            builder.endControlFlow()
        }
        builder.endControlFlow()
    }

    /** Writes each item of the flow as one record of the JSON sequence as soon as it is emitted, flushing after it. */
    private fun addJsonSequenceFlowBody(
        builder: CodeBlock.Builder,
        requestBody: RequestBodySpec,
        mediaType: String,
    ) {
        builder.beginControlFlow("%M(%T(body = {", setBodyMember, channelWriterContentClass)
        builder.beginControlFlow("%N.collect { item ->", requestBody.parameterName)
        builder.addStatement("%M(%L)", writeStringUtf8Member, jsonSequenceRecord(mediaType))
        builder.addStatement("flush()")
        builder.endControlFlow()
        builder.unindent()
        builder.add("}, contentType = %T.parse(%S)))\n", contentTypeClass, mediaType)
    }

    /** The text of one record of the JSON sequence for `item`: a line, preceded by RS for `json-seq`. */
    private fun jsonSequenceRecord(mediaType: String): CodeBlock =
        // The line feed is written as is: KotlinPoet would render it with %S as a multiline raw string.
        if (mediaType.isJsonTextSequenceMediaType()) {
            CodeBlock.of("%S + configuration.json.encodeToString(item) + \"\\n\"", JSON_SEQUENCE_RECORD_SEPARATOR)
        } else {
            CodeBlock.of("configuration.json.encodeToString(item) + \"\\n\"")
        }

    /** Sends each item of the list as one record of the JSON sequence: a line, preceded by RS for `json-seq`. */
    private fun addJsonSequenceBody(
        builder: CodeBlock.Builder,
        requestBody: RequestBodySpec,
        mediaType: String,
    ) {
        val record = jsonSequenceRecord(mediaType)
        builder.addStatement(
            "%M(%T(%N.joinToString(separator = %S) { item -> %L }, %T.parse(%S)))",
            setBodyMember,
            textContentClass,
            requestBody.parameterName,
            "",
            record,
            contentTypeClass,
            mediaType,
        )
    }

    private fun addResponseCases(
        builder: CodeBlock.Builder,
        responseCtx: ResponseBuildContext,
        streaming: Boolean = false,
    ) {
        val rawBody =
            if (streaming) {
                CodeBlock.of("%N(response, %LL)", RAW_BODY_TEXT, STREAMING_RAW_BODY_LIMIT)
            } else {
                CodeBlock.of("%N(response)", RAW_BODY_TEXT)
            }
        // By precedence: explicit codes, then ranges, then `default`.
        val entries = responseCtx.entries
        entries.filter { it.statusCodes.isNotEmpty() }.forEach { addResponseCase(builder, it.statusCodes.joinToString(), it) }
        entries.forEach { entry -> entry.statusRanges.forEach { addResponseCase(builder, "in ${it}00..${it}99", entry) } }
        val default = entries.firstOrNull { it.isDefault }
        if (default?.isSuccess == true) {
            addResponseCase(builder, "in 200..299", default)
        }
        if (default != null && !default.isSuccess) {
            // An undeclared 2xx (success) or 3xx (redirection, often without body) code is not decoded with the
            // `default` schema: it gives the unknown failure, which keeps its status code.
            UNKNOWN_RANGES_WITH_DEFAULT
                .filter { range -> entries.none { range in it.statusRanges } }
                .forEach { range ->
                    builder.addStatement(
                        "in %L00..%L99 -> $UNKNOWN_FAILURE",
                        range,
                        range,
                        responseCtx.unknownFailureClass,
                        rawBody,
                    )
                }
            addResponseCase(builder, "else", default)
        } else {
            builder.addStatement("else -> $UNKNOWN_FAILURE", responseCtx.unknownFailureClass, rawBody)
        }
    }

    private fun addResponseCase(
        builder: CodeBlock.Builder,
        condition: String,
        entry: RenderedResponseEntry,
    ) {
        val jsonSequenceItemTypeName = entry.jsonSequenceItemTypeName
        when {
            entry.bodyTypeName == null -> {
                builder.addStatement("%L -> %T(response.headers)", condition, entry.className)
            }

            jsonSequenceItemTypeName != null -> {
                builder.addStatement(
                    "%L -> %T(%N<%T>(response.%M())%L, response.headers)",
                    condition,
                    entry.className,
                    if (entry.isJsonTextSequence) DECODE_JSON_TEXT_SEQUENCE else DECODE_JSON_SEQUENCE,
                    jsonSequenceItemTypeName,
                    bodyAsChannelMember,
                    if (entry.isStreamedBody) CodeBlock.of("") else CodeBlock.of(".%M()", flowToListMember),
                )
            }

            entry.isJsonString -> {
                builder.addStatement(
                    "%L -> %T(%N<%T>(response), response.headers)",
                    condition,
                    entry.className,
                    DECODE_JSON_STRING,
                    entry.bodyTypeName,
                )
            }

            entry.isStreamedBody -> {
                builder.addStatement("%L -> %T(response.%M(), response.headers)", condition, entry.className, bodyAsChannelMember)
            }

            else -> {
                builder.addStatement(
                    "%L -> %T(response.%M<%T>(), response.headers)",
                    condition,
                    entry.className,
                    bodyMember,
                    entry.bodyTypeName,
                )
            }
        }
    }

    private fun buildMultipartFormData(requestBody: RequestBodySpec): CodeBlock {
        val builder = CodeBlock.builder()
        requestBody.formFields.forEach { field ->
            val fieldAccess = "${requestBody.parameterName}.${field.parameterName}"
            if (field.isOptional) {
                builder.beginControlFlow("%L?.let { value ->", fieldAccess)
                appendFormPart(builder, field, "value")
                builder.endControlFlow()
            } else {
                appendFormPart(builder, field, fieldAccess)
            }
        }
        return builder.build()
    }

    private fun appendFormPart(
        builder: CodeBlock.Builder,
        field: FormFieldSpec,
        valueReference: String,
    ) {
        val isPlainString = field.type.isString && field.type.stringFormatType(stringFormatTypes) == null
        when {
            field.isBinary && field.itemType != null -> {
                builder.beginControlFlow("%L.forEach { item ->", valueReference)
                appendFilePart(builder, field, "item")
                builder.endControlFlow()
            }

            field.isBinary -> {
                appendFilePart(builder, field, valueReference)
            }

            isPlainString -> {
                appendFormValue(builder, field, valueReference, suffix = "")
            }

            field.isStructured -> {
                builder.addStatement("$APPEND_JSON(%S, %L)", field.originalName, jsonElementCode(valueReference))
            }

            else -> {
                appendFormField(builder, field, valueReference)
            }
        }
    }

    private fun appendFilePart(
        builder: CodeBlock.Builder,
        field: FormFieldSpec,
        valueReference: String,
    ) {
        builder
            .add("append(%S, %L.bytes, %T.build {\n", field.originalName, valueReference, headersClass)
            .indent()
            .addStatement("append(%T.ContentType, %L.contentType.toString())", httpHeadersClass, valueReference)
            .addStatement(
                "append(%T.ContentDisposition, %S + %L.filename.replace(%S, %S).replace(%S, %S) + %S)",
                httpHeadersClass,
                "form-data; name=\"${field.originalName}\"; filename=\"",
                valueReference,
                "\\",
                "\\\\",
                "\"",
                "\\\"",
                "\"",
            ).unindent()
            .add("})\n")
    }

    /** Sends a field that is not a file: one value per item for an array. */
    private fun appendFormField(
        builder: CodeBlock.Builder,
        field: FormFieldSpec,
        valueReference: String,
    ) {
        val itemType = field.itemType
        when {
            field.isStructured -> appendStructuredFormField(builder, field, valueReference)
            itemType != null -> appendArrayFormField(builder, field, itemType, valueReference)
            field.isEnum -> appendFormValue(builder, field, valueReference, ENUM_VALUE_SUFFIX)
            else -> appendFormValue(builder, field, valueReference, field.type.formatSuffix())
        }
    }

    private fun appendFormValue(
        builder: CodeBlock.Builder,
        field: FormFieldSpec,
        valueReference: String,
        suffix: String,
    ) {
        builder.addStatement("append(%S, %L%L)", field.originalName, valueReference, suffix)
    }

    /** Sends a value holding objects in a URL-encoded form, from its JSON form. */
    private fun appendStructuredFormField(
        builder: CodeBlock.Builder,
        field: FormFieldSpec,
        valueReference: String,
    ) {
        val name = field.originalName
        val json = jsonElementCode(valueReference)
        when (field.serializationHelper(isMultipart = false)) {
            ParameterSerializationHelper.DEEP_OBJECT -> {
                builder.addStatement("$APPEND_DEEP_OBJECT(%S, %L)", name, json)
            }

            ParameterSerializationHelper.EXPLODED_OBJECT -> {
                builder.addStatement("$APPEND_EXPLODED_OBJECT(%L.%M)", json, jsonObjectMember)
            }

            ParameterSerializationHelper.DELIMITED_OBJECT -> {
                val delimiter = (field.style ?: ParameterStyleSpec.FORM).delimiter()
                builder.addStatement("append(%S, %L.%M.$TO_DELIMITED_STRING(%S))", name, json, jsonObjectMember, delimiter)
            }

            else -> {
                builder.addStatement("appendAll(%S, %L.$TO_PARAMETER_VALUES())", name, json)
            }
        }
    }

    private fun jsonElementCode(valueReference: String): CodeBlock =
        CodeBlock.of("configuration.json.%M(%L)", encodeToJsonElementMember, valueReference)

    /**
     * Sends one value per item of an array, unless its style joins them. The value of an enum is the one of the specification, not the name of its
     * constant.
     */
    private fun appendArrayFormField(
        builder: CodeBlock.Builder,
        field: FormFieldSpec,
        itemType: DomainTypeSpec,
        valueReference: String,
    ) {
        val suffix =
            when {
                field.isEnum -> ENUM_VALUE_SUFFIX
                itemType.isString && itemType.stringFormatType(stringFormatTypes) == null -> ""
                else -> itemType.formatSuffix()
            }
        val nonNullItems = if (itemType.nullable) ".filterNotNull()" else ""
        val style = field.style
        if (style == null || style == ParameterStyleSpec.DEEP_OBJECT || field.explode) {
            val name = if (style == ParameterStyleSpec.DEEP_OBJECT) "${field.originalName}[]" else field.originalName
            builder.addStatement("%L%L.forEach { item -> append(%S, item%L) }", valueReference, nonNullItems, name, suffix)
        } else {
            val text = CodeBlock.of("%L%L.joinToString(%S)", valueReference, nonNullItems, style.delimiter())
            builder.addStatement("append(%S, %L%L)", field.originalName, text, if (suffix.isEmpty()) "" else " { item -> item$suffix }")
        }
    }

    /** Suffix formatting a value of this type, e.g. `.toString()`, or empty for a `String`. */
    private fun DomainTypeSpec.formatSuffix(): String =
        stringFormatType(stringFormatTypes)?.formatSuffix ?: if (isString) "" else StringFormatType.DEFAULT_FORMAT_SUFFIX

    private fun buildUrlEncodedFormData(requestBody: RequestBodySpec): CodeBlock {
        val builder = CodeBlock.builder()
        requestBody.formFields.forEach { field ->
            val fieldAccess = "${requestBody.parameterName}.${field.parameterName}"
            if (field.isOptional) {
                builder.beginControlFlow("%L?.let { value ->", fieldAccess)
                appendFormField(builder, field, "value")
                builder.endControlFlow()
            } else {
                appendFormField(builder, field, fieldAccess)
            }
        }
        return builder.build()
    }
}

/** The type of the items of an array field, null for another field. */
private val FormFieldSpec.itemType: DomainTypeSpec?
    get() =
        when (val fieldType = type) {
            is DomainTypeSpec.ListTypeSpec -> fieldType.element
            is DomainTypeSpec.SetTypeSpec -> fieldType.element
            else -> null
        }

/** Whether the value, or the items of the array, can hold objects: it is then sent from its JSON form. */
private val FormFieldSpec.isStructured: Boolean
    get() = !isBinary && !isEnum && !(itemType ?: type).isPrimitive

/** The runtime helper needed to serialize this field, if any. */
private fun FormFieldSpec.serializationHelper(isMultipart: Boolean): ParameterSerializationHelper? =
    when {
        !isStructured -> null
        isMultipart -> ParameterSerializationHelper.MULTIPART_JSON
        style == ParameterStyleSpec.DEEP_OBJECT -> ParameterSerializationHelper.DEEP_OBJECT
        !isObject || style == null -> ParameterSerializationHelper.PARAMETER_VALUES
        style == ParameterStyleSpec.FORM && explode -> ParameterSerializationHelper.EXPLODED_OBJECT
        else -> ParameterSerializationHelper.DELIMITED_OBJECT
    }

private val OperationParameterSpec.isArray: Boolean
    get() = type is DomainTypeSpec.ListTypeSpec || type is DomainTypeSpec.SetTypeSpec

/** Whether the value, or the items of the array, can have several types: the text is then the one of its JSON form. */
private val OperationParameterSpec.isJsonValue: Boolean
    get() {
        val valueType =
            when (val parameterType = type) {
                is DomainTypeSpec.ListTypeSpec -> parameterType.element
                is DomainTypeSpec.SetTypeSpec -> parameterType.element
                else -> parameterType
            }
        return !isObject && !isEnum && !isEnumArray && !valueType.isPrimitive
    }

/** Delimiter of unexploded query arrays and objects for this style. */
private fun ParameterStyleSpec.delimiter(): String =
    when (this) {
        ParameterStyleSpec.SPACE_DELIMITED -> " "
        ParameterStyleSpec.PIPE_DELIMITED -> "|"
        else -> ","
    }

/** The runtime helper needed to serialize this object parameter, if any. */
private fun OperationParameterSpec.serializationHelper(): ParameterSerializationHelper? =
    when {
        isJson -> null
        isJsonValue && isQuery && style == ParameterStyleSpec.DEEP_OBJECT -> ParameterSerializationHelper.DEEP_OBJECT
        isJsonValue -> ParameterSerializationHelper.PARAMETER_VALUES
        !isObject -> null
        isQuery && style == ParameterStyleSpec.DEEP_OBJECT -> ParameterSerializationHelper.DEEP_OBJECT
        isQuery && style == ParameterStyleSpec.FORM && explode -> ParameterSerializationHelper.EXPLODED_OBJECT
        else -> ParameterSerializationHelper.DELIMITED_OBJECT
    }

private fun OperationParameterSpec.toStringSuffix(stringFormatTypes: Map<String, StringFormatType>): String =
    when {
        isEnum -> {
            ".serialName()"
        }

        type.isString && type.stringFormatType(stringFormatTypes) == null -> {
            ""
        }

        type is DomainTypeSpec.ListTypeSpec || type is DomainTypeSpec.SetTypeSpec -> {
            ".joinToString(\",\")${joinTransform(stringFormatTypes)}"
        }

        else -> {
            type.stringFormatType(stringFormatTypes)?.formatSuffix ?: StringFormatType.DEFAULT_FORMAT_SUFFIX
        }
    }

/** Trailing lambda of `joinToString` for an array parameter, e.g. ` { it.serialName() }`, or empty when `toString()` is enough. */
private fun OperationParameterSpec.joinTransform(stringFormatTypes: Map<String, StringFormatType>): String {
    val element =
        when (val arrayType = type) {
            is DomainTypeSpec.ListTypeSpec -> arrayType.element
            is DomainTypeSpec.SetTypeSpec -> arrayType.element
            else -> null
        }
    return when {
        isEnumArray -> " { it.serialName() }"
        else -> element?.stringFormatType(stringFormatTypes)?.let { " { value -> value${it.formatSuffix} }" }.orEmpty()
    }
}
