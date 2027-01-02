package org.litote.openapi.ktor.client.generator.adapter.renderer

import com.squareup.kotlinpoet.AnnotationSpec
import com.squareup.kotlinpoet.ClassName
import com.squareup.kotlinpoet.FileSpec
import com.squareup.kotlinpoet.FunSpec
import com.squareup.kotlinpoet.KModifier
import com.squareup.kotlinpoet.NOTHING
import com.squareup.kotlinpoet.ParameterizedTypeName.Companion.parameterizedBy
import com.squareup.kotlinpoet.PropertySpec
import com.squareup.kotlinpoet.TypeName
import com.squareup.kotlinpoet.TypeSpec
import com.squareup.kotlinpoet.TypeVariableName
import kotlinx.serialization.Serializable
import org.litote.openapi.ktor.client.generator.port.ApiFileSystemWriter

private const val OPTIONAL_CLASS = "Optional"

/** The names of the generated `Optional` type. */
internal class OptionalTypes(
    packageName: String,
) {
    val optional: ClassName = ClassName(packageName, OPTIONAL_CLASS)
    val absent: ClassName = optional.nestedClass("Absent")
    val value: ClassName = optional.nestedClass("Value")
    val serializer: ClassName = ClassName(packageName, "OptionalSerializer")

    fun of(type: TypeName): TypeName = optional.parameterizedBy(type)
}

/**
 * Generates the type of the properties that can be absent, null or have a value, next to `ClientConfiguration`.
 *
 * `Absent` is never written: it is always the default value of a property that is not encoded with this value.
 */
internal class OptionalGenerator(
    private val clientPackage: String,
    private val outputDirectory: String,
    private val fileSystemWriter: ApiFileSystemWriter,
) {
    private companion object {
        const val VALUE_PROPERTY = "value"
        const val VALUE_OR_NULL_PROPERTY = "valueOrNull"
        const val VALUE_SERIALIZER_PROPERTY = "valueSerializer"
        val kSerializer: ClassName = ClassName("kotlinx.serialization", "KSerializer")
        val serializationException: ClassName = ClassName("kotlinx.serialization", "SerializationException")
        val serialDescriptor: ClassName = ClassName("kotlinx.serialization.descriptors", "SerialDescriptor")
        val encoder: ClassName = ClassName("kotlinx.serialization.encoding", "Encoder")
        val decoder: ClassName = ClassName("kotlinx.serialization.encoding", "Decoder")
        val t: TypeVariableName = TypeVariableName("T")
        val outT: TypeVariableName = TypeVariableName("T", variance = KModifier.OUT)
    }

    private val types = OptionalTypes(clientPackage)

    fun render() {
        val fileSpec =
            FileSpec
                .builder(clientPackage, OPTIONAL_CLASS)
                .addType(buildOptional())
                .addType(buildSerializer())
                .build()
        fileSystemWriter.write(fileSpec.toGeneratedFile(), outputDirectory)
    }

    private fun buildOptional(): TypeSpec =
        TypeSpec
            .interfaceBuilder(types.optional)
            .addKdoc("An optional property that accepts null: it is [Absent] from the JSON, or has a [Value], which can be null.\n")
            .addModifiers(KModifier.SEALED)
            .addAnnotation(AnnotationSpec.builder(Serializable::class).addMember("with = %T::class", types.serializer).build())
            .addTypeVariable(outT)
            .addProperty(
                PropertySpec
                    .builder(VALUE_OR_NULL_PROPERTY, t.copy(nullable = true))
                    .addKdoc("The value, or null when the property is absent or null.\n")
                    .build(),
            ).addType(
                TypeSpec
                    .objectBuilder(types.absent)
                    .addKdoc("The property is not in the JSON.\n")
                    .addModifiers(KModifier.DATA)
                    .addSuperinterface(types.of(NOTHING))
                    .addProperty(valueOrNull(NOTHING, "null"))
                    .build(),
            ).addType(
                TypeSpec
                    .classBuilder(types.value)
                    .addKdoc("The property is in the JSON, even when [value] is null.\n")
                    .addModifiers(KModifier.DATA)
                    .addTypeVariable(outT)
                    .addSuperinterface(types.of(t))
                    .primaryConstructor(FunSpec.constructorBuilder().addParameter(VALUE_PROPERTY, t).build())
                    .addProperty(PropertySpec.builder(VALUE_PROPERTY, t).initializer(VALUE_PROPERTY).build())
                    .addProperty(valueOrNull(t, VALUE_PROPERTY))
                    .build(),
            ).build()

    private fun valueOrNull(
        type: TypeName,
        expression: String,
    ): PropertySpec =
        PropertySpec
            .builder(VALUE_OR_NULL_PROPERTY, type.copy(nullable = true), KModifier.OVERRIDE)
            .getter(FunSpec.getterBuilder().addStatement("return $expression").build())
            .build()

    private fun buildSerializer(): TypeSpec {
        val valueSerializer = kSerializer.parameterizedBy(t)
        return TypeSpec
            .classBuilder(types.serializer)
            .addKdoc("Reads and writes an [%T] as its value.\n", types.optional)
            .addTypeVariable(t)
            .addSuperinterface(kSerializer.parameterizedBy(types.of(t)))
            .primaryConstructor(FunSpec.constructorBuilder().addParameter(VALUE_SERIALIZER_PROPERTY, valueSerializer).build())
            .addProperty(
                PropertySpec
                    .builder(VALUE_SERIALIZER_PROPERTY, valueSerializer, KModifier.PRIVATE)
                    .initializer(VALUE_SERIALIZER_PROPERTY)
                    .build(),
            ).addProperty(
                PropertySpec
                    .builder("descriptor", serialDescriptor, KModifier.OVERRIDE)
                    .initializer("$VALUE_SERIALIZER_PROPERTY.descriptor")
                    .build(),
            ).addFunction(
                FunSpec
                    .builder("serialize")
                    .addModifiers(KModifier.OVERRIDE)
                    .addParameter("encoder", encoder)
                    .addParameter(VALUE_PROPERTY, types.of(t))
                    .beginControlFlow("when (value)")
                    .addStatement("is %T -> throw %T(%S)", types.absent, serializationException, "An absent value cannot be serialized")
                    .addStatement("is %T -> encoder.encodeSerializableValue($VALUE_SERIALIZER_PROPERTY, value.value)", types.value)
                    .endControlFlow()
                    .build(),
            ).addFunction(
                FunSpec
                    .builder("deserialize")
                    .addModifiers(KModifier.OVERRIDE)
                    .addParameter("decoder", decoder)
                    .returns(types.of(t))
                    .addStatement("return %T(decoder.decodeSerializableValue($VALUE_SERIALIZER_PROPERTY))", types.value)
                    .build(),
            ).build()
    }
}
