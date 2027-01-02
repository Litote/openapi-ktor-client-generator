package org.litote.openapi.ktor.client.generator.adapter.parser

import community.flock.kotlinx.openapi.bindings.BooleanValue
import community.flock.kotlinx.openapi.bindings.Header
import community.flock.kotlinx.openapi.bindings.HeaderOrReference
import community.flock.kotlinx.openapi.bindings.MediaType
import community.flock.kotlinx.openapi.bindings.MediaTypeObject
import community.flock.kotlinx.openapi.bindings.MediaTypeObjectOrReference
import community.flock.kotlinx.openapi.bindings.OpenAPIV30Boolean
import community.flock.kotlinx.openapi.bindings.OpenAPIV30Header
import community.flock.kotlinx.openapi.bindings.OpenAPIV30Model
import community.flock.kotlinx.openapi.bindings.OpenAPIV30Parameter
import community.flock.kotlinx.openapi.bindings.OpenAPIV30ParameterLocation
import community.flock.kotlinx.openapi.bindings.OpenAPIV30RequestBody
import community.flock.kotlinx.openapi.bindings.OpenAPIV30Response
import community.flock.kotlinx.openapi.bindings.OpenAPIV30Schema
import community.flock.kotlinx.openapi.bindings.OpenAPIV30SecurityScheme
import community.flock.kotlinx.openapi.bindings.OpenAPIV30SingleType
import community.flock.kotlinx.openapi.bindings.OpenAPIV30Style
import community.flock.kotlinx.openapi.bindings.OpenAPIV30Type
import community.flock.kotlinx.openapi.bindings.OpenAPIV30TypeArray
import community.flock.kotlinx.openapi.bindings.OpenAPIV31Boolean
import community.flock.kotlinx.openapi.bindings.OpenAPIV31Header
import community.flock.kotlinx.openapi.bindings.OpenAPIV31Model
import community.flock.kotlinx.openapi.bindings.OpenAPIV31Parameter
import community.flock.kotlinx.openapi.bindings.OpenAPIV31ParameterLocation
import community.flock.kotlinx.openapi.bindings.OpenAPIV31RequestBody
import community.flock.kotlinx.openapi.bindings.OpenAPIV31Response
import community.flock.kotlinx.openapi.bindings.OpenAPIV31Schema
import community.flock.kotlinx.openapi.bindings.OpenAPIV31SecurityScheme
import community.flock.kotlinx.openapi.bindings.OpenAPIV31SingleType
import community.flock.kotlinx.openapi.bindings.OpenAPIV31Style
import community.flock.kotlinx.openapi.bindings.OpenAPIV31Type
import community.flock.kotlinx.openapi.bindings.OpenAPIV31TypeArray
import community.flock.kotlinx.openapi.bindings.OpenAPIV32Boolean
import community.flock.kotlinx.openapi.bindings.OpenAPIV32Header
import community.flock.kotlinx.openapi.bindings.OpenAPIV32MediaType
import community.flock.kotlinx.openapi.bindings.OpenAPIV32Model
import community.flock.kotlinx.openapi.bindings.OpenAPIV32Parameter
import community.flock.kotlinx.openapi.bindings.OpenAPIV32ParameterLocation
import community.flock.kotlinx.openapi.bindings.OpenAPIV32PathItem
import community.flock.kotlinx.openapi.bindings.OpenAPIV32RequestBody
import community.flock.kotlinx.openapi.bindings.OpenAPIV32Response
import community.flock.kotlinx.openapi.bindings.OpenAPIV32Schema
import community.flock.kotlinx.openapi.bindings.OpenAPIV32SecurityScheme
import community.flock.kotlinx.openapi.bindings.OpenAPIV32SingleType
import community.flock.kotlinx.openapi.bindings.OpenAPIV32Style
import community.flock.kotlinx.openapi.bindings.OpenAPIV32Type
import community.flock.kotlinx.openapi.bindings.OpenAPIV32TypeArray
import community.flock.kotlinx.openapi.bindings.OpenAPIV3Model
import community.flock.kotlinx.openapi.bindings.Operation
import community.flock.kotlinx.openapi.bindings.ParameterOrReference
import community.flock.kotlinx.openapi.bindings.PathItem
import community.flock.kotlinx.openapi.bindings.Reference
import community.flock.kotlinx.openapi.bindings.RequestBodyOrReference
import community.flock.kotlinx.openapi.bindings.ResponseOrReference
import community.flock.kotlinx.openapi.bindings.Schema
import community.flock.kotlinx.openapi.bindings.SchemaOrReference
import community.flock.kotlinx.openapi.bindings.SecuritySchemeOrReference
import community.flock.kotlinx.openapi.bindings.Server
import kotlinx.serialization.json.JsonElement
import org.litote.openapi.ktor.client.generator.domain.ParameterLocationSpec
import org.litote.openapi.ktor.client.generator.domain.SecuritySchemeLocationSpec
import org.litote.openapi.ktor.client.generator.domain.SecuritySchemeSpec
import org.litote.openapi.ktor.client.generator.shared.replaceNonIdentifierChars
import org.litote.openapi.ktor.client.generator.shared.toOrNull

/** The operations of this path item with their method: `query` and the additional ones only exist since OpenAPI 3.2. */
internal val PathItem.operations: List<Pair<String, Operation>>
    get() {
        val commonOperations =
            listOfNotNull(
                "get" toOrNull get,
                "put" toOrNull put,
                "post" toOrNull post,
                "delete" toOrNull delete,
                "options" toOrNull options,
                "head" toOrNull head,
                "patch" toOrNull patch,
                "trace" toOrNull trace,
            )
        val pathItem = this as? OpenAPIV32PathItem ?: return commonOperations
        return commonOperations + listOfNotNull("query" toOrNull pathItem.query) + pathItem.additionalOperations.orEmpty().toList()
    }

internal enum class ApiSchemaType { STRING, NUMBER, INTEGER, BOOLEAN, ARRAY, OBJECT, NULL }

/**
 * The type of this schema, other than null. Null when it is not declared, or when there are several ones
 * (`type: ["string", "array"]`, since OpenAPI 3.1): no Kotlin type but `JsonElement` accepts all of them.
 */
internal val Schema.firstApiType: ApiSchemaType?
    get() {
        val types = apiTypes.distinct()
        val valueTypes = types - ApiSchemaType.NULL
        return when {
            valueTypes.isEmpty() -> types.firstOrNull()
            valueTypes.toSet() == setOf(ApiSchemaType.INTEGER, ApiSchemaType.NUMBER) -> ApiSchemaType.NUMBER
            else -> valueTypes.singleOrNull()
        }
    }

private val Schema.apiTypes: List<ApiSchemaType>
    get() =
        when (this) {
            is OpenAPIV30Schema -> {
                when (val t = type) {
                    is OpenAPIV30SingleType -> listOf(t.value.toApiSchemaType())
                    is OpenAPIV30TypeArray -> t.values.map { it.toApiSchemaType() }
                    null -> emptyList()
                }
            }

            is OpenAPIV31Schema -> {
                when (val t = type) {
                    is OpenAPIV31SingleType -> listOf(t.value.toApiSchemaType())
                    is OpenAPIV31TypeArray -> t.values.map { it.toApiSchemaType() }
                    null -> emptyList()
                }
            }

            is OpenAPIV32Schema -> {
                when (val t = type) {
                    is OpenAPIV32SingleType -> listOf(t.value.toApiSchemaType())
                    is OpenAPIV32TypeArray -> t.values.map { it.toApiSchemaType() }
                    null -> emptyList()
                }
            }

            else -> {
                emptyList()
            }
        }

internal val Schema.typeIncludesNull: Boolean
    get() =
        when (this) {
            is OpenAPIV30Schema -> {
                nullable == true ||
                    when (val t = type) {
                        is OpenAPIV30SingleType -> t.value == OpenAPIV30Type.NULL
                        is OpenAPIV30TypeArray -> t.values.contains(OpenAPIV30Type.NULL)
                        null -> false
                    }
            }

            is OpenAPIV31Schema -> {
                when (val t = type) {
                    is OpenAPIV31SingleType -> t.value == OpenAPIV31Type.NULL
                    is OpenAPIV31TypeArray -> t.values.contains(OpenAPIV31Type.NULL)
                    null -> false
                }
            }

            is OpenAPIV32Schema -> {
                when (val t = type) {
                    is OpenAPIV32SingleType -> t.value == OpenAPIV32Type.NULL
                    is OpenAPIV32TypeArray -> t.values.contains(OpenAPIV32Type.NULL)
                    null -> false
                }
            }

            else -> {
                false
            }
        }

internal val Schema.oneOfSchemas: List<SchemaOrReference>?
    get() =
        when (this) {
            is OpenAPIV30Schema -> oneOf
            is OpenAPIV31Schema -> oneOf
            is OpenAPIV32Schema -> oneOf
            else -> null
        }

internal val Schema.anyOfSchemas: List<SchemaOrReference>?
    get() =
        when (this) {
            is OpenAPIV30Schema -> anyOf
            is OpenAPIV31Schema -> anyOf
            is OpenAPIV32Schema -> anyOf
            else -> null
        }

internal val SchemaOrReference.isNullSchema: Boolean
    get() = this is Schema && typeIncludesNull && firstApiType == ApiSchemaType.NULL

/**
 * The reference of a schema that is only a `oneOf` or an `anyOf` with this reference and, optionally, null: its type is the one of
 * the reference, nullable when [unionIncludesNull].
 */
internal val Schema.singleReference: Reference?
    get() =
        oneOfSchemas
            .orEmpty()
            .ifEmpty { anyOfSchemas.orEmpty() }
            .singleOrNull { !it.isNullSchema }
            ?.takeIf { properties.isNullOrEmpty() && allOf.isNullOrEmpty() } as? Reference

internal val Schema.unionIncludesNull: Boolean
    get() = listOfNotNull(oneOfSchemas, anyOfSchemas).flatten().any { it.isNullSchema }

/** The `const` of a schema (OpenAPI 3.1 and later). */
internal val Schema.constValue: JsonElement?
    get() =
        when (this) {
            is OpenAPIV31Schema -> const
            is OpenAPIV32Schema -> const
            else -> null
        }

/** Whether the default value of this schema is the only one that it accepts. */
internal val Schema.isConstantWithDefault: Boolean
    get() = default != null && default == (constValue ?: enum?.singleOrNull())

/** The `contentMediaType` of a string schema (OpenAPI 3.1 and later): the media type of the encoded content. */
internal val Schema.encodedContentMediaType: String?
    get() =
        when (this) {
            is OpenAPIV31Schema -> contentMediaType
            is OpenAPIV32Schema -> contentMediaType
            else -> null
        }

/** The `contentSchema` of a string schema (OpenAPI 3.1 and later): the schema of the encoded content. */
internal val Schema.encodedContentSchema: SchemaOrReference?
    get() =
        when (this) {
            is OpenAPIV31Schema -> contentSchema
            is OpenAPIV32Schema -> contentSchema
            else -> null
        }

internal val Schema.notSchema: SchemaOrReference?
    get() =
        when (this) {
            is OpenAPIV30Schema -> not
            is OpenAPIV31Schema -> not
            is OpenAPIV32Schema -> not
            else -> null
        }

internal val Schema.discriminatorPropertyName: String?
    get() =
        when (this) {
            is OpenAPIV30Schema -> discriminator?.propertyName
            is OpenAPIV31Schema -> discriminator?.propertyName
            is OpenAPIV32Schema -> discriminator?.propertyName
            else -> null
        }

internal val Schema.discriminatorMapping: Map<String, String>?
    get() =
        when (this) {
            is OpenAPIV30Schema -> discriminator?.mapping
            is OpenAPIV31Schema -> discriminator?.mapping
            is OpenAPIV32Schema -> discriminator?.mapping
            else -> null
        }

internal val Schema.isDeprecated: Boolean
    get() =
        when (this) {
            is OpenAPIV30Schema -> deprecated == true
            is OpenAPIV31Schema -> deprecated == true
            is OpenAPIV32Schema -> deprecated == true
            else -> false
        }

/** True when the property is `readOnly` (sent only in responses) or `writeOnly` (sent only in requests). */
internal val Schema.isReadOnlyOrWriteOnly: Boolean
    get() = readOnly == true || isWriteOnly

internal val Schema.isWriteOnly: Boolean
    get() =
        when (this) {
            is OpenAPIV30Schema -> writeOnly == true
            is OpenAPIV31Schema -> writeOnly == true
            is OpenAPIV32Schema -> writeOnly == true
            else -> false
        }

internal val Reference.refClassName: String
    get() = ref.value.substringAfterLast("/")

internal val community.flock.kotlinx.openapi.bindings.Parameter.isRequired: Boolean
    get() =
        when (this) {
            is OpenAPIV30Parameter -> required == true
            is OpenAPIV31Parameter -> required == true
            is OpenAPIV32Parameter -> required == true
            else -> false
        }

internal val community.flock.kotlinx.openapi.bindings.Parameter.parameterLocation: ParameterLocationSpec?
    get() =
        when (this) {
            is OpenAPIV30Parameter -> `in`.toLocationSpec()
            is OpenAPIV31Parameter -> `in`.toLocationSpec()
            is OpenAPIV32Parameter -> `in`.toLocationSpec()
            else -> null
        }

/**
 * True for a `deprecated` parameter that a request can omit: it is not generated. A required one is, since the server would reject
 * the request without it.
 */
internal val community.flock.kotlinx.openapi.bindings.Parameter.isDeprecatedAndOptional: Boolean
    get() =
        when (this) {
            is OpenAPIV30Parameter -> deprecated == true
            is OpenAPIV31Parameter -> deprecated == true
            is OpenAPIV32Parameter -> deprecated == true
            else -> false
        } &&
            !isRequired &&
            parameterLocation != ParameterLocationSpec.PATH

/** OpenAPI parameter styles, including the ones the generator does not render. */
internal enum class ApiParameterStyle { MATRIX, LABEL, FORM, SIMPLE, SPACE_DELIMITED, PIPE_DELIMITED, DEEP_OBJECT }

internal val community.flock.kotlinx.openapi.bindings.Parameter.parameterStyle: ApiParameterStyle?
    get() =
        when (this) {
            is OpenAPIV30Parameter -> style?.toApiParameterStyle()
            is OpenAPIV31Parameter -> style?.toApiParameterStyle()
            is OpenAPIV32Parameter -> style?.toApiParameterStyle()
            else -> null
        }

internal val community.flock.kotlinx.openapi.bindings.Parameter.parameterExplode: Boolean?
    get() =
        when (this) {
            is OpenAPIV30Parameter -> explode
            is OpenAPIV31Parameter -> explode
            is OpenAPIV32Parameter -> explode
            else -> null
        }

internal val community.flock.kotlinx.openapi.bindings.Parameter.parameterContent: Map<MediaType, MediaTypeObjectOrReference>?
    get() =
        when (this) {
            is OpenAPIV30Parameter -> content
            is OpenAPIV31Parameter -> content
            is OpenAPIV32Parameter -> content
            else -> null
        }

internal val community.flock.kotlinx.openapi.bindings.Response.responseContent: Map<MediaType, MediaTypeObjectOrReference>?
    get() =
        when (this) {
            is OpenAPIV30Response -> content
            is OpenAPIV31Response -> content
            is OpenAPIV32Response -> content
            else -> null
        }

internal val RequestBodyOrReference.asRequestBody: community.flock.kotlinx.openapi.bindings.RequestBody?
    get() =
        when (this) {
            is OpenAPIV30RequestBody -> this
            is OpenAPIV31RequestBody -> this
            is OpenAPIV32RequestBody -> this
            else -> null
        }

/** Whether this schema explicitly accepts properties that it does not declare. */
internal val Schema.acceptsAdditionalProperties: Boolean
    get() = additionalProperties != null && (additionalProperties as? BooleanValue)?.value != false

/** The schema of an object that only has the `additionalProperties` of this one, or that accepts any value if [acceptsAnyValue]. */
internal fun Schema.additionalPropertiesSchema(acceptsAnyValue: Boolean): Schema =
    when (this) {
        is OpenAPIV30Schema -> {
            OpenAPIV30Schema(
                type = OpenAPIV30SingleType(OpenAPIV30Type.OBJECT),
                additionalProperties = if (acceptsAnyValue) OpenAPIV30Boolean(true) else additionalProperties,
            )
        }

        is OpenAPIV31Schema -> {
            OpenAPIV31Schema(
                type = OpenAPIV31SingleType(OpenAPIV31Type.OBJECT),
                additionalProperties = if (acceptsAnyValue) OpenAPIV31Boolean(true) else additionalProperties,
            )
        }

        is OpenAPIV32Schema -> {
            OpenAPIV32Schema(
                type = OpenAPIV32SingleType(OpenAPIV32Type.OBJECT),
                additionalProperties = if (acceptsAnyValue) OpenAPIV32Boolean(true) else additionalProperties,
            )
        }

        else -> {
            this
        }
    }

internal val OpenAPIV3Model.apiServers: List<Server>?
    get() =
        when (this) {
            is OpenAPIV30Model -> servers
            is OpenAPIV31Model -> servers
            is OpenAPIV32Model -> servers
        }

internal val OpenAPIV3Model.componentSchemas: Map<String, SchemaOrReference>?
    get() =
        when (this) {
            is OpenAPIV30Model -> components?.schemas
            is OpenAPIV31Model -> components?.schemas
            is OpenAPIV32Model -> components?.schemas
        }

internal val OpenAPIV3Model.componentParameters: Map<String, ParameterOrReference>?
    get() =
        when (this) {
            is OpenAPIV30Model -> components?.parameters
            is OpenAPIV31Model -> components?.parameters
            is OpenAPIV32Model -> components?.parameters
        }

internal val OpenAPIV3Model.componentHeaders: Map<String, HeaderOrReference>?
    get() =
        when (this) {
            is OpenAPIV30Model -> components?.headers
            is OpenAPIV31Model -> components?.headers
            is OpenAPIV32Model -> components?.headers
        }

internal val OpenAPIV3Model.componentRequestBodies: Map<String, RequestBodyOrReference>?
    get() =
        when (this) {
            is OpenAPIV30Model -> components?.requestBodies
            is OpenAPIV31Model -> components?.requestBodies
            is OpenAPIV32Model -> components?.requestBodies
        }

/** The `components.mediaTypes` of an OpenAPI 3.2 specification (earlier versions do not have them). */
internal val OpenAPIV3Model.componentMediaTypes: Map<String, MediaTypeObjectOrReference>?
    get() = (this as? OpenAPIV32Model)?.components?.mediaTypes

/** The `itemSchema` of an OpenAPI 3.2 media type: the schema of each item of a sequential media type. */
internal val MediaTypeObject.itemSchema: SchemaOrReference?
    get() = (this as? OpenAPIV32MediaType)?.itemSchema

internal val OpenAPIV3Model.componentResponses: Map<String, ResponseOrReference>?
    get() =
        when (this) {
            is OpenAPIV30Model -> components?.responses
            is OpenAPIV31Model -> components?.responses
            is OpenAPIV32Model -> components?.responses
        }

internal val Header.headerSchema: SchemaOrReference?
    get() =
        when (this) {
            is OpenAPIV30Header -> schema
            is OpenAPIV31Header -> schema
            is OpenAPIV32Header -> schema
            else -> null
        }

internal val OpenAPIV3Model.componentSecuritySchemes: Map<String, SecuritySchemeOrReference>?
    get() =
        when (this) {
            is OpenAPIV30Model -> components?.securitySchemes
            is OpenAPIV31Model -> components?.securitySchemes
            is OpenAPIV32Model -> components?.securitySchemes
        }

/** The type of a security scheme, independent of the OpenAPI version. */
internal enum class ApiSecuritySchemeType { API_KEY, HTTP, OAUTH2, OPEN_ID_CONNECT }

/** The fields of a security scheme used by the generator, independent of the OpenAPI version. */
internal data class ApiSecurityScheme(
    val type: ApiSecuritySchemeType,
    val keyName: String?,
    val location: String?,
    val scheme: String?,
    val bearerFormat: String?,
)

/** The security scheme of type [typeName], or null when the type is unknown (e.g. added by a later OpenAPI version). */
private fun apiSecurityScheme(
    typeName: String,
    keyName: String?,
    location: String?,
    scheme: String?,
    bearerFormat: String?,
): ApiSecurityScheme? =
    ApiSecuritySchemeType.entries
        .firstOrNull { it.name == typeName }
        ?.let { ApiSecurityScheme(it, keyName, location, scheme, bearerFormat) }

/** The security scheme, or null for a reference or an unknown type. */
internal val SecuritySchemeOrReference.apiSecurityScheme: ApiSecurityScheme?
    get() =
        when (this) {
            is OpenAPIV30SecurityScheme -> {
                apiSecurityScheme(type.name, name, `in`, scheme, bearerFormat)
            }

            is OpenAPIV31SecurityScheme -> {
                apiSecurityScheme(type.name, name, `in`, scheme, bearerFormat)
            }

            is OpenAPIV32SecurityScheme -> {
                apiSecurityScheme(type.name, name, `in`, scheme, bearerFormat)
            }

            else -> {
                null
            }
        }

/**
 * The [SecuritySchemeSpec] of this scheme, or null when the generator does not support it
 * (an `http` scheme other than `basic` and `bearer`, an `apiKey` without `name` or with an unknown `in`).
 */
internal fun ApiSecurityScheme.toSpec(
    schemeName: String,
    paramName: String,
): SecuritySchemeSpec? =
    when (type) {
        ApiSecuritySchemeType.API_KEY -> {
            val location = location?.toSecuritySchemeLocation()
            if (keyName == null || location == null) {
                null
            } else {
                SecuritySchemeSpec.ApiKey(schemeName, keyName, location, paramName)
            }
        }

        ApiSecuritySchemeType.HTTP -> {
            // the HTTP authentication scheme names are case-insensitive (RFC 7235)
            when (scheme?.lowercase()) {
                "basic" -> SecuritySchemeSpec.HttpBasic(schemeName, paramName)
                "bearer" -> SecuritySchemeSpec.HttpBearer(schemeName, paramName, bearerFormat)
                else -> null
            }
        }

        ApiSecuritySchemeType.OAUTH2 -> {
            SecuritySchemeSpec.OAuth2(schemeName, paramName)
        }

        ApiSecuritySchemeType.OPEN_ID_CONNECT -> {
            SecuritySchemeSpec.OpenIdConnect(schemeName, paramName)
        }
    }

/**
 * The camelCase Kotlin parameter name of a security scheme: `api_key_header` gives `apiKeyHeader`, `BearerAuth`
 * gives `bearerAuth`, `OAuth2` gives `oauth2`, `APIKey` gives `apiKey` and `API_KEY` gives `apiKey`.
 */
internal fun securitySchemeParamName(schemeName: String): String =
    schemeName
        .replaceNonIdentifierChars("_")
        .split('_')
        .filter { it.isNotEmpty() }
        .map { word -> if (word.none { it.isLowerCase() }) word.lowercase() else word }
        .mapIndexed { i, word -> if (i == 0) word.lowercaseLeadingCapitals() else word.replaceFirstChar { it.uppercase() } }
        .joinToString("")
        .ifEmpty { "credential" }

/**
 * Lowercases the capitals at the start of a word, except the last one of a run of three or more followed by a lowercase
 * letter, which starts the next word: `BearerAuth` gives `bearerAuth`, `OAuth` gives `oauth`, `APIKey` gives `apiKey`.
 */
private fun String.lowercaseLeadingCapitals(): String {
    val capitals = takeWhile { it.isUpperCase() }.length
    val lowercased = if (capitals >= 3 && capitals < length && this[capitals].isLowerCase()) capitals - 1 else capitals
    return take(lowercased).lowercase() + drop(lowercased)
}

private fun String.toSecuritySchemeLocation(): SecuritySchemeLocationSpec? =
    when (this) {
        "header" -> SecuritySchemeLocationSpec.HEADER
        "query" -> SecuritySchemeLocationSpec.QUERY
        "cookie" -> SecuritySchemeLocationSpec.COOKIE
        else -> null
    }

private fun OpenAPIV30Type.toApiSchemaType(): ApiSchemaType =
    when (this) {
        OpenAPIV30Type.STRING -> ApiSchemaType.STRING
        OpenAPIV30Type.NUMBER -> ApiSchemaType.NUMBER
        OpenAPIV30Type.INTEGER -> ApiSchemaType.INTEGER
        OpenAPIV30Type.BOOLEAN -> ApiSchemaType.BOOLEAN
        OpenAPIV30Type.ARRAY -> ApiSchemaType.ARRAY
        OpenAPIV30Type.OBJECT -> ApiSchemaType.OBJECT
        OpenAPIV30Type.NULL -> ApiSchemaType.NULL
    }

private fun OpenAPIV31Type.toApiSchemaType(): ApiSchemaType =
    when (this) {
        OpenAPIV31Type.STRING -> ApiSchemaType.STRING
        OpenAPIV31Type.NUMBER -> ApiSchemaType.NUMBER
        OpenAPIV31Type.INTEGER -> ApiSchemaType.INTEGER
        OpenAPIV31Type.BOOLEAN -> ApiSchemaType.BOOLEAN
        OpenAPIV31Type.ARRAY -> ApiSchemaType.ARRAY
        OpenAPIV31Type.OBJECT -> ApiSchemaType.OBJECT
        OpenAPIV31Type.NULL -> ApiSchemaType.NULL
    }

private fun OpenAPIV32Type.toApiSchemaType(): ApiSchemaType =
    when (this) {
        OpenAPIV32Type.STRING -> ApiSchemaType.STRING
        OpenAPIV32Type.NUMBER -> ApiSchemaType.NUMBER
        OpenAPIV32Type.INTEGER -> ApiSchemaType.INTEGER
        OpenAPIV32Type.BOOLEAN -> ApiSchemaType.BOOLEAN
        OpenAPIV32Type.ARRAY -> ApiSchemaType.ARRAY
        OpenAPIV32Type.OBJECT -> ApiSchemaType.OBJECT
        OpenAPIV32Type.NULL -> ApiSchemaType.NULL
    }

private fun OpenAPIV30ParameterLocation.toLocationSpec(): ParameterLocationSpec =
    when (this) {
        OpenAPIV30ParameterLocation.HEADER -> ParameterLocationSpec.HEADER
        OpenAPIV30ParameterLocation.PATH -> ParameterLocationSpec.PATH
        OpenAPIV30ParameterLocation.QUERY -> ParameterLocationSpec.QUERY
        OpenAPIV30ParameterLocation.COOKIE -> ParameterLocationSpec.COOKIE
    }

private fun OpenAPIV31ParameterLocation.toLocationSpec(): ParameterLocationSpec =
    when (this) {
        OpenAPIV31ParameterLocation.HEADER -> ParameterLocationSpec.HEADER
        OpenAPIV31ParameterLocation.PATH -> ParameterLocationSpec.PATH
        OpenAPIV31ParameterLocation.QUERY -> ParameterLocationSpec.QUERY
        OpenAPIV31ParameterLocation.COOKIE -> ParameterLocationSpec.COOKIE
    }

private fun OpenAPIV32ParameterLocation.toLocationSpec(): ParameterLocationSpec =
    when (this) {
        OpenAPIV32ParameterLocation.HEADER -> ParameterLocationSpec.HEADER
        OpenAPIV32ParameterLocation.PATH -> ParameterLocationSpec.PATH
        OpenAPIV32ParameterLocation.QUERY -> ParameterLocationSpec.QUERY
        OpenAPIV32ParameterLocation.COOKIE -> ParameterLocationSpec.COOKIE
    }

private fun OpenAPIV30Style.toApiParameterStyle(): ApiParameterStyle =
    when (this) {
        OpenAPIV30Style.MATRIX -> ApiParameterStyle.MATRIX
        OpenAPIV30Style.LABEL -> ApiParameterStyle.LABEL
        OpenAPIV30Style.FORM -> ApiParameterStyle.FORM
        OpenAPIV30Style.SIMPLE -> ApiParameterStyle.SIMPLE
        OpenAPIV30Style.SPACE_DELIMITED -> ApiParameterStyle.SPACE_DELIMITED
        OpenAPIV30Style.PIPE_DELIMITED -> ApiParameterStyle.PIPE_DELIMITED
        OpenAPIV30Style.DEEP_OBJECT -> ApiParameterStyle.DEEP_OBJECT
    }

private fun OpenAPIV31Style.toApiParameterStyle(): ApiParameterStyle =
    when (this) {
        OpenAPIV31Style.MATRIX -> ApiParameterStyle.MATRIX
        OpenAPIV31Style.LABEL -> ApiParameterStyle.LABEL
        OpenAPIV31Style.FORM -> ApiParameterStyle.FORM
        OpenAPIV31Style.SIMPLE -> ApiParameterStyle.SIMPLE
        OpenAPIV31Style.SPACE_DELIMITED -> ApiParameterStyle.SPACE_DELIMITED
        OpenAPIV31Style.PIPE_DELIMITED -> ApiParameterStyle.PIPE_DELIMITED
        OpenAPIV31Style.DEEP_OBJECT -> ApiParameterStyle.DEEP_OBJECT
    }

private fun OpenAPIV32Style.toApiParameterStyle(): ApiParameterStyle =
    when (this) {
        OpenAPIV32Style.MATRIX -> ApiParameterStyle.MATRIX
        OpenAPIV32Style.LABEL -> ApiParameterStyle.LABEL
        OpenAPIV32Style.FORM -> ApiParameterStyle.FORM
        OpenAPIV32Style.SIMPLE -> ApiParameterStyle.SIMPLE
        OpenAPIV32Style.SPACE_DELIMITED -> ApiParameterStyle.SPACE_DELIMITED
        OpenAPIV32Style.PIPE_DELIMITED -> ApiParameterStyle.PIPE_DELIMITED
        OpenAPIV32Style.DEEP_OBJECT -> ApiParameterStyle.DEEP_OBJECT
    }
