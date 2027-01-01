package org.litote.openapi.ktor.client.generator.adapter.parser

import com.squareup.kotlinpoet.BOOLEAN
import com.squareup.kotlinpoet.ClassName
import com.squareup.kotlinpoet.DOUBLE
import com.squareup.kotlinpoet.FLOAT
import com.squareup.kotlinpoet.INT
import com.squareup.kotlinpoet.LIST
import com.squareup.kotlinpoet.LONG
import com.squareup.kotlinpoet.MAP
import com.squareup.kotlinpoet.ParameterizedTypeName
import com.squareup.kotlinpoet.ParameterizedTypeName.Companion.parameterizedBy
import com.squareup.kotlinpoet.SET
import com.squareup.kotlinpoet.TypeName
import com.squareup.kotlinpoet.asClassName
import community.flock.kotlinx.openapi.bindings.BooleanValue
import community.flock.kotlinx.openapi.bindings.Header
import community.flock.kotlinx.openapi.bindings.HeaderOrReference
import community.flock.kotlinx.openapi.bindings.MediaType
import community.flock.kotlinx.openapi.bindings.MediaTypeObject
import community.flock.kotlinx.openapi.bindings.MediaTypeObjectOrReference
import community.flock.kotlinx.openapi.bindings.OpenAPIV3
import community.flock.kotlinx.openapi.bindings.OpenAPIV3Model
import community.flock.kotlinx.openapi.bindings.Operation
import community.flock.kotlinx.openapi.bindings.Parameter
import community.flock.kotlinx.openapi.bindings.ParameterOrReference
import community.flock.kotlinx.openapi.bindings.Reference
import community.flock.kotlinx.openapi.bindings.RequestBody
import community.flock.kotlinx.openapi.bindings.RequestBodyOrReference
import community.flock.kotlinx.openapi.bindings.Response
import community.flock.kotlinx.openapi.bindings.ResponseOrReference
import community.flock.kotlinx.openapi.bindings.Schema
import community.flock.kotlinx.openapi.bindings.SchemaOrReference
import community.flock.kotlinx.openapi.bindings.Server
import io.github.oshai.kotlinlogging.KotlinLogging
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
import org.litote.openapi.ktor.client.generator.AnyOfMode
import org.litote.openapi.ktor.client.generator.ApiGeneratorConfiguration
import org.litote.openapi.ktor.client.generator.domain.OperationMetaSpec
import org.litote.openapi.ktor.client.generator.domain.SecuritySchemeSpec
import org.litote.openapi.ktor.client.generator.domain.uniqueIn
import org.litote.openapi.ktor.client.generator.shared.capitalize
import org.litote.openapi.ktor.client.generator.shared.ensureEndsWith
import org.litote.openapi.ktor.client.generator.shared.snakeToCamelCase
import org.litote.openapi.ktor.client.generator.shared.toOrNull
import java.nio.file.Files
import java.nio.file.Path
import org.yaml.snakeyaml.Yaml as SnakeYaml

internal class ApiModel private constructor(
    val model: OpenAPIV3Model,
    val configuration: ApiGeneratorConfiguration,
) {
    internal companion object {
        private val logger = KotlinLogging.logger {}

        /** The URL of the server when the document declares none. */
        private const val ROOT_SERVER_URL = "/"
        private const val DEFAULT_SERVER_URL = "http://localhost:8080/"
        private val openApiParser = OpenAPIV3(Json { ignoreUnknownKeys = true })

        /**
         * The names that a security scheme parameter must not shadow: the parameters of the generated `ClientConfiguration`,
         * and the names that its functions and default values use (a `url` parameter of `defaultHttpClientConfig` would
         * hide the `url` of `defaultRequest`).
         */
        private val RESERVED_CONFIGURATION_PARAMETERS: Set<String> =
            setOf(
                "serverVariables",
                "baseUrl",
                "logLevel",
                "userAgent",
                "engine",
                "json",
                "httpClientAuthorization",
                "httpClientConfig",
                "client",
                "exceptionLogger",
                // the parameters of the generated `authenticate`, `hasCredentials` and `addCredentials` functions
                "request",
                "requirements",
                "scheme",
                // the names called in the body of the generated functions and default values
                "addCookie",
                "addCredentials",
                "agent",
                "authenticate",
                "defaultHttpClientConfig",
                "defaultRequest",
                "hasCredentials",
                "ignoreUnknownKeys",
                "install",
                "level",
                "printStackTrace",
                "register",
                "sanitizeHeader",
                "serverUrl",
                "setHeader",
                "url",
            )

        /**
         * The spec of the scheme [schemeName], whose parameter name gets a `Credential` suffix (then a number) when one of
         * its [parameterNames] is already in [usedParamNames]. Null when it is not supported.
         * The modules are not taken into account, so that the enum constants are the same in every subproject:
         * the renderer renames a property that clashes with a module parameter (`additionalStringParameters`).
         */
        private fun ApiSecurityScheme.toUniqueSpec(
            schemeName: String,
            usedParamNames: Set<String>,
        ): SecuritySchemeSpec? {
            val base = securitySchemeParamName(schemeName)
            // an unsupported scheme gives null for every candidate: the first one is returned
            return generateSequence(1) { it + 1 }
                .map { index ->
                    val candidate =
                        when (index) {
                            1 -> base
                            2 -> "${base}Credential"
                            else -> "${base}Credential$index"
                        }
                    toSpec(schemeName, candidate)
                }.first { spec -> spec == null || spec.parameterNames.none { it.lowercase() in usedParamNames } }
        }

        /**
         * The names used by a scheme: its credential parameters, and its [SecuritySchemeSpec.paramName], from which the
         * name of its enum constant is derived (an HTTP Basic scheme `basic` has no `basic` parameter but a `BASIC` constant).
         */
        private val SecuritySchemeSpec.parameterNames: Set<String>
            get() = credentialParamNames.toSet() + paramName

        internal fun parseOpenApiFile(configuration: ApiGeneratorConfiguration): ApiModel {
            val openApiFile = configuration.openApiFile
            logger.debug { "Parsing $openApiFile" }
            val rawContent = Files.readString(Path.of(openApiFile))
            val documentContent =
                if (openApiFile.endsWith(".yaml", ignoreCase = true) ||
                    openApiFile.endsWith(
                        ".yml",
                        ignoreCase = true,
                    )
                ) {
                    yamlToJson(rawContent)
                } else {
                    rawContent
                }
            val jsonContent = declareAnySchemas(removeUnsupportedSecuritySchemes(documentContent))

            val simplifiedContent =
                liftAdditionalProperties(simplifyNullableVariants(normalizeSchemaReferences(inlinePathParameters(jsonContent))))
            val unionContent = declareSealedUnions(simplifiedContent, includesAnyOf = configuration.anyOfMode == AnyOfMode.SEALED)
            val normalizedContent = declareInlineVariants(unionContent)
            return ApiModel(openApiParser.decodeFromString(normalizedContent), configuration)
        }

        private fun yamlToJson(yamlContent: String): String {
            val snakeYaml = SnakeYaml()
            val parsed = snakeYaml.load<Any>(yamlContent)
            return Json.encodeToString(JsonElement.serializer(), anyToJsonElement(parsed))
        }

        private fun anyToJsonElement(obj: Any?): JsonElement =
            when (obj) {
                null -> {
                    JsonNull
                }

                is Map<*, *> -> {
                    kotlinx.serialization.json.JsonObject(
                        obj.entries.associate { [k, v] -> k.toString() to anyToJsonElement(v) },
                    )
                }

                is List<*> -> {
                    JsonArray(obj.map { anyToJsonElement(it) })
                }

                is Boolean -> {
                    JsonPrimitive(obj)
                }

                is Number -> {
                    JsonPrimitive(obj)
                }

                is String -> {
                    JsonPrimitive(obj)
                }

                else -> {
                    JsonPrimitive(obj.toString())
                }
            }
    }

    val outputDirectory: String get() = configuration.outputDirectory

    /** The first server of the specification, unless its URL is relative. */
    private val firstServer: Server? =
        model.apiServers?.firstOrNull()?.takeIf { server ->
            val isAbsolute = server.url.contains("://")
            if (!isAbsolute) {
                logger.warn { "Relative server URL is not supported: ${server.url} - $DEFAULT_SERVER_URL is used" }
            }
            isAbsolute
        }

    /** The URL of the first server: a template when it has [serverVariables]. */
    val serverUrl: String = firstServer?.url?.ensureEndsWith("/") ?: DEFAULT_SERVER_URL

    /** The default value of each variable of [serverUrl], by name. */
    val serverVariables: Map<String, String> =
        firstServer
            ?.variables
            .orEmpty()
            .mapNotNull { [name, variable] ->
                val defaultValue = (variable.default as? JsonPrimitive)?.contentOrNull
                if (defaultValue == null) {
                    logger.warn { "Server variable without default value: $name - ignored" }
                    null
                } else {
                    name to defaultValue
                }
            }.toMap()

    /** The operations to generate, by tag: the ones kept by the operation filter that are not `deprecated`. */
    val pathsByTags: Map<String, List<ApiOperation>> =
        model.paths
            .orEmpty()
            .entries
            .asSequence()
            .flatMap { [path, item] ->
                listOfNotNull(
                    "get" toOrNull item.get,
                    "put" toOrNull item.put,
                    "post" toOrNull item.post,
                    "delete" toOrNull item.delete,
                    "options" toOrNull item.options,
                    "head" toOrNull item.head,
                    "patch" toOrNull item.patch,
                    "trace" toOrNull item.trace,
                ).asSequence()
                    .flatMap { [method, operation] ->
                        (
                            operation
                                .tags
                                .takeUnless { it.isNullOrEmpty() }
                                ?: listOf("")
                        ).asSequence()
                            .filterNotNull()
                            .distinct()
                            .map { it to ApiOperation(path.value, method, operation) }
                    }
            }.filter { [_, operation] -> operation.operation.deprecated != true }
            .filter { [_, operation] ->
                val meta =
                    OperationMetaSpec(
                        path = operation.path,
                        method = operation.method,
                        tags =
                            operation.operation.tags
                                .orEmpty()
                                .filterNotNull(),
                    )
                configuration.operationFilter(meta)
            }.groupBy(keySelector = { it.first }, valueTransform = { it.second })

    /** Operations of [pathsByTags], once each even when they have several tags. */
    private val filteredOperations: List<Operation> =
        pathsByTags
            .values
            .flatten()
            .distinctBy { (val path, val method) -> path to method }
            .map { it.operation }

    /**
     * The operations that declare another server than the one of the document, by URL of this server. The servers of an operation
     * replace the ones of its path.
     */
    val ignoredServers: Map<String, List<String>> by lazy {
        val documentUrl = model.apiServers.mainUrl() ?: ROOT_SERVER_URL
        val pathServers =
            model.paths
                .orEmpty()
                .entries
                .associate { [path, item] -> path.value to item.servers.mainUrl() }
        pathsByTags
            .values
            .flatten()
            .distinctBy { (val path, val method) -> path to method }
            .mapNotNull { (val path, val method, val operation) ->
                val url = operation.servers.mainUrl() ?: pathServers[path]
                url?.takeIf { it != documentUrl }?.let { it to "$method $path" }
            }.groupBy({ it.first }, { it.second })
    }

    private fun List<Server>?.mainUrl(): String? = this?.firstOrNull()?.url?.let { if (it == ROOT_SERVER_URL) it else it.trimEnd('/') }

    val schemaParentMap: Map<String, Set<String>> =
        model.componentSchemas
            ?.mapValues { [_, v] -> v.allReferences().map { it.refClassName }.toSet() }
            ?: emptyMap()

    /** The inline `oneOf` schemas of the request bodies, by name of the sealed interface generated for them. */
    private val requestBodySealedSchemas: Map<String, Schema> =
        filteredOperations
            .mapNotNull { op ->
                val opId = op.operationId?.toKotlinName() ?: return@mapNotNull null
                val schema =
                    op.requestBody
                        ?.let(::resolveRequestBody)
                        ?.let { resolveContent(it.content) }
                        ?.values
                        ?.firstOrNull()
                        ?.schema as? Schema
                        ?: return@mapNotNull null
                val refs = schema.oneOfSchemas?.filterIsInstance<Reference>() ?: return@mapNotNull null
                if (refs.size < 2) return@mapNotNull null
                val sealedName = "${opId.snakeToCamelCase().capitalize()}Request"
                sealedName to schema
            }.toMap()

    internal val requestBodySealedParents: Map<String, List<String>> =
        requestBodySealedSchemas.mapValues { [_, schema] ->
            schema.oneOfSchemas
                .orEmpty()
                .filterIsInstance<Reference>()
                .map { it.refClassName }
        }

    internal val responseSealedParents: Map<String, List<String>> =
        filteredOperations
            .mapNotNull { op ->
                val opId = op.operationId?.toKotlinName() ?: return@mapNotNull null
                val refs =
                    op.responses?.values?.firstNotNullOfOrNull { responseOrRef ->
                        val response = resolveResponse(responseOrRef) ?: return@firstNotNullOfOrNull null
                        resolveContent(response.responseContent)?.values?.firstNotNullOfOrNull { mediaType ->
                            val schema = mediaType.schema as? Schema ?: return@firstNotNullOfOrNull null
                            val oneOfRefs =
                                schema.oneOfSchemas?.filterIsInstance<Reference>()
                                    ?: return@firstNotNullOfOrNull null
                            if (oneOfRefs.size >= 2) oneOfRefs else null
                        }
                    } ?: return@mapNotNull null
                val sealedName = "${opId.snakeToCamelCase().capitalize()}Response"
                sealedName to refs.map { it.refClassName }
            }.toMap()

    val sealedParents: Map<String, List<String>> =
        (
            model.componentSchemas
                ?.entries
                ?.mapNotNull { [name, schemaOrRef] ->
                    val schema = schemaOrRef as? Schema ?: return@mapNotNull null
                    val refs = schema.oneOfSchemas?.filterIsInstance<Reference>() ?: return@mapNotNull null
                    if (refs.size < 2) return@mapNotNull null
                    name to refs.map { it.refClassName }
                }?.toMap()
                ?: emptyMap()
        ) + requestBodySealedParents + responseSealedParents

    /** The `oneOf` schema of a sealed interface: a component, or the body of a request. */
    internal fun sealedSchema(name: String): Schema? = schemas[name] ?: requestBodySealedSchemas[name]

    val schemas: Map<String, Schema> =
        (
            pathsByTags
                .values
                .flatten()
                .distinct()
                .flatMap { o ->
                    o.operation.allReferences().map { it.refClassName }
                }.toSet()
                .run {
                    val set = mutableSetOf<String>()
                    forEach { addChildren(set, it) }
                    set
                }
        ).let { set ->
            (
                model.componentSchemas
                    ?.mapNotNull { [k, v] -> (v as? Schema)?.let { k to it } }
                    ?.toMap()
                    ?: emptyMap()
            ).filterKeys { set.contains(it) }
        }

    /** The sealed parents of each subtype, without the ones that no operation uses: they are not generated. */
    val sealedSubTypes: Map<String, List<String>> =
        sealedParents
            .filterKeys { isGeneratedSealedParent(it) }
            .flatMap { [parent, children] -> children.distinct().map { it to parent } }
            .groupBy({ [subtype, _] -> subtype }, { [_, parent] -> parent })

    /** Whether a sealed parent is generated: a component schema that no operation uses is not. */
    private fun isGeneratedSealedParent(name: String): Boolean =
        name in schemas || name in requestBodySealedParents || name in responseSealedParents

    internal val allOfOnlySchemas: Set<String> =
        run {
            val allOfRefs = mutableSetOf<String>()
            val directRefs = mutableSetOf<String>()

            model.componentSchemas?.values?.forEach { schemaOrRef ->
                val schema = schemaOrRef as? Schema ?: return@forEach
                schema.allOf?.forEach { part ->
                    when (part) {
                        is Reference -> {
                            allOfRefs.add(part.refClassName)
                        }

                        is Schema -> {
                            part.properties
                                ?.values
                                ?.filterIsInstance<Reference>()
                                ?.forEach { directRefs.add(it.refClassName) }
                            (part.items as? Reference)?.let { directRefs.add(it.refClassName) }
                        }
                    }
                }
                schema.oneOfSchemas
                    ?.filterIsInstance<Reference>()
                    ?.forEach { directRefs.add(it.refClassName) }
                schema.anyOfSchemas
                    ?.filterIsInstance<Reference>()
                    ?.forEach { directRefs.add(it.refClassName) }
                schema.properties
                    ?.values
                    ?.mapNotNull { it as? Reference ?: (it as? Schema)?.singleReference }
                    ?.forEach { directRefs.add(it.refClassName) }
                (schema.items as? Reference)?.let { directRefs.add(it.refClassName) }
                (schema.notSchema as? Reference)?.let { directRefs.add(it.refClassName) }
                (schema.additionalProperties as? Reference)?.let { directRefs.add(it.refClassName) }
            }

            model.paths.orEmpty().values.forEach { pathItem ->
                listOfNotNull(
                    pathItem.get,
                    pathItem.post,
                    pathItem.put,
                    pathItem.delete,
                    pathItem.patch,
                    pathItem.options,
                    pathItem.head,
                    pathItem.trace,
                ).forEach { op -> op.allReferences().forEach { directRefs.add(it.refClassName) } }
            }

            allOfRefs - directRefs
        }

    /** The parameters of the components, without the optional `deprecated` ones and the ones that are only a reference. */
    val componentParameters: List<ComponentParameter> by lazy {
        val parameters =
            model.componentParameters
                .orEmpty()
                .entries
                .mapNotNull { [key, parameter] -> (parameter as? Parameter)?.let { key to it } }
                .filterNot { [_, parameter] -> parameter.isDeprecatedAndOptional }
        val sameConstantKeys =
            parameters
                .filter { [_, parameter] -> parameter.hasDefaultConstant() }
                .groupBy({ [_, parameter] -> constName(parameter.name) }, { [key, _] -> key })
        val ambiguousKeys =
            sameConstantKeys.values
                .filter { it.size > 1 }
                .flatten()
                .toSet()
        val usedNames = sameConstantKeys.filterValues { it.size == 1 }.keys.toMutableSet()

        parameters.map { [key, parameter] ->
            val name = if (key in ambiguousKeys) constName(key).uniqueIn(usedNames) else constName(parameter.name)
            ComponentParameter(parameter, "PARAMETER_$name")
        }
    }

    /** Whether the default value of this component parameter is a constant of the generated `ClientConfiguration`. */
    private fun Parameter.hasDefaultConstant(): Boolean {
        val typeName = schema?.let { getClassName(constName(name), it) } ?: return false
        return typeName.isPrimitive() && parameterDefaultLiteral(schema, typeName) != null
    }

    /** The supported security schemes of the spec; the other ones are ignored with a warning. */
    val securitySchemes: List<SecuritySchemeSpec> =
        buildList {
            // compared in lowercase, so that the names of the generated enum constants are unique too
            val usedParamNames =
                RESERVED_CONFIGURATION_PARAMETERS.mapTo(mutableSetOf()) { it.lowercase() }
            model.componentSecuritySchemes?.forEach { [schemeName, scheme] ->
                val spec = scheme.apiSecurityScheme?.toUniqueSpec(schemeName, usedParamNames)
                if (spec == null) {
                    logger.warn { "Unsupported security scheme: $schemeName - ignored" }
                } else {
                    spec.parameterNames.mapTo(usedParamNames) { it.lowercase() }
                    add(spec)
                }
            }
        }

    private val securitySchemesByName: Map<String, SecuritySchemeSpec> = securitySchemes.associateBy { it.name }

    /**
     * The security requirements of [operation]: its own `security`, or the root one. Null when neither is declared,
     * empty when the spec has no supported security scheme.
     * A requirement that uses an unknown or unsupported scheme is removed with a warning, since the client cannot fulfill it.
     */
    fun securityRequirements(operation: Operation): List<Set<SecuritySchemeSpec>>? =
        if (securitySchemes.isEmpty()) {
            // no credential can be sent
            emptyList()
        } else {
            resolveSecurityRequirements(operation)
        }

    private fun resolveSecurityRequirements(operation: Operation): List<Set<SecuritySchemeSpec>>? =
        (operation.security ?: model.security)?.mapNotNull { requirement ->
            val unknownSchemes = requirement.keys - securitySchemesByName.keys
            if (unknownSchemes.isEmpty()) {
                requirement.keys.mapNotNullTo(linkedSetOf()) { securitySchemesByName[it] }
            } else {
                logger.warn {
                    "Security requirement of ${operation.operationId ?: "an operation"} uses unknown or unsupported " +
                        "security schemes $unknownSchemes - ignored"
                }
                null
            }
        }

    internal fun isEnum(property: ApiClassProperty): Boolean =
        (!property.asSchema?.enum.isNullOrEmpty()) ||
            property.asReference?.let { !schemas[it]?.enum.isNullOrEmpty() } == true

    private fun addChildren(
        set: MutableSet<String>,
        name: String,
    ) {
        val existingSet = schemaParentMap[name] ?: return
        set.add(name)
        existingSet.forEach {
            if (!set.contains(it)) {
                addChildren(set, it)
            }
        }
        set.addAll(existingSet)
    }

    /** The parameters of [operation] to generate, references resolved: all of them, except the optional `deprecated` ones. */
    internal fun generatedParameters(operation: Operation): List<Parameter> =
        operation.parameters
            .orEmpty()
            .mapNotNull(::getComponentParameter)
            .filterNot { it.isDeprecatedAndOptional }

    private fun Operation.allReferences(): Set<Reference> =
        (
            requestBody
                ?.let(::resolveRequestBody)
                ?.let { resolveContent(it.content) }
                ?.values
                ?.flatMap { it.allReferences() }
                ?.toSet()
                ?: emptySet()
        ) +
            (
                generatedParameters(this).flatMap { parameter ->
                    parameter.schema.allReferences() +
                        (resolveContent(parameter.parameterContent)?.values?.flatMap { v -> v.allReferences() } ?: emptyList())
                }
            ) +
            (
                responses
                    ?.values
                    ?.flatMap {
                        resolveResponse(it)
                            ?.let { response -> resolveContent(response.responseContent) }
                            ?.values
                            ?.flatMap { v -> v.allReferences() }
                            ?: emptyList()
                    } ?: emptyList()
            )

    /** The references of the `schema` and of the `itemSchema` of this media type. */
    private fun MediaTypeObject.allReferences(): Set<Reference> = schema.allReferences() + itemSchema.allReferences()

    private fun SchemaOrReference?.allReferences(): Set<Reference> =
        when (this) {
            is Schema -> schemaAllReferences()
            is Reference -> setOf(this)
            null -> emptySet()
        }

    private fun Schema.schemaAllReferences(): Set<Reference> =
        setOfNotNull(
            notSchema as? Reference,
            items as? Reference,
            additionalProperties as? Reference,
        ) +
            ((additionalProperties as? Schema)?.schemaAllReferences() ?: emptyList()) +
            (oneOfSchemas?.filterIsInstance<Reference>() ?: emptyList()) +
            (anyOfSchemas?.filterIsInstance<Reference>() ?: emptyList()) +
            (allOf?.filterIsInstance<Reference>() ?: emptyList()) +
            (properties?.values?.filterIsInstance<Reference>() ?: emptyList()) +
            (
                properties?.values?.flatMap { (it as? Schema)?.schemaAllReferences() ?: emptyList() }
                    ?: emptyList()
            ) +
            ((items as? Schema)?.schemaAllReferences() ?: emptyList()) +
            encodedContentSchema.allReferences() +
            // Inline variants: the kinds of server-sent events are inline `oneOf` schemas whose properties hold references.
            listOfNotNull(oneOfSchemas, anyOfSchemas, allOf).flatten().flatMap { (it as? Schema)?.schemaAllReferences() ?: emptyList() }

    private fun resolveParameter(parameterOrReference: ParameterOrReference): Parameter? =
        when (parameterOrReference) {
            is Parameter -> {
                parameterOrReference
            }

            is Reference -> {
                val refName = parameterOrReference.refClassName
                val resolved = model.componentParameters?.get(refName)
                if (resolved == null || resolved === parameterOrReference) null else resolveParameter(resolved)
            }
        }

    internal fun resolveHeader(headerOrReference: HeaderOrReference): Header? =
        when (headerOrReference) {
            is Header -> {
                headerOrReference
            }

            is Reference -> {
                val refName = headerOrReference.refClassName
                val resolved = model.componentHeaders?.get(refName)
                if (resolved == null || resolved === headerOrReference) null else resolveHeader(resolved)
            }
        }

    /** Resolves a request body, following `#/components/requestBodies/...` references. */
    internal fun resolveRequestBody(requestBodyOrReference: RequestBodyOrReference): RequestBody? =
        when (requestBodyOrReference) {
            is Reference -> {
                val resolved = model.componentRequestBodies?.get(requestBodyOrReference.refClassName)
                if (resolved == null || resolved === requestBodyOrReference) null else resolveRequestBody(resolved)
            }

            else -> {
                requestBodyOrReference.asRequestBody
            }
        }

    /** Resolves a media type object, following `#/components/mediaTypes/...` references (OpenAPI 3.2). */
    internal fun resolveMediaType(mediaTypeOrReference: MediaTypeObjectOrReference): MediaTypeObject? =
        when (mediaTypeOrReference) {
            is MediaTypeObject -> {
                mediaTypeOrReference
            }

            is Reference -> {
                val resolved = model.componentMediaTypes?.get(mediaTypeOrReference.refClassName)
                if (resolved == null || resolved === mediaTypeOrReference) null else resolveMediaType(resolved)
            }
        }

    /** Resolves the media type objects of a `content` map; an unresolved reference is dropped. */
    internal fun resolveContent(content: Map<MediaType, MediaTypeObjectOrReference>?): Map<MediaType, MediaTypeObject>? =
        content
            ?.mapNotNull { [mediaType, mediaTypeOrReference] -> resolveMediaType(mediaTypeOrReference)?.let { mediaType to it } }
            ?.toMap()

    /** Resolves a response, following `#/components/responses/...` references. */
    internal fun resolveResponse(responseOrReference: ResponseOrReference): Response? =
        when (responseOrReference) {
            is Reference -> {
                val resolved = model.componentResponses?.get(responseOrReference.refClassName)
                if (resolved == null || resolved === responseOrReference) null else resolveResponse(resolved)
            }

            else -> {
                responseOrReference as? Response
            }
        }

    internal fun getComponentParameter(parameterOrReference: ParameterOrReference): Parameter? =
        when (parameterOrReference) {
            is Reference -> {
                val refName = parameterOrReference.refClassName
                val resolved = model.componentParameters?.get(refName) ?: return null
                resolveParameter(resolved)
            }

            is Parameter -> {
                parameterOrReference
            }
        }

    /** The schema of a reference, or of the only reference of a union (see [Schema.singleReference]). */
    internal fun resolveSchema(schemaOrReference: SchemaOrReference?): Schema? =
        when (schemaOrReference) {
            is Schema -> {
                schemaOrReference.singleReference?.let { model.componentSchemas?.get(it.refClassName) as? Schema } ?: schemaOrReference
            }

            is Reference -> {
                val refName = schemaOrReference.refClassName
                model.componentSchemas?.get(refName) as? Schema
            }

            null -> {
                null
            }
        }

    /**
     * The schemas of the `allOf` of [schema], including the ones of their own `allOf`. A schema comes after the ones that it
     * contains, since its properties replace theirs.
     */
    internal fun allOfParts(
        schema: Schema,
        visited: Set<String> = emptySet(),
    ): List<Schema> =
        schema.allOf.orEmpty().flatMap { part ->
            val name = (part as? Reference)?.refClassName
            val resolved = if (name in visited) null else resolveSchema(part)
            resolved?.let { allOfParts(it, visited + setOfNotNull(name)) + it }.orEmpty()
        }

    private fun getClassName(
        name: String,
        schema: Schema,
        type: ApiSchemaType?,
    ): TypeName =
        when (type) {
            ApiSchemaType.STRING -> {
                if (schema.enum?.isNotEmpty() == true) {
                    ClassName("", inlineTypeName(name))
                } else {
                    stringTypeName(schema.format)
                }
            }

            ApiSchemaType.NUMBER -> {
                when (schema.format) {
                    "float" -> FLOAT
                    else -> DOUBLE
                }
            }

            ApiSchemaType.INTEGER -> {
                when (schema.format) {
                    "int32" -> INT
                    else -> LONG
                }
            }

            ApiSchemaType.BOOLEAN -> {
                BOOLEAN
            }

            ApiSchemaType.ARRAY -> {
                (if (schema.uniqueItems == true) SET else LIST)
                    .parameterizedBy(
                        listOf(
                            getItemClassName(
                                name,
                                schema.items ?: error("null items for $schema"),
                            ),
                        ),
                    )
            }

            ApiSchemaType.OBJECT -> {
                if (schema.oneOfSchemas.isNullOrEmpty() || !schema.properties.isNullOrEmpty()) {
                    resolveObjectType(name, schema)
                } else {
                    resolveNullableOrUnionType(name, schema)
                }
            }

            ApiSchemaType.NULL, null -> {
                resolveNullableOrUnionType(name, schema)
            }
        }

    private fun resolveObjectType(
        name: String,
        schema: Schema,
    ): TypeName =
        // A map would lose the type of the declared properties. The callers that generate a class for them do not use this type.
        schema.additionalProperties?.takeIf { schema.properties.isNullOrEmpty() }?.let { additionalProp ->
            when (additionalProp) {
                // `true` allows any value, like an empty schema; `false` only forbids undeclared properties.
                is BooleanValue -> {
                    if (additionalProp.value) MAP.parameterizedBy(String::class.asClassName(), JsonElement::class.asClassName()) else null
                }

                is Schema,
                is Reference,
                -> {
                    MAP.parameterizedBy(
                        listOf(
                            String::class.asClassName(),
                            getItemClassName(name, additionalProp as SchemaOrReference),
                        ),
                    )
                }
            }
        } ?: JsonElement::class.asClassName()

    private fun resolveNullableOrUnionType(
        name: String,
        schema: Schema,
    ): TypeName {
        schema.singleReference?.let { reference ->
            val type = getClassName(name, reference as SchemaOrReference)
            return if (schema.unionIncludesNull) type.copy(nullable = true) else type
        }
        val oneOf = schema.oneOfSchemas
        if (oneOf.isNullOrEmpty()) return JsonElement::class.asClassName()
        val refs = oneOf.filterIsInstance<Reference>()
        // No Kotlin type accepts both a model and an inline variant.
        if (oneOf.any { it !is Reference && !it.isNullSchema }) return JsonElement::class.asClassName()
        return resolveMultiRefUnionType(name, refs, hasDiscriminator = schema.discriminatorPropertyName != null)
    }

    /**
     * The sealed parent of the subtypes [refs]. Several ones can have the same subtypes: when the union has a discriminator, a
     * component schema that also has one is preferred, then the parent generated for the operation, which starts the [name] of its
     * inline types. Without discriminator, a component schema with one is the last choice: the JSON may not contain it.
     */
    private fun resolveMultiRefUnionType(
        name: String,
        refs: List<Reference>,
        hasDiscriminator: Boolean,
    ): TypeName {
        val subtypes = refs.map { it.refClassName }.toSet()
        val candidates = sealedParents.filter { [parent, children] -> children.toSet() == subtypes && isGeneratedSealedParent(parent) }.keys
        val withDiscriminator =
            candidates.filter { (model.componentSchemas?.get(it) as? Schema)?.discriminatorPropertyName != null }.toSet()
        val parentName =
            withDiscriminator.firstOrNull().takeIf { hasDiscriminator }
                ?: candidates
                    .filter { name.startsWith(it.replace("-", "_").snakeToCamelCase()) }
                    .maxByOrNull { it.length }
                ?: (candidates - withDiscriminator).firstOrNull()
                ?: candidates.firstOrNull()
        return if (parentName != null) {
            ClassName(configuration.resolvedModelPackage, parentName)
        } else {
            JsonElement::class.asClassName()
        }
    }

    /**
     * Returns true for a component schema that is not generated as a model class (array, number, integer,
     * boolean, non-enum string, map or any JSON): references to it are replaced by its Kotlin type.
     */
    internal fun isInlinedSchema(
        name: String,
        schema: Schema,
    ): Boolean =
        when (schema.firstApiType) {
            ApiSchemaType.OBJECT -> isMapSchema(name, schema) || isFreeFormSchema(name, schema)
            ApiSchemaType.ARRAY, ApiSchemaType.NUMBER, ApiSchemaType.INTEGER, ApiSchemaType.BOOLEAN -> true
            ApiSchemaType.STRING -> schema.enum.isNullOrEmpty()
            ApiSchemaType.NULL, null -> isFreeFormSchema(name, schema)
        }

    /**
     * Returns true for a component schema that does not describe its content: an object without declared property, or a schema
     * that is not supported (e.g. `anyOf`). An empty class would lose the data. The subtype of a sealed class, or a schema
     * only used in `allOf`, stays a class.
     */
    private fun isFreeFormSchema(
        name: String,
        schema: Schema,
    ): Boolean =
        schema.properties.isNullOrEmpty() &&
            schema.enum.isNullOrEmpty() &&
            schema.allOf.isNullOrEmpty() &&
            (schema.additionalProperties as? BooleanValue)?.value != false &&
            name !in sealedParents &&
            name !in sealedSubTypes &&
            name !in allOfOnlySchemas

    /**
     * Returns true for a component schema that only declares `additionalProperties`. The subtype of a sealed class, or a
     * schema only used in `allOf`, stays a class. An inline enum of its values is generated as a model with its name.
     */
    internal fun isMapSchema(
        name: String,
        schema: Schema,
    ): Boolean {
        val additionalProperties = schema.additionalProperties
        return schema.firstApiType == ApiSchemaType.OBJECT &&
            additionalProperties != null &&
            (additionalProperties as? BooleanValue)?.value != false &&
            schema.properties.isNullOrEmpty() &&
            listOf(schema.allOf, schema.oneOfSchemas, schema.anyOfSchemas).all { it.isNullOrEmpty() } &&
            name !in sealedSubTypes &&
            name !in allOfOnlySchemas
    }

    /** Names of the inlined component schemas being resolved, to stop on recursive definitions. */
    private val inliningSchemaNames = mutableSetOf<String>()

    private fun resolveInlinedReference(refName: String): TypeName? {
        val schema = model.componentSchemas?.get(refName) as? Schema ?: return null
        if (!isInlinedSchema(refName, schema)) return null
        if (!inliningSchemaNames.add(refName)) return JsonElement::class.asClassName()
        return try {
            getClassName(refName, schema as SchemaOrReference).withInlineModel(refName)
        } finally {
            inliningSchemaNames.remove(refName)
        }
    }

    /** Replaces the inline enum or object of an inlined component schema by the model generated for it, named after the schema. */
    private fun TypeName.withInlineModel(modelName: String): TypeName =
        when (this) {
            is ParameterizedTypeName -> {
                rawType.parameterizedBy(typeArguments.map { it.withInlineModel(modelName) }).copy(nullable = isNullable)
            }

            is ClassName if packageName.isEmpty() -> {
                ClassName(configuration.resolvedModelPackage, modelName).copy(nullable = isNullable)
            }

            else -> {
                this
            }
        }

    /** The Kotlin type of a reference to the component schema [refName]. */
    internal fun referencedType(refName: String): TypeName =
        resolveInlinedReference(refName)
            ?: ClassName(
                configuration.resolvedModelPackage,
                if (refName == "Companion") "${configuration.resolvedModelPackage}.$refName" else refName,
            )

    fun getClassName(
        name: String,
        schemaOrReference: SchemaOrReference,
    ): TypeName =
        when (schemaOrReference) {
            is Reference -> {
                referencedType(schemaOrReference.refClassName)
            }

            is Schema -> {
                val type = schemaOrReference.firstApiType
                if (type != null && schemaOrReference.typeIncludesNull) {
                    getClassName(name, schemaOrReference, type).copy(nullable = true)
                } else {
                    getClassName(name, schemaOrReference, type)
                }
            }
        }

    /** The type of the items of an array or of the values of a map, nullable when null is allowed: `JsonElement` already holds it. */
    private fun getItemClassName(
        name: String,
        schemaOrReference: SchemaOrReference,
    ): TypeName {
        val type = schemaOrReference.inlineObject()?.let { ClassName("", inlineTypeName(name)) } ?: getClassName(name, schemaOrReference)
        return type.nullableIfAccepted(schemaOrReference)
    }

    private fun TypeName.nullableIfAccepted(schemaOrReference: SchemaOrReference): TypeName =
        if (this != JsonElement::class.asClassName() && acceptsNull(schemaOrReference)) copy(nullable = true) else this

    /** Whether the schema, or the component schema that it references, allows null. */
    private fun acceptsNull(
        schemaOrReference: SchemaOrReference,
        visited: Set<String> = emptySet(),
    ): Boolean =
        when (schemaOrReference) {
            is Schema -> {
                schemaOrReference.typeIncludesNull ||
                    schemaOrReference.unionIncludesNull ||
                    schemaOrReference.singleReference?.let { acceptsNull(it as SchemaOrReference, visited) } == true
            }

            is Reference -> {
                val name = schemaOrReference.refClassName
                val target = model.componentSchemas?.get(name)
                target != null && name !in visited && acceptsNull(target, visited + name)
            }
        }

    fun getClassProperty(
        name: String,
        schemaOrReference: SchemaOrReference,
        parentSchema: Schema,
    ): ApiClassProperty {
        val declaredSchema = schemaOrReference as? Schema ?: resolveSchema(schemaOrReference)
        // A readOnly (or writeOnly) property is absent from requests (or responses): it is optional.
        val readOnlyOrWriteOnly = (schemaOrReference as? Schema)?.isReadOnlyOrWriteOnly == true
        val isRequired = parentSchema.required?.contains(name) == true && !readOnlyOrWriteOnly
        val type = getClassName(name, schemaOrReference).nullableIfAccepted(schemaOrReference)
        return ApiClassProperty(
            initialName = name,
            type = if (!isRequired || declaredSchema?.typeIncludesNull == true) type.copy(nullable = true) else type,
            apiModel = schemaOrReference,
            isRequired = isRequired,
        )
    }
}
