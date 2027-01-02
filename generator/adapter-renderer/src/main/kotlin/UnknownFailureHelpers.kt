package org.litote.openapi.ktor.client.generator.adapter.renderer

import com.squareup.kotlinpoet.ClassName
import com.squareup.kotlinpoet.FunSpec
import com.squareup.kotlinpoet.KModifier
import com.squareup.kotlinpoet.LONG
import com.squareup.kotlinpoet.MemberName
import com.squareup.kotlinpoet.ParameterSpec
import com.squareup.kotlinpoet.STRING

/** Name of the private helper generated in a client class to read the body of a response that has no declared type. */
internal const val RAW_BODY_TEXT = "rawBodyText"

private const val CHUNK_SIZE = 8192

/** The size after which the streaming variant of an operation stops reading: the body may be large, or have no end. */
internal const val STREAMING_RAW_BODY_LIMIT = 1_048_576L

/**
 * Builds the private helper that reads the body of a response as text: null when it is empty or cannot be read, since the
 * status and the headers are still useful.
 *
 * It only calls functions that exist in every Ktor 3 version: `readBuffer(Long)`, which replaces the deprecated `readRemaining`
 * and `readBuffer(Int)`, was added in Ktor 3.6.
 */
internal fun buildRawBodyTextFun(): FunSpec =
    FunSpec
        .builder(RAW_BODY_TEXT)
        .addModifiers(KModifier.PRIVATE, KModifier.SUSPEND)
        .addParameter("response", ClassName("io.ktor.client.statement", "HttpResponse"))
        .addParameter(ParameterSpec.builder("limit", LONG).defaultValue("Long.MAX_VALUE").build())
        .returns(STRING.copy(nullable = true))
        .beginControlFlow("return try")
        .addStatement(
            "val charset = response.%M() ?: %T.UTF_8",
            MemberName("io.ktor.http", "charset"),
            ClassName("io.ktor.utils.io.charsets", "Charsets"),
        ).addStatement("val channel = response.%M()", MemberName("io.ktor.client.statement", "bodyAsChannel"))
        .addStatement("val content = %T()", ClassName("kotlinx.io", "Buffer"))
        .addStatement("val chunk = ByteArray(%L)", CHUNK_SIZE)
        .beginControlFlow("while (content.size < limit)")
        .addStatement("val size = channel.%M(chunk)", MemberName("io.ktor.utils.io", "readAvailable"))
        .addStatement("if (size < 0) break")
        .addStatement("content.write(chunk, 0, size)")
        .endControlFlow()
        .addStatement("content.%M(charset).ifEmpty { null }", MemberName("io.ktor.utils.io.core", "readText"))
        .nextControlFlow("catch (e: %T)", ClassName("kotlin.coroutines.cancellation", "CancellationException"))
        .addStatement("throw e")
        .nextControlFlow("catch (_: %T)", ClassName("kotlin", "Exception"))
        .addStatement("null")
        .endControlFlow()
        .build()
