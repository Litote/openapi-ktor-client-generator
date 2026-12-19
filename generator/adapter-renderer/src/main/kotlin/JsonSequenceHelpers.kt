package org.litote.openapi.ktor.client.generator.adapter.renderer

import com.squareup.kotlinpoet.ClassName
import com.squareup.kotlinpoet.FunSpec
import com.squareup.kotlinpoet.KModifier
import com.squareup.kotlinpoet.MemberName
import com.squareup.kotlinpoet.ParameterizedTypeName.Companion.parameterizedBy
import com.squareup.kotlinpoet.TypeVariableName

/** Name of the private helper generated in a client class to read a line-delimited JSON sequence (NDJSON, JSON Lines). */
internal const val DECODE_JSON_SEQUENCE = "decodeJsonSequence"

/** Name of the private helper generated in a client class to read an `application/json-seq` body (RFC 7464). */
internal const val DECODE_JSON_TEXT_SEQUENCE = "decodeJsonTextSequence"

/** The record separator (RS) that starts each record of an `application/json-seq` body (RFC 7464). */
internal const val JSON_SEQUENCE_RECORD_SEPARATOR = "\u001E"

private const val KOTLINX_FLOW = "kotlinx.coroutines.flow"

internal val flowToListMember = MemberName(KOTLINX_FLOW, "toList")

private val byteReadChannelClass = ClassName("io.ktor.utils.io", "ByteReadChannel")
private val flowClass = ClassName(KOTLINX_FLOW, "Flow")
private val flowMember = MemberName(KOTLINX_FLOW, "flow")
private val readLineMember = MemberName("io.ktor.utils.io", "readLine")

/** True for the media types whose records start with a record separator (`application/json-seq`, `*+json-seq`). */
internal fun String.isJsonTextSequenceMediaType(): Boolean = endsWith("json-seq")

/**
 * Builds the private helper that reads a line-delimited JSON sequence body (NDJSON, JSON Lines) as a cold `Flow` of
 * items: one item per line, blank lines skipped.
 */
internal fun buildDecodeJsonSequenceFun(): FunSpec =
    decodeFunBuilder(DECODE_JSON_SEQUENCE)
        .beginControlFlow("return %M", flowMember)
        .beginControlFlow("while (true)")
        .addStatement("val line = channel.%M() ?: break", readLineMember)
        .addStatement("if (line.isNotBlank()) emit(configuration.json.decodeFromString<T>(line))")
        .endControlFlow()
        .endControlFlow()
        .build()

/**
 * Builds the private helper that reads an `application/json-seq` body (RFC 7464) as a cold `Flow` of items: each record
 * starts with a record separator (RS) and runs up to the next one or to the end of the body, so its JSON text can span
 * several lines. Blank records are skipped.
 */
internal fun buildDecodeJsonTextSequenceFun(): FunSpec =
    decodeFunBuilder(DECODE_JSON_TEXT_SEQUENCE)
        .beginControlFlow("return %M", flowMember)
        .addStatement("val record = StringBuilder()")
        .beginControlFlow("while (true)")
        .addStatement("val line = channel.%M() ?: break", readLineMember)
        .beginControlFlow("line.split(%S).forEachIndexed { index, part ->", JSON_SEQUENCE_RECORD_SEPARATOR)
        .beginControlFlow("if (index > 0)")
        .addStatement("if (record.isNotBlank()) emit(configuration.json.decodeFromString<T>(record.toString()))")
        .addStatement("record.clear()")
        .endControlFlow()
        .addStatement("record.append(part).append('\\n')")
        .endControlFlow()
        .endControlFlow()
        .addStatement("if (record.isNotBlank()) emit(configuration.json.decodeFromString<T>(record.toString()))")
        .endControlFlow()
        .build()

private fun decodeFunBuilder(name: String): FunSpec.Builder =
    FunSpec
        .builder(name)
        .addModifiers(KModifier.PRIVATE, KModifier.INLINE)
        .addTypeVariable(TypeVariableName("T").copy(reified = true))
        .addParameter("channel", byteReadChannelClass)
        .returns(flowClass.parameterizedBy(TypeVariableName("T")))
