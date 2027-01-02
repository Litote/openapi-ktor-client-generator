package org.litote.openapi.ktor.client.generator.adapter.parser

import com.squareup.kotlinpoet.STRING
import community.flock.kotlinx.openapi.bindings.BooleanValue
import community.flock.kotlinx.openapi.bindings.EncodingProperty
import community.flock.kotlinx.openapi.bindings.MediaType
import community.flock.kotlinx.openapi.bindings.MediaTypeObject
import community.flock.kotlinx.openapi.bindings.Reference
import community.flock.kotlinx.openapi.bindings.RequestBody
import community.flock.kotlinx.openapi.bindings.Response
import community.flock.kotlinx.openapi.bindings.Schema
import community.flock.kotlinx.openapi.bindings.SchemaOrReference
import io.github.oshai.kotlinlogging.KotlinLogging
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
import org.litote.openapi.ktor.client.generator.ApiGeneratorConfiguration
import org.litote.openapi.ktor.client.generator.SplitGranularity
import org.litote.openapi.ktor.client.generator.domain.AdditionalPropertiesSpec
import org.litote.openapi.ktor.client.generator.domain.ClientConfigurationSpec
import org.litote.openapi.ktor.client.generator.domain.ClientSpec
import org.litote.openapi.ktor.client.generator.domain.ComponentParameterSpec
import org.litote.openapi.ktor.client.generator.domain.DefaultValueSpec
import org.litote.openapi.ktor.client.generator.domain.DomainTypeSpec
import org.litote.openapi.ktor.client.generator.domain.FormFieldSpec
import org.litote.openapi.ktor.client.generator.domain.GenerationSpec
import org.litote.openapi.ktor.client.generator.domain.ModelPropertySpec
import org.litote.openapi.ktor.client.generator.domain.ModelSpec
import org.litote.openapi.ktor.client.generator.domain.OperationMetaSpec
import org.litote.openapi.ktor.client.generator.domain.OperationParameterSpec
import org.litote.openapi.ktor.client.generator.domain.OperationSpec
import org.litote.openapi.ktor.client.generator.domain.ParameterLocationSpec
import org.litote.openapi.ktor.client.generator.domain.ParameterStyleSpec
import org.litote.openapi.ktor.client.generator.domain.RequestBodyRepresentationSpec
import org.litote.openapi.ktor.client.generator.domain.RequestBodySpec
import org.litote.openapi.ktor.client.generator.domain.ResponseEntrySpec
import org.litote.openapi.ktor.client.generator.domain.ResponseHeaderSpec
import org.litote.openapi.ktor.client.generator.domain.SseEventSpec
import org.litote.openapi.ktor.client.generator.domain.propertyFieldNames
import org.litote.openapi.ktor.client.generator.domain.sseEventClassNames
import org.litote.openapi.ktor.client.generator.domain.uniqueIn
import org.litote.openapi.ktor.client.generator.port.ApiSpecificationParser
import org.litote.openapi.ktor.client.generator.shared.capitalize
import org.litote.openapi.ktor.client.generator.shared.sanitizeToIdentifier
import org.litote.openapi.ktor.client.generator.shared.snakeToCamelCase
import org.litote.openapi.ktor.client.generator.shared.tagToCamelCase
import org.litote.openapi.ktor.client.generator.shared.uncapitalize

public class OpenApiSpecificationParser(
    private val configuration: ApiGeneratorConfiguration,
) : ApiSpecificationParser {
    private companion object {
        private val logger = KotlinLogging.logger {}
        private const val SSE_MEDIA_TYPE = "text/event-stream"
        private const val SSE_EVENT_FIELD = "event"
        private const val SSE_DATA_FIELD = "data"
        private const val CONTENT_TYPE_HEADER = "Content-Type"
        private val RESERVED_RESPONSE_PROPERTIES = setOf("body", "headers", "statusCode")
        private const val DEFAULT_RESPONSE = "default"

        private const val ADDITIONAL_PROPERTIES_NAME = "additionalProperties"
        private const val EMPTY_MAP = "emptyMap()"
        private val HTTP_STATUS_CODES = 100..599
        private val RESPONSE_STATUS_RANGE = Regex("([1-5])XX", RegexOption.IGNORE_CASE)
        private const val JSON_MEDIA_TYPE = "application/json"
        private const val YAML_MEDIA_TYPE = "application/yaml"
        private const val X_YAML_MEDIA_TYPE = "application/x-yaml"
        private val STRUCTURED_RESPONSE_MEDIA_TYPES =
            listOf(JSON_MEDIA_TYPE, YAML_MEDIA_TYPE, X_YAML_MEDIA_TYPE, "*/*")

        /** The start of the name of the implementation of a client. */
        private const val IMPLEMENTATION_PREFIX = "Default"

        /** The functions without parameter of every class, as names of operations. */
        private val INHERITED_FUNCTIONS = setOf("ToString", "HashCode")

        /** The names used in every generated function: the field of the client, and local variables. */
        private val RESERVED_PARAMETER_NAMES = setOf("configuration", "receivedResponse", "response")
        private val STREAMING_PARAMETER_NAMES = setOf("block", "blockInvoked")
        private val SSE_PARAMETER_NAMES = setOf("block", "incoming", "serverSentEvent")
        private const val REQUEST_CONTENT_TYPE_NAME = "requestContentType"

        /** The names used by the block that adds the query parameters to the URL. */
        private val QUERY_PARAMETER_NAMES = setOf("parameters", "it")

        private const val MULTIPART_FORM_MEDIA_TYPE = "multipart/form-data"
        private const val URL_ENCODED_FORM_MEDIA_TYPE = "application/x-www-form-urlencoded"
        private val FORM_MEDIA_TYPES = setOf(MULTIPART_FORM_MEDIA_TYPE, URL_ENCODED_FORM_MEDIA_TYPE)

        /** The styles that OpenAPI defines for the `encoding` of a form field. */
        private val FORM_FIELD_STYLES =
            mapOf(
                "form" to ParameterStyleSpec.FORM,
                "spaceDelimited" to ParameterStyleSpec.SPACE_DELIMITED,
                "pipeDelimited" to ParameterStyleSpec.PIPE_DELIMITED,
                "deepObject" to ParameterStyleSpec.DEEP_OBJECT,
            )

        /** Media types in which a request body is sent with a Ktor content converter, in order of preference. */
        private val REQUEST_STRUCTURED_MEDIA_TYPES = listOf(JSON_MEDIA_TYPE, YAML_MEDIA_TYPE, X_YAML_MEDIA_TYPE)

        /** Sequential media types whose items are JSON values, one per line (`json-seq`: one per record). */
        private val JSON_SEQUENCE_MEDIA_TYPES =
            setOf(
                "application/jsonl",
                "application/x-ndjson",
                "application/ndjson",
                "application/jsonlines",
                "application/x-jsonlines",
                "application/json-seq",
            )
    }

    override fun parse(operationFilter: (OperationMetaSpec) -> Boolean): GenerationSpec {
        val apiModel = ApiModel.parseOpenApiFile(configuration)
        val modelPackage = configuration.resolvedModelPackage

        val clientConfigurationSpec = buildClientConfigurationSpec(apiModel, configuration)
        val modelSpecs = buildModelSpecs(apiModel, configuration)
        val clientSpecs = buildClientSpecs(apiModel, configuration, modelPackage)
        warnAboutIgnoredElements(apiModel)

        return GenerationSpec(
            clientConfiguration = clientConfigurationSpec,
            clients = clientSpecs,
            models = modelSpecs,
        ).let { if (configuration.explicitNull) it.withExplicitNullInRequests() else it }
    }

    private fun warnAboutIgnoredElements(apiModel: ApiModel) {
        apiModel.ignoredServers.forEach { [url, operations] ->
            logger.warn { "Server ignored: $url - use it as the baseUrl of the client that calls ${operations.joinToString()}" }
        }
    }

    private fun buildClientConfigurationSpec(
        apiModel: ApiModel,
        configuration: ApiGeneratorConfiguration,
    ): ClientConfigurationSpec {
        val componentParams =
            apiModel.componentParameters.map { component ->
                val param = component.parameter
                val parameterSchema = apiModel.parameterSchema(param)
                val typeName =
                    parameterSchema?.let { schema ->
                        apiModel.getClassName(constName(param.name), schema)
                    } ?: STRING
                val defaultValue = parameterDefaultValue(parameterSchema, typeName)

                ComponentParameterSpec(
                    originalName = param.name,
                    constName = component.constName,
                    type = typeName.toDomainType(configuration.resolvedModelPackage),
                    defaultValue = defaultValue,
                )
            }

        return ClientConfigurationSpec(
            serverUrl = apiModel.serverUrl,
            securitySchemes = apiModel.securitySchemes,
            componentParameters = componentParams,
            hasYamlContentType = detectYamlContentType(apiModel),
            serverVariables = apiModel.serverVariables,
            hasSseOperations =
                apiModel.pathsByTags.values
                    .flatten()
                    .any { isSseOperation(it.operation, apiModel) },
        )
    }

    private fun detectYamlContentType(apiModel: ApiModel): Boolean {
        val yamlMimeTypes = setOf(YAML_MEDIA_TYPE, X_YAML_MEDIA_TYPE)
        return apiModel.pathsByTags.values.flatten().any { apiOperation ->
            val requestYaml =
                apiOperation.operation.requestBody
                    ?.let(apiModel::resolveRequestBody)
                    ?.content
                    ?.keys
                    ?.map { it.value }
                    ?.any { it.lowercase() in yamlMimeTypes } == true
            val responseYaml =
                apiOperation.operation.responses?.values?.any { response ->
                    apiModel
                        .resolveResponse(response)
                        ?.responseContent
                        ?.keys
                        ?.map { it.value }
                        ?.any { it.lowercase() in yamlMimeTypes } == true
                } == true
            requestYaml || responseYaml
        }
    }

    private fun buildClientSpecs(
        apiModel: ApiModel,
        configuration: ApiGeneratorConfiguration,
        modelPackage: String,
    ): List<ClientSpec> {
        // Several tags can give the same name (`user`, `User`, `user-controller`): they share the same client.
        val operationsByClient =
            apiModel.pathsByTags
                .flatMap { [tag, operations] -> operations.map { clientBaseName(tag, it, configuration.splitGranularity) to it } }
                .groupBy({ it.first }, { it.second })
                .mapValues { [_, operations] -> operations.distinctBy { (val path, val method) -> path to method } }
        val clientNames = clientNames(operationsByClient.keys)
        return operationsByClient.map { [baseName, operations] ->
            ClientSpec(
                name = clientNames.getValue(baseName),
                operations = buildOperationSpecs(operations, apiModel, configuration, modelPackage),
            )
        }
    }

    /** The name of the client of an operation, without its `Client` suffix. */
    private fun clientBaseName(
        tag: String,
        operation: ApiOperation,
        splitGranularity: SplitGranularity,
    ): String =
        when (splitGranularity) {
            SplitGranularity.BY_TAG -> tagBaseName(tag)
            SplitGranularity.BY_TAG_AND_PATH -> tagBaseName(tag) + pathToCamelCase(operation.path)
            SplitGranularity.BY_TAG_AND_OPERATION -> tagBaseName(tag) + pathToCamelCase(operation.path) + operation.methodName.capitalize()
        }

    /**
     * The names of the clients, by [baseNames]. The implementation of `UserClient` is `DefaultUserClient`: the client of a tag
     * `default-user` is then `DefaultUser2Client`.
     */
    private fun clientNames(baseNames: Set<String>): Map<String, String> {
        val implementationNames = baseNames.map { "$IMPLEMENTATION_PREFIX$it" }.toSet()
        val usedNames = (baseNames - implementationNames + implementationNames).toMutableSet()
        return baseNames.associateWith { baseName ->
            val name =
                if (baseName in implementationNames) {
                    generateSequence(2) { it + 1 }.map { "$baseName$it" }.first { usedNames.add(it) }
                } else {
                    baseName
                }
            "${name}Client"
        }
    }

    private fun tagBaseName(tag: String): String = tag.sanitizeToIdentifier().tagToCamelCase().removeSuffix("Controller")

    private fun pathToCamelCase(path: String): String = path.removePrefix("/").sanitizeToIdentifier().capitalize()

    private fun buildOperationSpecs(
        operations: List<ApiOperation>,
        apiModel: ApiModel,
        configuration: ApiGeneratorConfiguration,
        modelPackage: String,
    ): List<OperationSpec> {
        val names = operationNames(operations)
        val rawSpecs =
            operations.zip(names) { operation, name -> buildOperationSpec(operation, name, apiModel, configuration, modelPackage) }

        val conflictingModelNames = findConflictingAdditionalModelNames(rawSpecs)
        if (conflictingModelNames.isEmpty()) return rawSpecs

        return rawSpecs.map { spec ->
            spec.copy(parameters = resolveAdditionalModelConflicts(spec, conflictingModelNames))
        }
    }

    /**
     * The names of the [operations] of a client. They are the `operationId`s, except the ones that several operations have after
     * their conversion to a Kotlin name (`get-pet`, `getPet`), and the functions that every class inherits (`toString`).
     */
    private fun operationNames(operations: List<ApiOperation>): List<String> {
        val ownNames =
            operations.map { operation ->
                operation.operation.operationId
                    ?.toKotlinName()
                    ?.toOperationName()
                    ?.takeUnless { it.isEmpty() || it in INHERITED_FUNCTIONS }
            }
        val uniqueNames =
            ownNames
                .groupingBy { it }
                .eachCount()
                .filter { it.value == 1 }
                .keys
        val usedNames = uniqueNames.filterNotNull().toMutableSet()
        return operations.zip(ownNames) { operation, ownName ->
            ownName?.takeIf { it in uniqueNames } ?: operation.defaultName().uniqueIn(usedNames)
        }
    }

    private fun ApiOperation.defaultName(): String {
        val pathName = path.replace("/", "_").replace("{", "With_").replace("}", "")
        return "${methodName}_$pathName".toOperationName()
    }

    private fun String.toOperationName(): String = replace("-", "_").snakeToCamelCase().capitalize()

    private fun findConflictingAdditionalModelNames(specs: List<OperationSpec>): Set<String> {
        val allAdditionalModelEntries =
            specs.flatMap { spec ->
                spec.parameters.mapNotNull { p ->
                    p.additionalModel?.let { it.name to spec }
                }
            }
        return allAdditionalModelEntries
            .groupBy { it.first }
            .filter { it.value.size > 1 }
            .keys
            .toSet()
    }

    private fun resolveAdditionalModelConflicts(
        spec: OperationSpec,
        conflictingModelNames: Set<String>,
    ): List<OperationParameterSpec> =
        spec.parameters.map { param ->
            val additionalModelLocal = param.additionalModel
            if (additionalModelLocal != null && conflictingModelNames.contains(additionalModelLocal.name)) {
                resolveParamConflict(param, additionalModelLocal, spec.name)
            } else {
                param
            }
        }

    private fun resolveParamConflict(
        param: OperationParameterSpec,
        additionalModel: ModelSpec,
        specName: String,
    ): OperationParameterSpec {
        val modelName = additionalModel.name
        val newName = "$specName$modelName"
        val newModel = renameModelSpec(additionalModel, newName)
        val isEnum = additionalModel is ModelSpec.EnumSpec
        val inlineType = DomainTypeSpec.InlineTypeSpec(newName, isEnum = isEnum)
        val baseType = if (param.type.nullable) param.type.asNonNullable() else param.type
        val newBaseType: DomainTypeSpec =
            when (baseType) {
                is DomainTypeSpec.InlineTypeSpec -> inlineType
                is DomainTypeSpec.ListTypeSpec -> baseType.copy(element = inlineType)
                is DomainTypeSpec.SetTypeSpec -> baseType.copy(element = inlineType)
                else -> inlineType
            }
        val finalType = if (param.type.nullable) newBaseType.asNullable() else newBaseType
        val newDefaultValue =
            if (param.isEnum && param.defaultValue != null) {
                when (val dv = param.defaultValue) {
                    is DefaultValueSpec.EnumDefaultSpec -> dv.copy(typeName = newName)
                    else -> dv
                }
            } else {
                param.defaultValue
            }
        return param.copy(type = finalType, additionalModel = newModel, defaultValue = newDefaultValue)
    }

    private fun buildOperationSpec(
        apiOperation: ApiOperation,
        methodName: String,
        apiModel: ApiModel,
        configuration: ApiGeneratorConfiguration,
        modelPackage: String,
    ): OperationSpec {
        val operation = apiOperation.operation
        val requestBodySpec =
            operation.requestBody?.let(apiModel::resolveRequestBody)?.let {
                buildRequestBodySpec(it, methodName, apiModel, configuration, modelPackage)
            }
        (val responses = entries, val responseInlineModels = inlineModels) =
            buildResponseEntries(
                operation,
                methodName,
                apiModel,
                configuration,
            )
        val isSse = isSseOperation(operation, apiModel)
        val reservedNames = reservedParameterNames(requestBodySpec, responses, isSse)
        val parameters = buildParameters(operation, reservedNames, apiModel, configuration, modelPackage)
        undeclaredPathVariables(apiOperation.path, parameters.filter { it.isPath }.map { it.originalName }.toSet()).forEach { variable ->
            logger.warn { "Path variable without parameter: $variable in ${apiOperation.method} ${apiOperation.path} - sent as is" }
        }
        val sseEvents = if (isSse) buildSseEvents(operation, methodName, apiModel, configuration) else emptyList()
        val inlineModels =
            (requestBodySpec?.inlineModels ?: emptyList()) + responseInlineModels + sseEvents.mapNotNull { it.inlineModel }

        return OperationSpec(
            name = methodName,
            path = apiOperation.path,
            method = apiOperation.method,
            parameters = parameters,
            requestBody = requestBodySpec,
            responses = responses,
            isSse = isSse,
            summary = operation.summary,
            inlineModels = inlineModels,
            sseEvents = sseEvents.map { it.event },
            security = apiModel.securityRequirements(operation),
        )
    }

    /** The names that the generated functions use themselves: a parameter with one of them would hide it, or be hidden. */
    private fun reservedParameterNames(
        requestBody: RequestBodySpec?,
        responses: List<ResponseEntrySpec>,
        isSse: Boolean,
    ): Set<String> {
        val isStreamed = responses.any { it.isSuccess && (it.isJsonSequence || it.bodyType is DomainTypeSpec.BinaryTypeSpec) }
        return RESERVED_PARAMETER_NAMES +
            listOfNotNull(
                requestBody?.parameterName,
                REQUEST_CONTENT_TYPE_NAME.takeIf { requestBody?.representations.orEmpty().isNotEmpty() },
            ) +
            (if (isStreamed) STREAMING_PARAMETER_NAMES else emptySet()) +
            (if (isSse) SSE_PARAMETER_NAMES else emptySet())
    }

    private fun buildParameters(
        operation: community.flock.kotlinx.openapi.bindings.Operation,
        reservedNames: Set<String>,
        apiModel: ApiModel,
        configuration: ApiGeneratorConfiguration,
        modelPackage: String,
    ): List<OperationParameterSpec> {
        // A parameter is identified by its name and its location.
        val parameters = apiModel.generatedParameters(operation).distinctBy { it.name to it.parameterLocation }
        return parameters.zip(uniqueParameterNames(parameters, reservedNames)) { parameter, name ->
            buildOperationParameter(parameter, name, apiModel, configuration, modelPackage)
        }
    }

    /**
     * The Kotlin names of [parameters]: the location is added to the ones that a previous parameter already has (`idQuery`), and
     * `Parameter` to the [reservedNames] (`configurationParameter`).
     */
    private fun uniqueParameterNames(
        parameters: List<community.flock.kotlinx.openapi.bindings.Parameter>,
        reservedNames: Set<String>,
    ): List<String> {
        val hasQuery = parameters.any { (it.parameterLocation ?: ParameterLocationSpec.QUERY) == ParameterLocationSpec.QUERY }
        val ownNames = parameters.map { parameterVariableName(it.name) }
        val hiddenNames = if (hasQuery) reservedNames + QUERY_PARAMETER_NAMES else reservedNames
        val usedNames = (ownNames + hiddenNames).toMutableSet()
        return parameters.mapIndexed { index, parameter ->
            val ownName = ownNames[index]
            val isFirst = ownNames.indexOf(ownName) == index
            if (isFirst && ownName !in hiddenNames) {
                ownName
            } else {
                val location = parameter.parameterLocation ?: ParameterLocationSpec.QUERY
                val name = ownName + if (isFirst) "Parameter" else location.name.lowercase().capitalize()
                generateSequence(1) { it + 1 }.map { if (it == 1) name else "$name$it" }.first { usedNames.add(it) }
            }
        }
    }

    private fun buildOperationParameter(
        parameter: community.flock.kotlinx.openapi.bindings.Parameter,
        paramName: String,
        apiModel: ApiModel,
        configuration: ApiGeneratorConfiguration,
        modelPackage: String,
    ): OperationParameterSpec {
        // The inline type of a renamed parameter is named after it, like its additional model.
        val paramBaseName = if (paramName == parameterVariableName(parameter.name)) parameterTypeBaseName(parameter.name) else paramName
        val parameterSchema = apiModel.parameterSchema(parameter)
        val isJson = parameter.schema == null && parameterSchema != null
        val parameterTypeName = parameterSchema?.let { parameterTypeName(paramBaseName, it, isJson, apiModel) } ?: STRING
        val defaultValue = parameterDefaultValue(parameterSchema, parameterTypeName)
        val isOptional = !parameter.isRequired // extension on Parameter in SchemaAdapter
        // By identity: an inline parameter can be equal to a component one, or have the same name with another default value.
        val constName = apiModel.componentParameters.firstOrNull { it.parameter === parameter }?.constName
        val constDefaultValue =
            constName
                ?.takeIf { defaultValue != null && parameterTypeName.isPrimitive() }
                ?.let { "${it}_DEFAULT_VALUE" }
        val rawDomainType = parameterTypeName.toDomainType(modelPackage)
        val additionalTypeName = computeAdditionalTypeName(parameterSchema, parameterTypeName, paramName)
        val additionalModel =
            if (additionalTypeName != null) {
                buildAdditionalModel(additionalTypeName, parameterSchema, apiModel, configuration)
            } else {
                null
            }

        val domainType =
            if (additionalModel != null && additionalTypeName != null) {
                adjustTypeForAdditionalModel(rawDomainType, additionalModel, additionalTypeName)
            } else {
                rawDomainType
            }
        val domainTypeWithNullability = if (isOptional) domainType.asNullable() else domainType
        val location = parameter.parameterLocation ?: ParameterLocationSpec.QUERY // extension on Parameter in SchemaAdapter
        val resolvedSchema = apiModel.resolveSchema(parameterSchema)
        val isObject = resolvedSchema?.isObjectSchema() == true || domainType is DomainTypeSpec.MapTypeSpec
        // A `JsonElement` can hold an object or an array.
        val isStructured =
            isObject || resolvedSchema?.firstApiType == ApiSchemaType.ARRAY || domainType is DomainTypeSpec.JsonTypeSpec
        val style = resolveParameterStyle(parameter, location, isStructured)
        val explode = resolveParameterExplode(parameter, location, style, isStructured)

        return OperationParameterSpec(
            originalName = parameter.name,
            camelCaseName = paramName,
            type = domainTypeWithNullability,
            location = location,
            required = !isOptional,
            constName = constName,
            constDefaultName = constDefaultValue,
            defaultValue = defaultValue,
            additionalModel = additionalModel,
            additionalModelBaseName = additionalTypeName.takeIf { additionalModel != null },
            style = style,
            explode = explode,
            isObject = isObject && !isJson,
            isEnumReference = isEnumReference(parameterSchema, apiModel),
            isJson = isJson,
        )
    }

    private fun parameterTypeName(
        name: String,
        schema: SchemaOrReference,
        isJson: Boolean,
        apiModel: ApiModel,
    ): com.squareup.kotlinpoet.TypeName {
        // Null has no representation in the items, except in a JSON text.
        val type = apiModel.getClassName(name, schema).let { if (isJson) it else it.withoutNullItems() }
        return if (schema.inlineItemObject() == null) type else type.withoutInlineItems()
    }

    /** Whether [schema] (or its array items) is a `$ref` to a named enum schema. */
    private fun isEnumReference(
        schema: SchemaOrReference?,
        apiModel: ApiModel,
    ): Boolean {
        val valueSchema = (schema as? Schema)?.takeIf { it.firstApiType == ApiSchemaType.ARRAY }?.items ?: schema
        val isReference = valueSchema is Reference || (valueSchema as? Schema)?.singleReference != null
        return isReference && !apiModel.resolveSchema(valueSchema)?.enum.isNullOrEmpty()
    }

    /** Free-form objects (no declared properties) are not flattened: their value may be any JSON element. */
    private fun Schema.isObjectSchema(): Boolean =
        enum.isNullOrEmpty() &&
            !properties.isNullOrEmpty() &&
            (firstApiType == ApiSchemaType.OBJECT || firstApiType == null)

    /**
     * Resolves the declared OpenAPI `style`, falling back to the default of [location]
     * (with a warning) when the style is not supported for this location or value.
     */
    private fun resolveParameterStyle(
        parameter: community.flock.kotlinx.openapi.bindings.Parameter,
        location: ParameterLocationSpec,
        isStructured: Boolean,
    ): ParameterStyleSpec {
        val default = ParameterStyleSpec.defaultFor(location)
        val declared = parameter.parameterStyle ?: return default
        val isQuery = location == ParameterLocationSpec.QUERY
        val resolved =
            when (declared) {
                ApiParameterStyle.FORM -> ParameterStyleSpec.FORM.takeIf { isQuery || location == ParameterLocationSpec.COOKIE }
                ApiParameterStyle.SIMPLE -> ParameterStyleSpec.SIMPLE.takeIf { !isQuery && location != ParameterLocationSpec.COOKIE }
                ApiParameterStyle.SPACE_DELIMITED -> ParameterStyleSpec.SPACE_DELIMITED.takeIf { isQuery && isStructured }
                ApiParameterStyle.PIPE_DELIMITED -> ParameterStyleSpec.PIPE_DELIMITED.takeIf { isQuery && isStructured }
                ApiParameterStyle.DEEP_OBJECT -> ParameterStyleSpec.DEEP_OBJECT.takeIf { isQuery && isStructured }
                ApiParameterStyle.MATRIX, ApiParameterStyle.LABEL -> null
            }
        if (resolved == null) {
            logger.warn { "Unsupported style $declared for $location parameter '${parameter.name}' - using $default" }
        }
        return resolved ?: default
    }

    /**
     * Resolves the declared OpenAPI `explode` flag (default: `true` for the form style only).
     * Cookie arrays and objects are always rendered unexploded, as exploded cookies are undefined.
     */
    private fun resolveParameterExplode(
        parameter: community.flock.kotlinx.openapi.bindings.Parameter,
        location: ParameterLocationSpec,
        style: ParameterStyleSpec,
        isStructured: Boolean,
    ): Boolean {
        val declared = parameter.parameterExplode
        if (location == ParameterLocationSpec.COOKIE && isStructured) {
            if (declared == true) {
                logger.warn { "Exploded cookie parameter '${parameter.name}' is not supported - using explode=false" }
            }
            return false
        }
        return declared ?: (style == ParameterStyleSpec.FORM)
    }

    private fun computeAdditionalTypeName(
        parameterSchema: SchemaOrReference?,
        parameterTypeName: com.squareup.kotlinpoet.TypeName,
        paramName: String,
    ): String? {
        val schema = parameterSchema as? Schema ?: return null
        val items = schema.items as? Schema
        return when {
            schema.firstApiType == ApiSchemaType.ARRAY && items == null -> null
            parameterTypeName.isPrimitive() -> null
            else -> paramName.snakeToCamelCase().capitalize()
        }
    }

    private fun buildAdditionalModel(
        typeName: String,
        parameterSchema: SchemaOrReference?,
        apiModel: ApiModel,
        configuration: ApiGeneratorConfiguration,
    ): ModelSpec? {
        val schema = parameterSchema as? Schema ?: return null
        val targetSchema =
            if (schema.firstApiType == ApiSchemaType.ARRAY) schema.items as? Schema ?: return null else schema
        // Only enums and objects with properties need a class: primitives, references and free-form
        // objects would otherwise produce an empty, unused `object`.
        return buildInlineModel(typeName, targetSchema, apiModel, configuration)
            .takeIf { it is ModelSpec.EnumSpec || it is ModelSpec.DataClassSpec }
    }

    private fun adjustTypeForAdditionalModel(
        domainType: DomainTypeSpec,
        additionalModel: ModelSpec,
        additionalTypeName: String,
    ): DomainTypeSpec {
        val isEnum = additionalModel is ModelSpec.EnumSpec
        val inlineType = DomainTypeSpec.InlineTypeSpec(additionalTypeName, isEnum = isEnum)
        return when (domainType) {
            is DomainTypeSpec.ListTypeSpec -> domainType.copy(element = inlineType)
            is DomainTypeSpec.SetTypeSpec -> domainType.copy(element = inlineType)
            is DomainTypeSpec.InlineTypeSpec, is DomainTypeSpec.JsonTypeSpec -> inlineType
            else -> domainType
        }
    }

    private fun buildRequestBodySpec(
        requestBody: RequestBody,
        operationName: String,
        apiModel: ApiModel,
        configuration: ApiGeneratorConfiguration,
        modelPackage: String,
    ): RequestBodySpec? {
        val content = apiModel.resolveContent(requestBody.content) ?: return null
        val spec = buildMainRequestBodySpec(requestBody, content, operationName, apiModel, configuration, modelPackage)
        if (spec == null || spec.isMultipartFormData || spec.isUrlEncodedForm || spec.representations.isNotEmpty()) return spec
        return spec.copy(representations = requestBodyRepresentations(spec, content, operationName, apiModel, modelPackage))
    }

    /**
     * The media types in which [spec] can be sent with the same type, the default one (the one of [spec]) first:
     * JSON, YAML and JSON sequences whose schema is not an inline object. Empty when there is only one.
     */
    private fun requestBodyRepresentations(
        spec: RequestBodySpec,
        content: Map<MediaType, MediaTypeObject>,
        operationName: String,
        apiModel: ApiModel,
        modelPackage: String,
    ): List<RequestBodyRepresentationSpec> {
        val representations =
            content.entries
                .mapNotNull { [mediaType, mediaTypeObject] ->
                    val normalized = mediaType.value.normalizedMediaType()
                    val schema = mediaTypeObject.schema
                    val sequence = apiModel.jsonSequenceItem(mediaType, mediaTypeObject)
                    when {
                        sequence != null && !sequence.itemSchema.hasInlineObject() -> {
                            val itemType =
                                apiModel.getClassName("${operationName}RequestItem", sequence.itemSchema).toDomainType(modelPackage)
                            RequestBodyRepresentationSpec(normalized, isJsonSequence = true)
                                .takeIf { DomainTypeSpec.ListTypeSpec(itemType) == spec.type }
                        }

                        normalized in REQUEST_STRUCTURED_MEDIA_TYPES && schema != null && !schema.hasInlineObject() -> {
                            val type = apiModel.getClassName("${operationName}Request", schema).toDomainType(modelPackage)
                            RequestBodyRepresentationSpec(normalized).takeIf { type == spec.type }
                        }

                        else -> {
                            null
                        }
                    }
                }.distinct()
        val defaultMediaType =
            if (spec.isJsonSequence) {
                spec.contentTypes.first()
            } else {
                REQUEST_STRUCTURED_MEDIA_TYPES.firstOrNull { mediaType -> representations.any { it.mediaType == mediaType } }
            }
        val default = representations.firstOrNull { it.mediaType == defaultMediaType }
        return if (default == null || representations.size < 2) emptyList() else listOf(default) + (representations - default)
    }

    private fun buildMainRequestBodySpec(
        requestBody: RequestBody,
        content: Map<MediaType, MediaTypeObject>,
        operationName: String,
        apiModel: ApiModel,
        configuration: ApiGeneratorConfiguration,
        modelPackage: String,
    ): RequestBodySpec? {
        // Like for the responses, a plain JSON/YAML representation is preferred to a JSON sequence, whatever the order.
        val bodyContent =
            content.entries
                .firstOrNull {
                    !it.key.value
                        .normalizedMediaType()
                        .isJsonSequenceMediaType()
                }?.takeIf { content.hasStructuredSchema() }
        val contentTypes = content.keys.map { it.value }.toSet()
        // OpenAPI defaults `required` to false, but most specs omit it for mandatory bodies: only an explicit false is optional.
        val isRequired = requestBody.required != false
        val isMultipartFormData = contentTypes.any { it.equals(MULTIPART_FORM_MEDIA_TYPE, ignoreCase = true) }
        val isUrlEncodedForm = contentTypes.any { it.equals(URL_ENCODED_FORM_MEDIA_TYPE, ignoreCase = true) }
        val parameterName = if (isMultipartFormData || isUrlEncodedForm) "form" else "request"
        val requestSchema =
            when {
                isMultipartFormData -> content.formSchema(MULTIPART_FORM_MEDIA_TYPE)
                isUrlEncodedForm -> content.formSchema(URL_ENCODED_FORM_MEDIA_TYPE)
                else -> content.structuredRequestSchema() ?: (bodyContent ?: content.entries.firstOrNull())?.value?.schema
            }

        val sequence =
            content.entries.firstOrNull()?.takeIf { bodyContent == null }?.let { [mediaType, mediaTypeObject] ->
                apiModel.jsonSequenceItem(mediaType, mediaTypeObject)
            }
        if (sequence != null) {
            (val type, val inlineModel) = buildNestedType(sequence.itemSchema, "${operationName}RequestItem", apiModel, configuration)
            return RequestBodySpec(
                parameterName = parameterName,
                type = DomainTypeSpec.ListTypeSpec(type),
                contentTypes = setOf(sequence.mediaType),
                isMultipartFormData = false,
                isUrlEncodedForm = false,
                inlineModels = listOfNotNull(inlineModel),
                isRequired = isRequired,
                isJsonSequence = true,
            )
        }

        if (isMultipartFormData || isUrlEncodedForm) {
            val formSchema =
                apiModel.resolveSchema(requestSchema) ?: requestSchema as? Schema ?: return null
            if (formSchema.properties.isNullOrEmpty()) {
                return buildBodyWithoutForm(requestBody, content, formSchema, operationName, apiModel, configuration, modelPackage)
            }
            (val formFields = fields, val formEnums = enums) =
                buildFormFields(
                    formSchema = formSchema,
                    encodings = if (isMultipartFormData) emptyMap() else content.urlEncodedFormEncodings(),
                    operationName = operationName,
                    apiModel = apiModel,
                    modelPackage = modelPackage,
                )
            val domainType = DomainTypeSpec.InlineTypeSpec("${operationName}Form")
            return RequestBodySpec(
                parameterName = parameterName,
                type = domainType,
                contentTypes = contentTypes,
                isMultipartFormData = isMultipartFormData,
                isUrlEncodedForm = isUrlEncodedForm,
                formFields = formFields,
                inlineModels = formEnums,
                isRequired = isRequired,
            )
        }

        val rawBody = rawRequestBody(content, isRequired, apiModel)
        if (rawBody != null) return rawBody

        if (requestSchema == null) return null
        val name = "${operationName}Request"
        (val requestType = type, val inlineModel) = buildNestedType(requestSchema, name, apiModel, configuration, "${name}Item")

        return RequestBodySpec(
            parameterName = parameterName,
            type = requestType,
            contentTypes = contentTypes,
            isMultipartFormData = false,
            isUrlEncodedForm = false,
            formFields = emptyList(),
            inlineModels = listOfNotNull(inlineModel),
            isRequired = isRequired,
        )
    }

    private fun Map<MediaType, MediaTypeObject>.formSchema(formMediaType: String): SchemaOrReference? =
        entries.firstOrNull { it.key.value.equals(formMediaType, ignoreCase = true) }?.value?.schema

    /** The schema of the JSON or YAML representation, which is the one sent. */
    private fun Map<MediaType, MediaTypeObject>.structuredRequestSchema(): SchemaOrReference? =
        REQUEST_STRUCTURED_MEDIA_TYPES.firstNotNullOfOrNull { mediaType ->
            entries.firstOrNull { it.key.value.normalizedMediaType() == mediaType && it.value.schema != null }?.value?.schema
        }

    /**
     * A body sent as is, null when a media type is structured (JSON, YAML): a text when all its media types are `text/…`,
     * else bytes, like for the responses. With several media types, the caller chooses the one of the body.
     */
    private fun rawRequestBody(
        content: Map<MediaType, MediaTypeObject>,
        isRequired: Boolean,
        apiModel: ApiModel,
    ): RequestBodySpec? {
        val isRaw =
            content.entries.all { [mediaType, mediaTypeObject] ->
                mediaType.value.normalizedMediaType().isRawMediaType() ||
                    mediaTypeObject.schema?.let { apiModel.isBinarySchema(it) } == true
            }
        if (content.isEmpty() || !isRaw) return null
        val mediaTypes = content.keys.map { it.value.normalizedMediaType() }.distinct()
        // A range cannot be sent: Ktor uses its default media type.
        val sentMediaTypes = mediaTypes.filterNot { '*' in it }
        return RequestBodySpec(
            parameterName = "request",
            type =
                if (mediaTypes.all { it.startsWith("text/") }) {
                    DomainTypeSpec.PrimitiveSpec(DomainTypeSpec.PrimitiveSpec.KindSpec.STRING)
                } else {
                    DomainTypeSpec.BinaryTypeSpec()
                },
            contentTypes = sentMediaTypes.toSet(),
            isMultipartFormData = false,
            isUrlEncodedForm = false,
            isRequired = isRequired,
            representations = if (sentMediaTypes.size < 2) emptyList() else sentMediaTypes.map { RequestBodyRepresentationSpec(it) },
        )
    }

    /**
     * The body of a request whose form declares no field: the one of its other media types, else none. A form accepting
     * undeclared fields is not supported.
     */
    private fun buildBodyWithoutForm(
        requestBody: RequestBody,
        content: Map<MediaType, MediaTypeObject>,
        formSchema: Schema,
        operationName: String,
        apiModel: ApiModel,
        configuration: ApiGeneratorConfiguration,
        modelPackage: String,
    ): RequestBodySpec? {
        val otherContent = content.filterKeys { it.value.normalizedMediaType() !in FORM_MEDIA_TYPES }
        if (otherContent.isNotEmpty()) {
            return buildMainRequestBodySpec(requestBody, otherContent, operationName, apiModel, configuration, modelPackage)
        }
        val acceptsFields =
            listOf(formSchema.allOf, formSchema.oneOfSchemas, formSchema.anyOfSchemas).any { !it.isNullOrEmpty() } ||
                formSchema.acceptsAdditionalProperties
        if (acceptsFields) {
            logger.warn { "The form of $operationName does not declare its fields in properties - request body ignored" }
        }
        return null
    }

    /** The fields of a form and the inline enums they use, generated next to the form class. */
    private data class FormFields(
        val fields: List<FormFieldSpec>,
        val enums: List<ModelSpec.EnumSpec>,
    )

    /** The `encoding` of the fields of the URL-encoded form. OpenAPI ignores the `style` of the ones of a multipart form. */
    private fun Map<MediaType, MediaTypeObject>.urlEncodedFormEncodings(): Map<String, EncodingProperty> =
        entries
            .firstOrNull { it.key.value.normalizedMediaType() == URL_ENCODED_FORM_MEDIA_TYPE }
            ?.value
            ?.encoding
            .orEmpty()

    /** The style of a field of a form, null when its `encoding` does not declare one. */
    private fun EncodingProperty.formStyle(fieldName: String): ParameterStyleSpec? =
        when (val declared = style) {
            null -> {
                ParameterStyleSpec.FORM.takeIf { explode != null }
            }

            else -> {
                FORM_FIELD_STYLES[declared].also {
                    if (it == null) logger.warn { "Unsupported style $declared for the form field '$fieldName' - ignored" }
                }
            }
        }

    private fun warnAboutIgnoredFields(
        formSchema: Schema,
        operationName: String,
    ) {
        if (formSchema.acceptsAdditionalProperties) {
            logger.warn { "Additional properties of the form of $operationName ignored - only the declared fields are generated" }
        }
    }

    private fun buildFormFields(
        formSchema: Schema,
        encodings: Map<String, EncodingProperty>,
        operationName: String,
        apiModel: ApiModel,
        modelPackage: String,
    ): FormFields {
        warnAboutIgnoredFields(formSchema, operationName)
        val fileClassName = "${operationName}FormFile"
        val enums = mutableListOf<ModelSpec.EnumSpec>()
        val fields =
            formSchema.properties.orEmpty().map { [name, propertySchema] ->
                val property = apiModel.getClassProperty(name, propertySchema, formSchema)
                val resolvedSchema = apiModel.resolveSchema(propertySchema) ?: propertySchema as? Schema
                val isBinary = apiModel.isBinarySchema(propertySchema)
                val isBinaryArray =
                    resolvedSchema?.takeIf { it.firstApiType == ApiSchemaType.ARRAY }?.items?.let { apiModel.isBinarySchema(it) } == true
                val enumName =
                    "${operationName}Form${property.camelCaseName.capitalize()}".let { if (it == fileClassName) "${it}Enum" else it }
                val inlineEnum = propertySchema.inlineEnum(enumName)?.also { enums.add(it) }
                val fieldType =
                    when {
                        isBinary -> {
                            DomainTypeSpec.InlineTypeSpec(fileClassName)
                        }

                        isBinaryArray -> {
                            DomainTypeSpec.ListTypeSpec(DomainTypeSpec.InlineTypeSpec(fileClassName))
                        }

                        inlineEnum != null -> {
                            apiModel.getClassName(enumName, propertySchema).withoutNullItems().toDomainType(modelPackage)
                        }

                        else -> {
                            property.type
                                .withoutNullItems()
                                .withoutInlineItems()
                                .toDomainType(modelPackage)
                        }
                    }
                val valueType =
                    when (fieldType) {
                        is DomainTypeSpec.ListTypeSpec -> fieldType.element
                        is DomainTypeSpec.SetTypeSpec -> fieldType.element
                        else -> fieldType
                    }
                val isOptional = property.type.isNullable
                val encoding = encodings[name]
                val style = encoding?.formStyle(name)
                FormFieldSpec(
                    originalName = name,
                    parameterName = property.camelCaseName,
                    type = if (isOptional) fieldType.asNullable() else fieldType,
                    isBinary = isBinary || isBinaryArray,
                    isOptional = isOptional,
                    isEnum =
                        isEnumReference(propertySchema, apiModel) ||
                            (inlineEnum != null && valueType is DomainTypeSpec.InlineTypeSpec),
                    style = style,
                    explode = encoding?.explode ?: (style == null || style == ParameterStyleSpec.FORM),
                    isObject =
                        fieldType is DomainTypeSpec.MapTypeSpec ||
                            (fieldType is DomainTypeSpec.ModelReferenceSpec && resolvedSchema?.isObjectSchema() == true),
                )
            }
        return FormFields(fields, enums)
    }

    private fun buildResponseEntries(
        operation: community.flock.kotlinx.openapi.bindings.Operation,
        operationName: String,
        apiModel: ApiModel,
        configuration: ApiGeneratorConfiguration,
    ): ResponseEntries {
        val responses = operation.responses ?: return ResponseEntries(emptyList(), emptyList())
        val inlineResponseCount = responses.values.count { apiModel.resolveResponse(it)?.hasInlineModel(apiModel) == true }

        val declaredResponses =
            responses.entries.mapNotNull { [key, responseOrRef] ->
                val status = parseResponseStatus(key.value) ?: return@mapNotNull null
                val response = apiModel.resolveResponse(responseOrRef) ?: return@mapNotNull null
                status to response
            }
        // `default` is the success response of an operation that declares no other one.
        val hasDeclaredSuccess = declaredResponses.any { [status, _] -> status.isDeclaredSuccess }
        val parsedResponses =
            declaredResponses
                .sortedWith(compareBy({ it.first.precedence }, { it.first.order }))
                .map { [status, response] ->
                    // A single inline body keeps the short name, several ones are told apart by their status.
                    val inlineModelName =
                        if (inlineResponseCount == 1) "${operationName}ResponseBody" else "${operationName}Response${status.label}Body"
                    ParsedResponse(
                        status = status,
                        isSuccess = if (status == ResponseStatus.Default) !hasDeclaredSuccess else status.isDeclaredSuccess,
                        body = resolveResponseBody(response, inlineModelName, apiModel, configuration),
                        headers = buildResponseHeaders(response, apiModel),
                    )
                }

        val entries =
            parsedResponses
                .groupBy { (val body, val isSuccess) -> ResponseGroupKey(body.type, isSuccess, body.isJsonSequence) }
                .map { [key, values] ->
                    ResponseEntrySpec(
                        statusCodes = values.mapNotNull { (it.status as? ResponseStatus.Code)?.code },
                        bodyType = key.type,
                        isSuccess = key.isSuccess,
                        contentTypes = values.flatMap { it.body.contentTypes }.distinct(),
                        headers =
                            values
                                .flatMap { it.headers }
                                .distinctBy { it.originalName.lowercase() }
                                .sortedBy { it.originalName.lowercase() }
                                .withUniqueNames(),
                        statusRanges = values.mapNotNull { (it.status as? ResponseStatus.Range)?.hundreds },
                        isDefault = values.any { it.status == ResponseStatus.Default },
                        isJsonSequence = key.isJsonSequence,
                    )
                }
        return ResponseEntries(entries, parsedResponses.mapNotNull { it.body.inlineModel })
    }

    private data class ResponseGroupKey(
        val type: DomainTypeSpec?,
        val isSuccess: Boolean,
        val isJsonSequence: Boolean,
    )

    private data class ResponseEntries(
        val entries: List<ResponseEntrySpec>,
        val inlineModels: List<ModelSpec>,
    )

    private data class ParsedResponse(
        val status: ResponseStatus,
        val isSuccess: Boolean,
        val body: ResponseBody,
        val headers: List<ResponseHeaderSpec>,
    )

    /** The key of a response in an operation: an explicit code, a range (`4XX`) or `default`, by precedence. */
    private sealed interface ResponseStatus {
        val precedence: Int
        val order: Int
        val label: String
        val isDeclaredSuccess: Boolean

        data class Code(
            val code: Int,
        ) : ResponseStatus {
            override val precedence: Int get() = 0
            override val order: Int get() = code
            override val label: String get() = code.toString()
            override val isDeclaredSuccess: Boolean get() = code in 200 until 300
        }

        data class Range(
            val hundreds: Int,
        ) : ResponseStatus {
            override val precedence: Int get() = 1
            override val order: Int get() = hundreds
            override val label: String get() = "${hundreds}XX"
            override val isDeclaredSuccess: Boolean get() = hundreds == 2
        }

        data object Default : ResponseStatus {
            override val precedence: Int get() = 2
            override val order: Int get() = 0
            override val label: String get() = "Default"
            override val isDeclaredSuccess: Boolean get() = false
        }
    }

    private fun parseResponseStatus(key: String): ResponseStatus? {
        key.toIntOrNull()?.takeIf { it in HTTP_STATUS_CODES }?.let { return ResponseStatus.Code(it) }
        RESPONSE_STATUS_RANGE.matchEntire(key)?.let { return ResponseStatus.Range(it.groupValues[1].toInt()) }
        if (key == DEFAULT_RESPONSE) return ResponseStatus.Default
        logger.warn { "Unsupported response status: $key - response ignored" }
        return null
    }

    // Builds the typed response headers. Content-Type is ignored (as mandated by the OpenAPI specification)
    // and non-primitive header schemas fall back to String.
    private fun buildResponseHeaders(
        response: Response,
        apiModel: ApiModel,
    ): List<ResponseHeaderSpec> =
        response.headers
            .orEmpty()
            .filterKeys { !it.equals(CONTENT_TYPE_HEADER, ignoreCase = true) }
            .mapNotNull { [name, headerOrReference] ->
                val header = apiModel.resolveHeader(headerOrReference) ?: return@mapNotNull null
                val propertyName = parameterVariableName(name)
                ResponseHeaderSpec(
                    originalName = name,
                    propertyName = if (propertyName in RESERVED_RESPONSE_PROPERTIES) "${propertyName}Header" else propertyName,
                    type = DomainTypeSpec.PrimitiveSpec(apiModel.resolveSchema(header.headerSchema).headerKind()),
                    description = header.description,
                )
            }

    /** `X-A` and `x_a` have the same Kotlin name. */
    private fun List<ResponseHeaderSpec>.withUniqueNames(): List<ResponseHeaderSpec> {
        val usedNames = mutableSetOf<String>()
        return map { it.copy(propertyName = it.propertyName.uniqueIn(usedNames)) }
    }

    private fun Schema?.headerKind(): DomainTypeSpec.PrimitiveSpec.KindSpec =
        when (this?.firstApiType) {
            ApiSchemaType.INTEGER -> {
                if (format == "int64") DomainTypeSpec.PrimitiveSpec.KindSpec.LONG else DomainTypeSpec.PrimitiveSpec.KindSpec.INT
            }

            ApiSchemaType.NUMBER -> {
                DomainTypeSpec.PrimitiveSpec.KindSpec.DOUBLE
            }

            ApiSchemaType.BOOLEAN -> {
                DomainTypeSpec.PrimitiveSpec.KindSpec.BOOLEAN
            }

            else -> {
                DomainTypeSpec.PrimitiveSpec.KindSpec.STRING
            }
        }

    private data class ResponseBody(
        val type: DomainTypeSpec?,
        val contentTypes: List<String> = emptyList(),
        val inlineModel: ModelSpec? = null,
        val isJsonSequence: Boolean = false,
    )

    /** A JSON sequence content: its normalized [mediaType] and the schema of its items. */
    private data class JsonSequenceItem(
        val mediaType: String,
        val itemSchema: SchemaOrReference,
    )

    /** A type that is either a reference or an inline object (JSON sequence item, event data), and its inline model. */
    private data class NestedType(
        val type: DomainTypeSpec,
        val inlineModel: ModelSpec?,
    )

    /**
     * The items of this content when it is a JSON sequence: its OpenAPI 3.2 `itemSchema`, else the `items` of an array
     * `schema` (the 3.2 way to describe the whole sequence), else the `schema` itself (as specifications written before
     * 3.2 usually do). Null for another media type, or without schema.
     */
    private fun ApiModel.jsonSequenceItem(
        mediaType: MediaType,
        mediaTypeObject: MediaTypeObject,
    ): JsonSequenceItem? {
        val normalized = mediaType.value.normalizedMediaType()
        if (!normalized.isJsonSequenceMediaType()) return null
        val itemSchema =
            mediaTypeObject.itemSchema
                ?: mediaTypeObject.schema?.let { schema ->
                    val resolved = resolveSchema(schema)
                    if (resolved?.firstApiType == ApiSchemaType.ARRAY) resolved.items else schema
                }
        return itemSchema?.let { JsonSequenceItem(normalized, it) }
    }

    /** The first JSON sequence content of this response with an item schema. */
    private fun Response.jsonSequenceItem(apiModel: ApiModel): JsonSequenceItem? =
        apiModel.resolveContent(responseContent)?.entries?.firstNotNullOfOrNull { [mediaType, mediaTypeObject] ->
            apiModel.jsonSequenceItem(mediaType, mediaTypeObject)
        }

    /** True when this content declares a plain JSON or YAML media type with a schema. */
    private fun Map<MediaType, MediaTypeObject>.hasStructuredSchema(): Boolean =
        any { [mediaType, mediaTypeObject] ->
            mediaType.value.normalizedMediaType() in STRUCTURED_RESPONSE_MEDIA_TYPES && mediaTypeObject.schema != null
        }

    private fun String.isJsonSequenceMediaType(): Boolean = this in JSON_SEQUENCE_MEDIA_TYPES || endsWith("+json-seq")

    private fun SchemaOrReference.hasInlineObject(): Boolean = inlineObject() != null || inlineItemObject() != null

    /**
     * The inline string enum of this schema, of its array items or of its map values, to generate as the class
     * [ApiModel.getClassName] refers to when it is called with the same [name].
     */
    private fun SchemaOrReference.inlineEnum(name: String): ModelSpec.EnumSpec? {
        val schema = this as? Schema ?: return null
        return when (schema.firstApiType) {
            ApiSchemaType.STRING -> {
                schema.enum
                    ?.takeIf { it.isNotEmpty() }
                    ?.let { values -> ModelSpec.EnumSpec(inlineTypeName(name), values.mapNotNull { it.contentOrNull }) }
            }

            ApiSchemaType.ARRAY -> {
                schema.items?.inlineEnum(name)
            }

            ApiSchemaType.OBJECT -> {
                (schema.additionalProperties as? SchemaOrReference)?.inlineEnum(name)
            }

            else -> {
                null
            }
        }
    }

    /** The model of an inline object: a component schema with the same [name] is not related to it. */
    private fun buildInlineModel(
        name: String,
        schema: Schema,
        apiModel: ApiModel,
        configuration: ApiGeneratorConfiguration,
    ): ModelSpec = buildModelSpecFromSchema(name, schema, apiModel, configuration, componentName = null)

    /** True when the body of this response, or the items of its JSON sequence, are an inline object or enum. */
    private fun Response.hasInlineModel(apiModel: ApiModel): Boolean =
        (structuredSchema(apiModel) ?: jsonSequenceItem(apiModel)?.itemSchema)?.let {
            it.inlineObject() != null || it.inlineItemObject() != null || it.inlineEnum("") != null
        } == true

    /** The type of [schema] and its inline model, named [name], or [itemName] for the object of the items of an array or a map. */
    private fun buildNestedType(
        schema: SchemaOrReference,
        name: String,
        apiModel: ApiModel,
        configuration: ApiGeneratorConfiguration,
        itemName: String = name,
    ): NestedType {
        val inlineObject = schema.inlineObject()
        val inlineItem = schema.inlineItemObject()
        return when {
            inlineObject != null -> {
                NestedType(DomainTypeSpec.InlineTypeSpec(name), buildInlineModel(name, inlineObject, apiModel, configuration))
            }

            inlineItem != null -> {
                NestedType(
                    apiModel.getClassName(itemName, schema).toDomainType(configuration.resolvedModelPackage),
                    buildInlineModel(inlineTypeName(itemName), inlineItem, apiModel, configuration),
                )
            }

            else -> {
                NestedType(
                    apiModel.getClassName(name, schema).toDomainType(configuration.resolvedModelPackage),
                    schema.inlineEnum(name),
                )
            }
        }
    }

    /**
     * The schema of the JSON or YAML body of this response: the first of [STRUCTURED_RESPONSE_MEDIA_TYPES] with a schema,
     * else the first `application/<name>+json` media type with a schema (e.g. `application/problem+json`),
     * which the Ktor JSON converter also reads.
     */
    private fun Response.structuredSchema(apiModel: ApiModel): SchemaOrReference? {
        val content = apiModel.resolveContent(responseContent) ?: return null
        return STRUCTURED_RESPONSE_MEDIA_TYPES.firstNotNullOfOrNull { content[MediaType(it)]?.schema }
            ?: content.entries.firstNotNullOfOrNull { [mediaType, mediaTypeObject] ->
                mediaTypeObject.schema?.takeIf { mediaType.value.normalizedMediaType().isJsonSuffixMediaType() }
            }
    }

    private fun String.normalizedMediaType(): String = substringBefore(';').trim().lowercase()

    private fun String.isJsonSuffixMediaType(): Boolean = startsWith("application/") && endsWith("+json")

    // Resolves the body type of a response from its declared media types:
    // - JSON / YAML / wildcard with a schema -> the schema type (ByteArray for a string/binary schema)
    // - JSON sequence (NDJSON, JSON Lines, json-seq) with an item schema -> a list of the item type
    // - text media types (text/plain, text/csv, ...) -> String
    // - any other non-JSON media type (application/octet-stream, images, application/pdf, ...) -> ByteArray
    // - an inline object schema with properties, or an inline enum, even in an array or a map -> a model nested in the
    //   client interface
    private fun resolveResponseBody(
        response: Response,
        inlineModelName: String,
        apiModel: ApiModel,
        configuration: ApiGeneratorConfiguration,
    ): ResponseBody {
        val content = response.responseContent ?: return ResponseBody(null)
        val itemModelName = inlineModelName.removeSuffix("Body") + "Item"
        val schema = response.structuredSchema(apiModel)
        if (schema != null) {
            if (apiModel.isBinarySchema(schema)) return ResponseBody(DomainTypeSpec.BinaryTypeSpec())
            (val type, val inlineModel) = buildNestedType(schema, inlineModelName, apiModel, configuration, itemModelName)
            return ResponseBody(type, inlineModel = inlineModel)
        }
        val sequence = response.jsonSequenceItem(apiModel)
        if (sequence != null) {
            (val type, val inlineModel) = buildNestedType(sequence.itemSchema, itemModelName, apiModel, configuration)
            return ResponseBody(
                type = DomainTypeSpec.ListTypeSpec(type),
                contentTypes = listOf(sequence.mediaType),
                inlineModel = inlineModel,
                isJsonSequence = true,
            )
        }
        val mediaTypes = content.keys.map { it.value.normalizedMediaType() }
        val rawMediaTypes = mediaTypes.filter { it.isRawMediaType() }.distinct()
        return when {
            rawMediaTypes.isNotEmpty() && rawMediaTypes.all { it.startsWith("text/") } -> {
                ResponseBody(DomainTypeSpec.PrimitiveSpec(DomainTypeSpec.PrimitiveSpec.KindSpec.STRING), rawMediaTypes)
            }

            rawMediaTypes.isNotEmpty() -> {
                ResponseBody(DomainTypeSpec.BinaryTypeSpec(), rawMediaTypes)
            }

            else -> {
                if (mediaTypes.any { it != SSE_MEDIA_TYPE }) {
                    logger.warn { "Unknown media type for: $response - do not parse response" }
                }
                ResponseBody(null)
            }
        }
    }

    private fun ApiModel.isBinarySchema(schemaOrReference: SchemaOrReference): Boolean {
        val resolved = resolveSchema(schemaOrReference) ?: schemaOrReference as? Schema
        return resolved?.firstApiType == ApiSchemaType.STRING && resolved.format == "binary"
    }

    /**
     * A media type read or sent as raw text or bytes: not structured (JSON/YAML), not a wildcard and not SSE.
     */
    private fun String.isRawMediaType(): Boolean =
        isNotEmpty() &&
            this !in STRUCTURED_RESPONSE_MEDIA_TYPES &&
            this != SSE_MEDIA_TYPE &&
            !endsWith("+json") &&
            !endsWith("+yaml")

    private fun buildModelSpecs(
        apiModel: ApiModel,
        configuration: ApiGeneratorConfiguration,
    ): List<ModelSpec> {
        val specs = mutableListOf<ModelSpec>()
        apiModel.schemas.forEach { [name, schema] ->
            val spec =
                if (apiModel.isInlinedSchema(name, schema)) {
                    // Only the inline enum of its items or of its values is generated.
                    (schema as SchemaOrReference).inlineItemObject()?.let { buildInlineModel(name, it, apiModel, configuration) }
                        ?: schema.inlineEnum(name)?.copy(name = name)
                } else {
                    buildModelSpecFromSchema(name, schema, apiModel, configuration)
                }
            spec?.let { specs.add(it) }
        }
        (apiModel.requestBodySealedParents.keys + apiModel.responseSealedParents.keys).forEach { name ->
            specs.add(
                ModelSpec.SealedClassSpec(
                    name = name,
                    discriminatorPropertyName = apiModel.sealedSchema(name)?.discriminatorPropertyName,
                ),
            )
        }
        return apiModel.withSubtypeHints(specs, configuration.resolvedModelPackage)
    }

    internal fun buildModelSpecFromSchema(
        name: String,
        schema: Schema,
        apiModel: ApiModel,
        configuration: ApiGeneratorConfiguration,
        componentName: String? = name,
    ): ModelSpec {
        if (componentName in apiModel.allOfOnlySchemas) {
            return buildInterfaceSpec(name, schema, apiModel, configuration)
        }

        val oneOfRefs = schema.oneOfSchemas?.filterIsInstance<Reference>()
        if (oneOfRefs != null && oneOfRefs.size >= 2) {
            return ModelSpec.SealedClassSpec(
                name = name,
                discriminatorPropertyName = schema.discriminatorPropertyName,
                sealedParentNames = apiModel.sealedSubTypes[componentName].orEmpty().filter { it != name },
            )
        }

        val interfaceParentNames = apiModel.interfaceParentNames(schema)
        val interfaceProperties = interfaceProperties(interfaceParentNames, apiModel, configuration)
        val allOfParts = apiModel.allOfParts(schema)
        val effectiveSchema = mergeParts(schema, allOfParts)
        val discriminators = apiModel.parentDiscriminators(componentName)

        val properties =
            buildModelProperties(effectiveSchema, apiModel, configuration)
                .map { prop -> interfaceProperties[prop.originalName]?.let { prop.overriding(it) } ?: prop }
                .map { prop -> if (prop.originalName in discriminators) prop.copy(isDefaultSent = true) else prop }

        val additionalProperties =
            buildAdditionalProperties(allOfParts + schema, effectiveSchema, properties, componentName, apiModel, configuration)

        // An inline object without declared property is typed as a map, not as a class.
        val isEnum = !effectiveSchema.enum.isNullOrEmpty()
        val hasProperties = properties.isNotEmpty() || (additionalProperties != null && componentName != null && !isEnum)

        return when {
            !hasProperties && !isEnum -> {
                val sealedParentNames = apiModel.sealedSubTypes[componentName].orEmpty()
                val discriminatorValue = componentName?.let { apiModel.discriminatorValue(it) }
                ModelSpec.ObjectSpec(
                    name = name,
                    sealedParentNames = sealedParentNames,
                    discriminatorValue = discriminatorValue,
                )
            }

            !hasProperties -> {
                val enumValues =
                    effectiveSchema.enum.orEmpty().mapNotNull { e ->
                        e.contentOrNull
                    }
                ModelSpec.EnumSpec(name = name, values = enumValues)
            }

            effectiveSchema.discriminatorPropertyName != null -> {
                ModelSpec.AliasSpec(name = name)
            }

            else -> {
                val sealedParentNames = apiModel.sealedSubTypes[componentName].orEmpty()
                val discriminatorValue = componentName?.let { apiModel.discriminatorValue(it) }
                ModelSpec.DataClassSpec(
                    name = name,
                    properties = properties,
                    sealedParentNames = sealedParentNames,
                    discriminatorValue = discriminatorValue,
                    interfaceParentNames = interfaceParentNames,
                    additionalProperties = additionalProperties,
                )
            }
        }
    }

    /**
     * The map of the properties that [parts], the schemas of a class, explicitly accept without declaring them. Its values can be
     * any JSON when several parts give them different types.
     */
    private fun buildAdditionalProperties(
        parts: List<Schema>,
        effectiveSchema: Schema,
        properties: List<ModelPropertySpec>,
        componentName: String?,
        apiModel: ApiModel,
        configuration: ApiGeneratorConfiguration,
    ): AdditionalPropertiesSpec? {
        val openParts = parts.filter { it.acceptsAdditionalProperties }
        val typedParts = openParts.filter { it.additionalProperties !is BooleanValue }.distinctBy { it.additionalProperties }
        val part = typedParts.firstOrNull() ?: openParts.firstOrNull() ?: return null
        val mapSchema = part.additionalPropertiesSchema(acceptsAnyValue = typedParts.size != 1) as SchemaOrReference
        val declaredNames = effectiveSchema.properties.orEmpty().keys
        val usedNames = declaredNames + properties.map { it.camelCaseName }
        val names = sequenceOf(ADDITIONAL_PROPERTIES_NAME) + generateSequence(2) { it + 1 }.map { ADDITIONAL_PROPERTIES_NAME + it }
        val name = names.first { it !in usedNames }
        val property = ApiClassProperty(initialName = name, type = apiModel.getClassName(name, mapSchema), apiModel = mapSchema)
        val discriminators = apiModel.parentDiscriminators(componentName)
        return AdditionalPropertiesSpec(
            property = buildModelProperty(property, apiModel, configuration).copy(isEnum = false, schemaDefaultValue = EMPTY_MAP),
            knownNames = declaredNames + discriminators,
            discriminatorNames = discriminators.toSet() - declaredNames,
        )
    }

    /** The names of the discriminators of the sealed parents of the component schema [componentName]. */
    private fun ApiModel.parentDiscriminators(componentName: String?): List<String> =
        sealedSubTypes[componentName].orEmpty().mapNotNull { sealedSchema(it)?.discriminatorPropertyName }

    /** The schemas of the `allOf` of [schema] that are generated as interfaces. */
    private fun ApiModel.interfaceParentNames(schema: Schema): List<String> =
        schema.allOf.orEmpty().mapNotNull { part -> (part as? Reference)?.refClassName?.takeIf { it in allOfOnlySchemas } }

    /** The interface only declares the properties that it adds to the ones of its parents, or that it declares again. */
    private fun buildInterfaceSpec(
        name: String,
        schema: Schema,
        apiModel: ApiModel,
        configuration: ApiGeneratorConfiguration,
    ): ModelSpec.InterfaceSpec {
        val parentNames = apiModel.interfaceParentNames(schema)
        val inheritedProperties = interfaceProperties(parentNames, apiModel, configuration)
        val ownParts =
            schema.allOf
                .orEmpty()
                .filterNot { (it as? Reference)?.refClassName in parentNames }
                .mapNotNull { apiModel.resolveSchema(it) }
                .flatMap { apiModel.allOfParts(it) + it }
        val properties =
            buildModelProperties(mergeParts(schema, ownParts), apiModel, configuration)
                .map { property -> inheritedProperties[property.originalName]?.let { property.overriding(it) } ?: property }
        return ModelSpec.InterfaceSpec(name = name, properties = properties, interfaceParentNames = parentNames)
    }

    /** The properties of the interfaces [names] and of their parents, by name. Their inline types refer to the declaring interface. */
    private fun interfaceProperties(
        names: List<String>,
        apiModel: ApiModel,
        configuration: ApiGeneratorConfiguration,
        visited: Set<String> = emptySet(),
    ): Map<String, ModelPropertySpec> =
        names
            .filterNot { it in visited }
            .mapNotNull { name -> apiModel.schemas[name]?.let { name to it } }
            .fold(emptyMap()) { properties, [name, schema] ->
                val spec = buildInterfaceSpec(name, schema, apiModel, configuration)
                properties +
                    interfaceProperties(spec.interfaceParentNames, apiModel, configuration, visited + name) +
                    spec.properties.associate { it.originalName to it.copy(type = it.type.withInlineOwner(name)) }
            }

    /** [schema] with the properties of [parts]. */
    private fun mergeParts(
        schema: Schema,
        parts: List<Schema>,
    ): Schema {
        if (parts.isEmpty()) return schema
        val properties = schema.properties.orEmpty() + parts.flatMap { it.properties?.entries.orEmpty() }.associate { it.key to it.value }
        val required = (schema.required.orEmpty() + parts.flatMap { it.required.orEmpty() }).distinct()
        return buildEffectiveSchema(schema, properties, required)
    }

    /**
     * This property as an override of [interfaceProperty]. A class nested in the implementation is not a subtype of the
     * type of the interface: when one of them is an inline type, the type of the interface is used.
     */
    private fun ModelPropertySpec.overriding(interfaceProperty: ModelPropertySpec): ModelPropertySpec {
        if (!type.hasInlineType() && !interfaceProperty.type.hasInlineType()) return copy(isOverride = true)
        val isNullable = type.nullable && interfaceProperty.type.nullable
        return copy(
            type = if (isNullable) interfaceProperty.type else interfaceProperty.type.asNonNullable(),
            isEnum = interfaceProperty.isEnum,
            schemaDefaultValue =
                if (isEnum == interfaceProperty.isEnum) schemaDefaultValue else interfaceProperty.schemaDefaultValue,
            nestedModels = emptyList(),
            isOverride = true,
        )
    }

    private fun DomainTypeSpec.hasInlineType(): Boolean =
        when (this) {
            is DomainTypeSpec.InlineTypeSpec -> true
            is DomainTypeSpec.ListTypeSpec -> element.hasInlineType()
            is DomainTypeSpec.SetTypeSpec -> element.hasInlineType()
            is DomainTypeSpec.MapTypeSpec -> value.hasInlineType()
            else -> false
        }

    /** This type with its inline types declared by the model [owner], to reference them from another model. */
    private fun DomainTypeSpec.withInlineOwner(owner: String): DomainTypeSpec =
        when (this) {
            is DomainTypeSpec.InlineTypeSpec -> copy(owner = this.owner ?: owner)
            is DomainTypeSpec.ListTypeSpec -> copy(element = element.withInlineOwner(owner))
            is DomainTypeSpec.SetTypeSpec -> copy(element = element.withInlineOwner(owner))
            is DomainTypeSpec.MapTypeSpec -> copy(value = value.withInlineOwner(owner))
            else -> this
        }

    @Suppress("UNCHECKED_CAST")
    private fun buildEffectiveSchema(
        original: Schema,
        mergedProperties: Map<String, SchemaOrReference>,
        mergedRequired: List<String>,
    ): Schema =
        when (original) {
            is community.flock.kotlinx.openapi.bindings.OpenAPIV30Schema -> {
                original.copy(
                    properties = mergedProperties as Map<String, community.flock.kotlinx.openapi.bindings.OpenAPIV30SchemaOrReference>,
                    required = mergedRequired,
                )
            }

            is community.flock.kotlinx.openapi.bindings.OpenAPIV31Schema -> {
                original.copy(
                    properties = mergedProperties as Map<String, community.flock.kotlinx.openapi.bindings.OpenAPIV31SchemaOrReference>,
                    required = mergedRequired,
                )
            }

            is community.flock.kotlinx.openapi.bindings.OpenAPIV32Schema -> {
                original.copy(
                    properties = mergedProperties as Map<String, community.flock.kotlinx.openapi.bindings.OpenAPIV32SchemaOrReference>,
                    required = mergedRequired,
                )
            }

            else -> {
                original
            }
        }

    private fun buildModelProperties(
        schema: Schema,
        apiModel: ApiModel,
        configuration: ApiGeneratorConfiguration,
    ): List<ModelPropertySpec> {
        val properties = schema.properties.orEmpty()
        val fieldNames = propertyFieldNames(properties.keys)
        return properties
            .filterValues { (it as? Schema)?.isDeprecated != true }
            .map { [name, property] -> apiModel.getClassProperty(name, property, schema).copy(camelCaseName = fieldNames.getValue(name)) }
            .sortedBy { it.camelCaseName }
            .map { buildModelProperty(it, apiModel, configuration) }
    }

    private fun buildModelProperty(
        property: ApiClassProperty,
        apiModel: ApiModel,
        configuration: ApiGeneratorConfiguration,
    ): ModelPropertySpec {
        val schema = property.asSchema
        val inlineEnum = property.apiModel.inlineEnum(property.initialName)
        val nestedObjectName =
            property.camelCaseName
                .capitalize()
                .takeIf { schema?.firstApiType == ApiSchemaType.OBJECT && !schema.properties.isNullOrEmpty() }
        val inlineItem = property.apiModel.inlineItemObject()
        val nestedModel =
            when {
                schema != null && nestedObjectName != null -> buildInlineModel(nestedObjectName, schema, apiModel, configuration)
                inlineItem != null -> buildInlineModel(inlineTypeName(property.initialName), inlineItem, apiModel, configuration)
                else -> inlineEnum
            }
        val type =
            nestedObjectName
                ?.let { DomainTypeSpec.InlineTypeSpec(it, isEnum = false, nullable = property.type.isNullable) }
                ?: property.type.toDomainType(configuration.resolvedModelPackage)
        val defaultValue = schema?.default as? JsonPrimitive
        // `_links` gives a property and a nested class with the same name, `Links`, which Kotlin does not accept. So does a name that
        // starts with a digit, or with a letter of an alphabet without capitals.
        val nestedName = nestedModel?.name
        val fieldName =
            property.camelCaseName
                .let { if (it == nestedName) it.uncapitalize() else it }
                .let { if (it == nestedName) "${it}Value" else it }

        val defaultLiteral = defaultValue?.let { propertyDefaultLiteral(it, property.type, schema.enumValues) }
        // Null is sent when it is not the default value. A `JsonElement` can be the null of JSON.
        val isNullAlreadySent = type is DomainTypeSpec.JsonTypeSpec || (defaultLiteral != null && defaultLiteral != "null")

        return ModelPropertySpec(
            originalName = property.initialName,
            camelCaseName = fieldName,
            type = type,
            needsSerialName = property.needsSerialName || fieldName != property.initialName,
            isEnum = inlineEnum != null || (property.asReference != null && apiModel.isEnum(property)),
            schemaDefaultValue = defaultLiteral,
            nestedModels = listOfNotNull(nestedModel),
            isRequired = property.isRequired,
            isDefaultSent = schema?.isConstantWithDefault == true && !schema.isReadOnlyOrWriteOnly,
            isExplicitNull = configuration.explicitNull && property.isOptionalNullable && !isNullAlreadySent,
        )
    }

    private data class ParsedSseEvent(
        val event: SseEventSpec,
        val inlineModel: ModelSpec?,
    )

    /**
     * The kinds of events described by the `itemSchema` of the `text/event-stream` success response (OpenAPI 3.2): one per
     * `oneOf` (or `anyOf`) variant, else one for the whole schema. The properties of the item schema apply to every variant.
     */
    private fun buildSseEvents(
        operation: community.flock.kotlinx.openapi.bindings.Operation,
        operationName: String,
        apiModel: ApiModel,
        configuration: ApiGeneratorConfiguration,
    ): List<ParsedSseEvent> {
        val itemSchemaOrReference = operation.sseItemSchema(apiModel) ?: return emptyList()
        val itemSchema = apiModel.resolveSchema(itemSchemaOrReference) ?: itemSchemaOrReference as? Schema ?: return emptyList()
        val variants =
            (itemSchema.oneOfSchemas ?: itemSchema.anyOfSchemas)
                ?.mapNotNull { apiModel.resolveSchema(it) ?: it as? Schema }
                ?: listOf(itemSchema)
        val events = mutableListOf<ParsedSseEvent>()
        val namedProperties =
            variants.map { variant ->
                val properties = itemSchema.properties.orEmpty() + variant.properties.orEmpty()
                properties[SSE_EVENT_FIELD]?.let { apiModel.resolveSchema(it) ?: it as? Schema }?.singleStringValue() to properties
            }
        val classNames = sseEventClassNames(namedProperties.map { it.first }.distinct())
        namedProperties.forEach { [eventName, properties] ->
            if (events.any { it.event.eventName == eventName }) {
                logger.warn { "Event kind '${eventName ?: "default"}' of $operationName is declared twice - ignored" }
            } else {
                val dataName = operationName + classNames.getValue(eventName) + "Data"
                events += buildSseEvent(eventName, properties[SSE_DATA_FIELD], dataName, apiModel, configuration)
            }
        }
        return events
    }

    private fun buildSseEvent(
        eventName: String?,
        dataSchemaOrReference: SchemaOrReference?,
        dataName: String,
        apiModel: ApiModel,
        configuration: ApiGeneratorConfiguration,
    ): ParsedSseEvent {
        val jsonSchema = dataSchemaOrReference?.let { apiModel.sseJsonDataSchema(it) }
        if (jsonSchema == null) {
            return ParsedSseEvent(
                SseEventSpec(eventName, DomainTypeSpec.PrimitiveSpec(DomainTypeSpec.PrimitiveSpec.KindSpec.STRING), false),
                null,
            )
        }
        (val type, val inlineModel) = buildNestedType(jsonSchema, dataName, apiModel, configuration)
        return ParsedSseEvent(SseEventSpec(eventName, type, isJsonData = true), inlineModel)
    }

    /**
     * The schema of the JSON value encoded in the `data` field of an event: its `contentSchema` when its `contentMediaType`
     * is JSON (or undeclared), else the schema itself when it is not a string (an object, an array, a number...).
     * Null when `data` is raw text.
     */
    private fun ApiModel.sseJsonDataSchema(dataSchemaOrReference: SchemaOrReference): SchemaOrReference? {
        val dataSchema = resolveSchema(dataSchemaOrReference) ?: dataSchemaOrReference as? Schema ?: return null
        val contentSchema = dataSchema.encodedContentSchema
        val contentMediaType = dataSchema.encodedContentMediaType?.normalizedMediaType()
        return when {
            contentSchema != null -> {
                contentSchema.takeIf {
                    contentMediaType == null || contentMediaType == JSON_MEDIA_TYPE || contentMediaType.isJsonSuffixMediaType()
                }
            }

            dataSchema.firstApiType != null && dataSchema.firstApiType != ApiSchemaType.STRING -> {
                dataSchemaOrReference
            }

            else -> {
                dataSchemaOrReference.takeIf { !dataSchema.properties.isNullOrEmpty() }
            }
        }
    }

    /** The only value of this schema: its `const`, or the single value of its `enum`. */
    private fun Schema.singleStringValue(): String? = (constValue as? JsonPrimitive)?.contentOrNull ?: enum?.singleOrNull()?.contentOrNull

    /** The `itemSchema` of the `text/event-stream` content of the first success response that declares one. */
    private fun community.flock.kotlinx.openapi.bindings.Operation.sseItemSchema(apiModel: ApiModel): SchemaOrReference? =
        responses
            ?.filterKeys { it.value.toIntOrNull() in 200..299 }
            ?.values
            ?.firstNotNullOfOrNull { response ->
                apiModel
                    .resolveContent(apiModel.resolveResponse(response)?.responseContent)
                    ?.entries
                    ?.firstOrNull { it.key.value.normalizedMediaType() == SSE_MEDIA_TYPE }
                    ?.value
                    ?.itemSchema
            }

    private fun isSseOperation(
        operation: community.flock.kotlinx.openapi.bindings.Operation,
        apiModel: ApiModel,
    ): Boolean {
        val responses = operation.responses ?: return false
        return responses.entries.any { (key, value) ->
            val code = key.value.toIntOrNull() ?: return@any false
            if (code !in 200..299) return@any false
            apiModel.resolveResponse(value)?.responseContent?.containsKey(MediaType(SSE_MEDIA_TYPE)) == true
        }
    }
}

private fun renameModelSpec(
    model: ModelSpec,
    newName: String,
): ModelSpec =
    when (model) {
        is ModelSpec.EnumSpec -> model.copy(name = newName)
        is ModelSpec.DataClassSpec -> model.copy(name = newName)
        is ModelSpec.ObjectSpec -> model.copy(name = newName)
        is ModelSpec.SealedClassSpec -> model.copy(name = newName)
        is ModelSpec.AliasSpec -> model.copy(name = newName)
        is ModelSpec.InterfaceSpec -> model.copy(name = newName)
    }
