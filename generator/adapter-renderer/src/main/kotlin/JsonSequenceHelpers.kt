package org.litote.openapi.ktor.client.generator.adapter.renderer

import com.squareup.kotlinpoet.ClassName
import com.squareup.kotlinpoet.FunSpec
import com.squareup.kotlinpoet.KModifier
import com.squareup.kotlinpoet.MemberName
import com.squareup.kotlinpoet.ParameterizedTypeName.Companion.parameterizedBy
import com.squareup.kotlinpoet.TypeVariableName

/** Name of the private helper generated in a client class to read a JSON sequence body. */
internal const val DECODE_JSON_SEQUENCE = "decodeJsonSequence"

/** The record separator (RS) that starts each record of an `application/json-seq` body (RFC 7464). */
internal const val JSON_SEQUENCE_RECORD_SEPARATOR = "\u001E"

private const val KOTLINX_FLOW = "kotlinx.coroutines.flow"

internal val flowToListMember = MemberName(KOTLINX_FLOW, "toList")

private val byteReadChannelClass = ClassName("io.ktor.utils.io", "ByteReadChannel")
private val flowClass = ClassName(KOTLINX_FLOW, "Flow")
private val flowMember = MemberName(KOTLINX_FLOW, "flow")
private val readLineMember = MemberName("io.ktor.utils.io", "readLine")

/**
 * Builds the private helper that reads a JSON sequence body (NDJSON, JSON Lines, json-seq) as a cold `Flow` of items:
 * one item per line, blank lines skipped and a leading record separator removed.
 */
internal fun buildDecodeJsonSequenceFun(): FunSpec {
    val itemType = TypeVariableName("T").copy(reified = true)
    return FunSpec
        .builder(DECODE_JSON_SEQUENCE)
        .addModifiers(KModifier.PRIVATE, KModifier.INLINE)
        .addTypeVariable(itemType)
        .addParameter("channel", byteReadChannelClass)
        .returns(flowClass.parameterizedBy(TypeVariableName("T")))
        .beginControlFlow("return %M", flowMember)
        .beginControlFlow("while (true)")
        .addStatement("val line = channel.%M() ?: break", readLineMember)
        .addStatement("val record = line.trim().removePrefix(%S).trim()", JSON_SEQUENCE_RECORD_SEPARATOR)
        .addStatement("if (record.isNotEmpty()) emit(configuration.json.decodeFromString<T>(record))")
        .endControlFlow()
        .endControlFlow()
        .build()
}
