package org.litote.openapi.ktor.client.generator.adapter.renderer

import com.squareup.kotlinpoet.ANY
import com.squareup.kotlinpoet.AnnotationSpec
import com.squareup.kotlinpoet.ClassName
import com.squareup.kotlinpoet.FunSpec
import com.squareup.kotlinpoet.INT
import com.squareup.kotlinpoet.KModifier
import com.squareup.kotlinpoet.NOTHING
import com.squareup.kotlinpoet.ParameterSpec
import com.squareup.kotlinpoet.ParameterizedTypeName.Companion.parameterizedBy
import com.squareup.kotlinpoet.PropertySpec
import com.squareup.kotlinpoet.STRING
import com.squareup.kotlinpoet.THROWABLE
import com.squareup.kotlinpoet.TypeName
import com.squareup.kotlinpoet.TypeSpec
import com.squareup.kotlinpoet.UNIT
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient
import org.litote.openapi.ktor.client.generator.domain.DomainTypeSpec
import org.litote.openapi.ktor.client.generator.domain.DomainTypeSpec.PrimitiveSpec.KindSpec
import org.litote.openapi.ktor.client.generator.domain.ResponseHeaderSpec
import org.litote.openapi.ktor.client.generator.port.StringFormatType
import org.litote.openapi.ktor.client.generator.domain.ResponseEntrySpec as DomainResponseEntry

/**
 * Builds response types for API operations.
 *
 * The response types implement the common interfaces of [responseTypes]: the sealed class of an operation is an
 * `OperationResponse<T>`, `T` being the body type of its successful responses (`Unit` without body, `Any?` when they
 * differ, `Nothing` without successful response).
 *
 * In streaming mode, the binary bodies of successful responses are typed `ByteReadChannel`, their JSON sequences
 * `Flow<Item>`, and the response types are plain classes, neither serializable nor data classes, since a channel can be
 * neither serialized nor compared.
 */
internal class ResponseBuilder(
    private val responseTypes: OperationResponseTypes,
    private val stringFormatTypes: Map<String, StringFormatType> = emptyMap(),
) {
    private companion object {
        val serializableAnnotation: AnnotationSpec = AnnotationSpec.builder(Serializable::class).build()
        val transientAnnotation: AnnotationSpec = AnnotationSpec.builder(Transient::class).build()
        val headersClass: ClassName = ClassName("io.ktor.http", "Headers")
        val byteReadChannelClass: ClassName = ClassName("io.ktor.utils.io", "ByteReadChannel")
        val flowClass: ClassName = ClassName("kotlinx.coroutines.flow", "Flow")
        const val HEADERS_PROPERTY = "headers"
        const val BODY_PROPERTY = "body"
        const val STATUS_CODE_PROPERTY = "statusCode"
        const val RAW_BODY_PROPERTY = "rawBody"
        const val CAUSE_PROPERTY = "cause"
        val nullableInt: TypeName = INT.copy(nullable = true)
    }

    private data class ResponseGroup(
        val typeName: TypeName?,
        val isSuccess: Boolean,
        val statusCodes: List<Int>,
        val statusRanges: List<Int>,
        val isDefault: Boolean,
        val headers: List<ResponseHeaderSpec>,
        val isStreamedBody: Boolean,
        val jsonSequenceItemTypeName: TypeName?,
        val isJsonTextSequence: Boolean,
        val isJsonString: Boolean,
    ) {
        /**
         * Tells apart the classes of an operation: `Default` for the group of the `default` response, which covers
         * every undeclared status code, otherwise its first declared status (`404` or `4XX`).
         */
        val statusLabel: String
            get() =
                when {
                    isDefault -> "Default"
                    statusCodes.isNotEmpty() -> statusCodes.first().toString()
                    else -> "${statusRanges.first()}XX"
                }
    }

    /**
     * Builds the sealed response class and its subclasses for an operation.
     *
     * @param streaming true to build the types of the streaming variant of the operation: the binary bodies of successful
     *   responses are then a `ByteReadChannel`, and their JSON sequences a `Flow` of their items
     */
    fun buildResponseTypes(
        responses: List<DomainResponseEntry>,
        clientBuilder: TypeSpec.Builder,
        responseBaseName: String,
        responseSealedClass: ClassName,
        modelPackage: String,
        modelPackageOverrides: Map<String, String> = emptyMap(),
        streaming: Boolean = false,
    ): List<RenderedResponseEntry> {
        val grouped = groupResponses(responses, responseSealedClass, modelPackage, modelPackageOverrides, streaming)
        val successType = successType(grouped)
        clientBuilder.addType(createSealedResponseClass(responseSealedClass.simpleName, successType, streaming))
        val entries = buildResponseEntries(grouped, clientBuilder, responseBaseName, responseSealedClass, successType, streaming)
        addUnknownFailureType(clientBuilder, responseBaseName, responseSealedClass, streaming)
        return entries
    }

    /** Annotates [this] with `@Serializable`, unless the response types are built for streaming. */
    private fun TypeSpec.Builder.serializableUnless(streaming: Boolean): TypeSpec.Builder =
        apply { if (!streaming) addAnnotation(serializableAnnotation) }

    /** Makes [this] a data class, unless the response types are built for streaming. */
    private fun TypeSpec.Builder.dataUnless(streaming: Boolean): TypeSpec.Builder = apply { if (!streaming) addModifiers(KModifier.DATA) }

    private fun successType(grouped: List<ResponseGroup>): TypeName {
        val bodyTypes = grouped.filter { it.isSuccess }.map { it.typeName ?: UNIT }.distinct()
        return when (bodyTypes.size) {
            0 -> NOTHING
            1 -> bodyTypes.single()
            else -> ANY.copy(nullable = true)
        }
    }

    private fun createSealedResponseClass(
        responseSealedName: String,
        successType: TypeName,
        streaming: Boolean,
    ): TypeSpec =
        TypeSpec
            .classBuilder(responseSealedName)
            .addModifiers(KModifier.SEALED)
            .serializableUnless(streaming)
            .addSuperinterface(responseTypes.response.parameterizedBy(successType))
            .addProperty(PropertySpec.builder(HEADERS_PROPERTY, headersClass, KModifier.ABSTRACT, KModifier.OVERRIDE).build())
            .build()

    private fun groupResponses(
        responses: List<DomainResponseEntry>,
        responseSealedClass: ClassName,
        modelPackage: String,
        modelPackageOverrides: Map<String, String>,
        streaming: Boolean,
    ): List<ResponseGroup> {
        val grouped: List<ResponseGroup> =
            responses.map { entry ->
                val isStreamedBody = streaming && entry.isSuccess && entry.isStreamable
                val inlineTypeOwner = responseSealedClass.enclosingClassName()
                val bodyTypeName = entry.bodyType?.toTypeName(modelPackage, modelPackageOverrides, stringFormatTypes, inlineTypeOwner)
                val jsonSequenceItemTypeName =
                    entry.jsonSequenceItemType()?.toTypeName(modelPackage, modelPackageOverrides, stringFormatTypes, inlineTypeOwner)
                ResponseGroup(
                    typeName =
                        when {
                            !isStreamedBody -> bodyTypeName
                            jsonSequenceItemTypeName != null -> flowClass.parameterizedBy(jsonSequenceItemTypeName)
                            else -> byteReadChannelClass
                        },
                    isSuccess = entry.isSuccess,
                    statusCodes = entry.statusCodes,
                    statusRanges = entry.statusRanges,
                    isDefault = entry.isDefault,
                    headers = entry.headers,
                    isStreamedBody = isStreamedBody,
                    jsonSequenceItemTypeName = jsonSequenceItemTypeName,
                    isJsonTextSequence = entry.isJsonTextSequence,
                    isJsonString = entry.isJsonString(stringFormatTypes),
                )
            }

        if (grouped.isEmpty()) {
            error("no response specified")
        }
        return grouped
    }

    private fun buildResponseEntries(
        grouped: List<ResponseGroup>,
        clientBuilder: TypeSpec.Builder,
        responseBaseName: String,
        responseSealedClass: ClassName,
        successType: TypeName,
        streaming: Boolean,
    ): List<RenderedResponseEntry> =
        grouped.mapIndexed { index, group ->
            val suffix = determineClassNameSuffix(index, group, grouped)
            val responseTypeName = "${responseBaseName}Response$suffix"
            clientBuilder.addType(createResponseType(responseTypeName, group, responseSealedClass, successType, streaming))
            RenderedResponseEntry(
                statusCodes = group.statusCodes,
                bodyTypeName = group.typeName,
                className = responseSealedClass.peerClass(responseTypeName),
                isSuccess = group.isSuccess,
                statusRanges = group.statusRanges,
                isDefault = group.isDefault,
                isStreamedBody = group.isStreamedBody,
                jsonSequenceItemTypeName = group.jsonSequenceItemTypeName,
                isJsonTextSequence = group.isJsonTextSequence,
                isJsonString = group.isJsonString,
            )
        }

    // The last success (resp. failure) class keeps the short name, the other ones are named after their status.
    // Successes and failures are not contiguous: a `2XX` range comes after the explicit failure codes.
    private fun determineClassNameSuffix(
        index: Int,
        group: ResponseGroup,
        all: List<ResponseGroup>,
    ): String {
        val category = if (group.isSuccess) "Success" else "Failure"
        val isLastOfCategory = all.drop(index + 1).none { it.isSuccess == group.isSuccess }
        return if (isLastOfCategory) category else "$category${group.statusLabel}"
    }

    private fun createResponseType(
        name: String,
        group: ResponseGroup,
        superclass: ClassName,
        successType: TypeName,
        streaming: Boolean,
    ): TypeSpec {
        val constructorBuilder = FunSpec.constructorBuilder()
        val typeBuilder =
            TypeSpec
                .classBuilder(name)
                .dataUnless(streaming)
                .serializableUnless(streaming)
                .superclass(superclass)
                .addSuperinterface(
                    if (group.isSuccess) {
                        responseTypes.success.parameterizedBy(successType)
                    } else {
                        responseTypes.failure.parameterizedBy(group.typeName ?: UNIT)
                    },
                )
        val typeName = group.typeName
        if (typeName != null) {
            constructorBuilder.addParameter(BODY_PROPERTY, typeName)
            typeBuilder.addProperty(PropertySpec.builder(BODY_PROPERTY, typeName, KModifier.OVERRIDE).initializer(BODY_PROPERTY).build())
        } else {
            typeBuilder.addProperty(
                PropertySpec
                    .builder(BODY_PROPERTY, UNIT, KModifier.OVERRIDE)
                    .getter(FunSpec.getterBuilder().addStatement("return %T", UNIT).build())
                    .build(),
            )
        }
        addHeadersProperty(constructorBuilder, typeBuilder, streaming)
        group.headers.forEach { typeBuilder.addProperty(buildTypedHeaderProperty(it)) }
        return typeBuilder.primaryConstructor(constructorBuilder.build()).build()
    }

    private fun addHeadersProperty(
        constructorBuilder: FunSpec.Builder,
        typeBuilder: TypeSpec.Builder,
        streaming: Boolean,
    ) {
        constructorBuilder.addParameter(
            ParameterSpec
                .builder(HEADERS_PROPERTY, headersClass)
                .defaultValue("%T.Empty", headersClass)
                .build(),
        )
        typeBuilder.addProperty(
            PropertySpec
                .builder(HEADERS_PROPERTY, headersClass, KModifier.OVERRIDE)
                .apply { if (!streaming) addAnnotation(transientAnnotation) }
                .initializer(HEADERS_PROPERTY)
                .build(),
        )
    }

    private fun addOptionalProperty(
        constructorBuilder: FunSpec.Builder,
        typeBuilder: TypeSpec.Builder,
        name: String,
        type: TypeName,
        isTransient: Boolean = false,
    ) {
        constructorBuilder.addParameter(ParameterSpec.builder(name, type).defaultValue("null").build())
        typeBuilder.addProperty(
            PropertySpec
                .builder(name, type, KModifier.OVERRIDE)
                .apply { if (isTransient) addAnnotation(transientAnnotation) }
                .initializer(name)
                .build(),
        )
    }

    private fun buildTypedHeaderProperty(header: ResponseHeaderSpec): PropertySpec {
        val conversion =
            when (header.type.kind) {
                KindSpec.STRING -> ""
                KindSpec.INT -> "?.toIntOrNull()"
                KindSpec.LONG -> "?.toLongOrNull()"
                KindSpec.DOUBLE -> "?.toDoubleOrNull()"
                KindSpec.FLOAT -> "?.toFloatOrNull()"
                KindSpec.BOOLEAN -> "?.toBooleanStrictOrNull()"
            }
        val builder =
            PropertySpec
                .builder(header.propertyName, header.type.toTypeName("").copy(nullable = true))
                .getter(
                    FunSpec
                        .getterBuilder()
                        .addStatement("return %N[%S]$conversion", HEADERS_PROPERTY, header.originalName)
                        .build(),
                )
        header.description?.let { builder.addKdoc("%L\n", it) }
        return builder.build()
    }

    private fun addUnknownFailureType(
        clientBuilder: TypeSpec.Builder,
        responseBaseName: String,
        superclass: ClassName,
        streaming: Boolean,
    ) {
        clientBuilder.addType(
            TypeSpec
                .classBuilder("${responseBaseName}ResponseUnknownFailure")
                .dataUnless(streaming)
                .serializableUnless(streaming)
                .addProperty(
                    PropertySpec.builder(STATUS_CODE_PROPERTY, nullableInt, KModifier.OVERRIDE).initializer(STATUS_CODE_PROPERTY).build(),
                ).superclass(superclass)
                .addSuperinterface(responseTypes.unknownFailure)
                .apply {
                    val constructorBuilder = FunSpec.constructorBuilder().addParameter(STATUS_CODE_PROPERTY, nullableInt)
                    addHeadersProperty(constructorBuilder, this, streaming)
                    addOptionalProperty(constructorBuilder, this, RAW_BODY_PROPERTY, STRING.copy(nullable = true))
                    addOptionalProperty(constructorBuilder, this, CAUSE_PROPERTY, THROWABLE.copy(nullable = true), isTransient = !streaming)
                    primaryConstructor(constructorBuilder.build())
                }.build(),
        )
    }
}

internal data class RenderedResponseEntry(
    val statusCodes: List<Int>,
    val bodyTypeName: TypeName?,
    val className: ClassName,
    val isSuccess: Boolean,
    /** Status code ranges: `4` for `4XX`. */
    val statusRanges: List<Int> = emptyList(),
    /** True when the entry is the `default` response (see `ResponseEntrySpec`). */
    val isDefault: Boolean = false,
    /**
     * True when the body is read while it is received, in the streaming variant of an operation: as a `ByteReadChannel`
     * for a binary response, as a `Flow` of [jsonSequenceItemTypeName] for a JSON sequence.
     */
    val isStreamedBody: Boolean = false,
    /** The type of the items of a JSON sequence body (NDJSON, JSON Lines, json-seq), null for another body. */
    val jsonSequenceItemTypeName: TypeName? = null,
    /** True when the JSON sequence is an `application/json-seq` body, whose records are separated by RS, not by lines. */
    val isJsonTextSequence: Boolean = false,
    /** True when the body is a JSON string, which Ktor would return with its quotes. */
    val isJsonString: Boolean = false,
)

/** True when this response is an `application/json-seq` sequence (RFC 7464), whose records can span several lines. */
internal val DomainResponseEntry.isJsonTextSequence: Boolean
    get() = isJsonSequence && contentTypes.any { it.isJsonTextSequenceMediaType() }

/** True when the body of this response can be read while it is received: a binary body or a JSON sequence. */
internal val DomainResponseEntry.isStreamable: Boolean
    get() = bodyType is DomainTypeSpec.BinaryTypeSpec || jsonSequenceItemType() != null

/** The type of the items of this JSON sequence response, null for another response. */
private fun DomainResponseEntry.jsonSequenceItemType(): DomainTypeSpec? =
    if (isJsonSequence) (bodyType as? DomainTypeSpec.ListTypeSpec)?.element else null
