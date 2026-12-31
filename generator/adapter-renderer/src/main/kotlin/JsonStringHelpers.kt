package org.litote.openapi.ktor.client.generator.adapter.renderer

import com.squareup.kotlinpoet.ClassName
import com.squareup.kotlinpoet.FunSpec
import com.squareup.kotlinpoet.KModifier
import com.squareup.kotlinpoet.MemberName
import com.squareup.kotlinpoet.STRING
import com.squareup.kotlinpoet.TypeVariableName
import org.litote.openapi.ktor.client.generator.domain.DomainTypeSpec
import org.litote.openapi.ktor.client.generator.domain.RequestBodySpec
import org.litote.openapi.ktor.client.generator.domain.ResponseEntrySpec
import org.litote.openapi.ktor.client.generator.port.StringFormatType

/** Name of the private helper generated in a client class to read a JSON string body. */
internal const val DECODE_JSON_STRING = "decodeJsonString"

private const val KTOR_STATEMENT = "io.ktor.client.statement"

private val structuredMediaTypes = setOf("application/json", "application/yaml", "application/x-yaml", "*/*")

/** True for a type rendered as `String`: the `ContentNegotiation` plugin of Ktor neither encodes nor decodes it. */
private fun DomainTypeSpec?.isKotlinString(stringFormatTypes: Map<String, StringFormatType>): Boolean =
    this is DomainTypeSpec.PrimitiveSpec &&
        kind == DomainTypeSpec.PrimitiveSpec.KindSpec.STRING &&
        stringFormatType(stringFormatTypes) == null

/** True when the body is a JSON (or YAML) string, unlike the one of a `text/plain` response. */
internal fun ResponseEntrySpec.isJsonString(stringFormatTypes: Map<String, StringFormatType>): Boolean =
    contentTypes.isEmpty() && !isJsonSequence && bodyType.isKotlinString(stringFormatTypes)

/** True when the body is a JSON (or YAML) string, unlike the one of a `text/plain` request. */
internal fun RequestBodySpec.isJsonString(stringFormatTypes: Map<String, StringFormatType>): Boolean =
    type.isKotlinString(stringFormatTypes) && contentTypes.any { it.lowercase() in structuredMediaTypes || it.endsWith("+json") }

/**
 * Builds the private helper that reads a JSON string body. A text without quotes is returned as is: servers often send it
 * in spite of the media type.
 */
internal fun buildDecodeJsonStringFun(): FunSpec {
    val type = TypeVariableName("T", STRING.copy(nullable = true))
    return FunSpec
        .builder(DECODE_JSON_STRING)
        .addModifiers(KModifier.PRIVATE, KModifier.SUSPEND, KModifier.INLINE)
        .addTypeVariable(type.copy(reified = true))
        .addParameter("response", ClassName(KTOR_STATEMENT, "HttpResponse"))
        .returns(type)
        .addStatement("val text = response.%M()", MemberName(KTOR_STATEMENT, "bodyAsText"))
        .addStatement("val isJson = text.trimStart().startsWith('\"') || (null is T && text.trim() == %S)", "null")
        .addStatement("return if (isJson) configuration.json.decodeFromString<T>(text) else text as T")
        .build()
}
