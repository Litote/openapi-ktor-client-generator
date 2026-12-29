package org.litote.openapi.ktor.client.generator.adapter.renderer

import com.squareup.kotlinpoet.AnnotationSpec
import com.squareup.kotlinpoet.ClassName
import com.squareup.kotlinpoet.CodeBlock
import com.squareup.kotlinpoet.FileSpec
import com.squareup.kotlinpoet.FunSpec
import com.squareup.kotlinpoet.KModifier
import com.squareup.kotlinpoet.MemberName
import com.squareup.kotlinpoet.ParameterSpec
import com.squareup.kotlinpoet.ParameterizedTypeName.Companion.parameterizedBy
import com.squareup.kotlinpoet.PropertySpec
import com.squareup.kotlinpoet.STRING
import com.squareup.kotlinpoet.TypeAliasSpec
import com.squareup.kotlinpoet.TypeName
import com.squareup.kotlinpoet.TypeSpec
import com.squareup.kotlinpoet.TypeSpec.Companion.anonymousClassBuilder
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonPrimitive
import org.litote.openapi.ktor.client.generator.ApiGeneratorModule
import org.litote.openapi.ktor.client.generator.adapter.writer.KotlinPoetFileWriter
import org.litote.openapi.ktor.client.generator.domain.DomainTypeSpec
import org.litote.openapi.ktor.client.generator.domain.ModelPropertySpec
import org.litote.openapi.ktor.client.generator.domain.ModelSpec
import org.litote.openapi.ktor.client.generator.domain.SubtypeHint
import org.litote.openapi.ktor.client.generator.domain.enumFieldNames
import org.litote.openapi.ktor.client.generator.port.ApiFileSystemWriter
import org.litote.openapi.ktor.client.generator.port.ApiModelGeneratorConfig
import org.litote.openapi.ktor.client.generator.port.StringFormatType
import org.litote.openapi.ktor.client.generator.stringFormatTypes

public class ApiModelGenerator public constructor(
    private val modelPackage: String,
    private val outputDirectory: String,
    private val fileSystemWriter: ApiFileSystemWriter = KotlinPoetFileWriter(),
    private val modelPackageOverrides: Map<String, String> = emptyMap(),
    /**
     * Fallback package for model type references not found in [modelPackageOverrides].
     * Defaults to [modelPackage]. Set to the global shared model package when this generator
     * produces models for a per-group subproject, so that references to global shared models
     * resolve to the correct package and generate the correct import statement.
     */
    private val fallbackModelPackage: String = modelPackage,
    private val modules: List<ApiGeneratorModule> = emptyList(),
    /**
     * Package of the string format serializers generated next to `ClientConfiguration`.
     * When null, model properties use the default serializer of their type.
     */
    private val clientPackage: String? = null,
) : ApiModelGeneratorConfig {
    private val stringFormatTypes: Map<String, StringFormatType> = modules.stringFormatTypes()

    private companion object {
        private const val KSJ_PACKAGE = "kotlinx.serialization.json"

        val serializerName: MemberName = MemberName("kotlinx.serialization.builtins", "serializer")
        val jsonObject: ClassName = ClassName(KSJ_PACKAGE, "JsonObject")
        val jsonClassDiscriminator: ClassName = ClassName(KSJ_PACKAGE, "JsonClassDiscriminator")
        val experimentalSerializationApi: ClassName = ClassName("kotlinx.serialization", "ExperimentalSerializationApi")
        val optIn: ClassName = ClassName("kotlin", "OptIn")
        val jsonContentPolymorphicSerializer: ClassName = ClassName(KSJ_PACKAGE, "JsonContentPolymorphicSerializer")
        val jsonPrimitiveFunction: MemberName = MemberName(KSJ_PACKAGE, "JsonPrimitive")
        val jsonElement: ClassName = ClassName(KSJ_PACKAGE, "JsonElement")
        val deserializationStrategy: ClassName = ClassName("kotlinx.serialization", "DeserializationStrategy")
    }

    /**
     * If set, this value will be used as the default value for enum properties.
     * This is useful when the API may return values that are not defined in the enum, and you want
     * to avoid deserialization errors by providing a default value.
     * The default enum value is added as the last constant in the generated enum class and is used
     * when deserialization encounters an unknown value.
     */
    override var defaultEnumValue: String? = null

    public fun buildModel(spec: ModelSpec): TypeSpec? {
        val transformedSpec = modules.fold(spec) { acc, m -> m.transformModelSpec(acc) }
        return when (transformedSpec) {
            is ModelSpec.EnumSpec -> buildEnumClass(transformedSpec.name, transformedSpec.values)
            is ModelSpec.DataClassSpec -> buildDataClass(transformedSpec)
            is ModelSpec.ObjectSpec -> buildObjectClass(transformedSpec)
            is ModelSpec.SealedClassSpec -> buildSealedClass(transformedSpec)
            is ModelSpec.AliasSpec -> null
            is ModelSpec.InterfaceSpec -> buildInterfaceClass(transformedSpec)
        }
    }

    private fun buildEnumClass(
        name: String,
        values: List<String>,
    ): TypeSpec =
        TypeSpec
            .enumBuilder(name)
            .addAnnotation(AnnotationSpec.builder(Serializable::class).build())
            .apply {
                enumFieldNames(values).forEach { [value, fieldName] ->
                    addEnumConstant(
                        fieldName,
                        anonymousClassBuilder()
                            .addAnnotation(
                                AnnotationSpec
                                    .builder(SerialName::class)
                                    .addMember("%S", value)
                                    .build(),
                            ).build(),
                    )
                }
                defaultEnumValue?.apply {
                    addEnumConstant(this)
                }
                addFunction(serialNameFun(name))
            }.build()

    private fun buildObjectClass(spec: ModelSpec.ObjectSpec): TypeSpec =
        TypeSpec
            .objectBuilder(spec.name)
            .addAnnotation(AnnotationSpec.builder(Serializable::class).build())
            .apply {
                spec.sealedParentName?.let { sealedParentName ->
                    superclass(
                        ClassName(modelPackageOverrides.getOrDefault(sealedParentName, fallbackModelPackage), sealedParentName),
                    )
                    spec.discriminatorValue?.let { serialName ->
                        addAnnotation(
                            AnnotationSpec
                                .builder(SerialName::class)
                                .addMember("%S", serialName)
                                .build(),
                        )
                    }
                }
            }.build()

    private fun buildInterfaceClass(spec: ModelSpec.InterfaceSpec): TypeSpec =
        TypeSpec
            .interfaceBuilder(spec.name)
            .apply {
                spec.properties.forEach { (val type, val camelCaseName, val nestedModels) ->
                    val typeName = type.toTypeName(fallbackModelPackage, modelPackageOverrides, stringFormatTypes)
                    addProperty(PropertySpec.builder(camelCaseName, typeName).build())
                    nestedModels.forEach { nestedModel -> buildModel(nestedModel)?.let { addType(it) } }
                }
            }.build()

    private fun buildSealedClass(spec: ModelSpec.SealedClassSpec): TypeSpec {
        val sealedClassName = ClassName(modelPackage, spec.name)
        val serializableAnnotation =
            if (spec.subtypeHints != null) {
                val companionClass = ClassName(modelPackage, spec.name, "Companion")
                AnnotationSpec.builder(Serializable::class).addMember("with = %T::class", companionClass).build()
            } else {
                AnnotationSpec.builder(Serializable::class).build()
            }
        return TypeSpec
            .classBuilder(spec.name)
            .addModifiers(KModifier.SEALED)
            .addAnnotation(serializableAnnotation)
            .apply {
                spec.discriminatorPropertyName?.let { discriminatorProp ->
                    addAnnotation(
                        AnnotationSpec
                            .builder(jsonClassDiscriminator)
                            .addMember("%S", discriminatorProp)
                            .build(),
                    )
                }
                spec.subtypeHints?.let { hints ->
                    addType(buildPolymorphicSerializerCompanion(sealedClassName, hints))
                }
            }.build()
    }

    private fun buildPolymorphicSerializerCompanion(
        sealedClassName: ClassName,
        subtypeHints: List<SubtypeHint>,
    ): TypeSpec {
        val superclass = jsonContentPolymorphicSerializer.parameterizedBy(sealedClassName)
        val returnType: TypeName = deserializationStrategy.parameterizedBy(sealedClassName)
        val selectFun =
            FunSpec
                .builder("selectDeserializer")
                .addModifiers(KModifier.OVERRIDE)
                .addParameter("element", jsonElement)
                .returns(returnType)
                .addCode(buildSelectDeserializerBody(subtypeHints))
                .build()
        return TypeSpec
            .companionObjectBuilder()
            .superclass(superclass)
            .addSuperclassConstructorParameter("%T::class", sealedClassName)
            .addFunction(selectFun)
            .build()
    }

    private fun buildSelectDeserializerBody(subtypeHints: List<SubtypeHint>): CodeBlock {
        val sorted = subtypeHints.sortedByDescending { it.requiredSerialNames.size }
        val code = CodeBlock.builder()
        code.addStatement("val keys = (element as? %T)?.keys ?: emptySet()", jsonObject)
        code.beginControlFlow("return when")
        for (i in sorted.indices) {
            (val subtypeName, val requiredSerialNames) = sorted[i]
            val subtypeClass =
                ClassName(modelPackageOverrides.getOrDefault(subtypeName, fallbackModelPackage), subtypeName)
            if (i < sorted.size - 1) {
                val placeholders = requiredSerialNames.joinToString(", ") { "%S" }
                val args: Array<Any> = (requiredSerialNames + listOf(subtypeClass)).toTypedArray()
                code.addStatement(
                    "listOf($placeholders).all·{·it·in·keys·}·->·%T.serializer()",
                    *args,
                )
            } else {
                code.addStatement("else -> %T.serializer()", subtypeClass)
            }
        }
        code.endControlFlow()
        return code.build()
    }

    private fun buildDataClass(spec: ModelSpec.DataClassSpec): TypeSpec =
        TypeSpec
            .classBuilder(spec.name)
            .addModifiers(KModifier.DATA)
            .addAnnotation(AnnotationSpec.builder(Serializable::class).build())
            .apply {
                spec.sealedParentName?.let { sealedParentName ->
                    superclass(
                        ClassName(modelPackageOverrides.getOrDefault(sealedParentName, fallbackModelPackage), sealedParentName),
                    )
                    spec.discriminatorValue?.let { serialName ->
                        addAnnotation(
                            AnnotationSpec
                                .builder(SerialName::class)
                                .addMember("%S", serialName)
                                .build(),
                        )
                    }
                }
                spec.interfaceParentNames.forEach { interfaceName ->
                    addSuperinterface(
                        ClassName(modelPackageOverrides.getOrDefault(interfaceName, fallbackModelPackage), interfaceName),
                    )
                }
            }.primaryConstructor(
                FunSpec
                    .constructorBuilder()
                    .apply {
                        spec.properties.forEach { property ->
                            addParameter(buildPropertyParameter(property))
                        }
                    }.build(),
            ).apply {
                spec.properties.forEach { property ->
                    addProperty(buildPropertySpec(property))
                    property.nestedModels.forEach { nestedModel ->
                        buildModel(nestedModel)?.let { addType(it) }
                    }
                }
            }.build()

    private fun ModelPropertySpec.serializableTypeName(): TypeName =
        type.toTypeName(fallbackModelPackage, modelPackageOverrides, stringFormatTypes, formatSerializerPackage = clientPackage)

    private fun buildPropertyParameter(property: ModelPropertySpec): ParameterSpec {
        val typeName = property.serializableTypeName()
        val builder = ParameterSpec.builder(property.camelCaseName, typeName)
        val defaultValueString = computePropertyDefaultValue(property)
        val formatType = property.type.stringFormatType(stringFormatTypes)
        when {
            defaultValueString == null -> {
                // No default value: the constructor parameter is mandatory
            }

            formatType != null && defaultValueString != "null" -> {
                builder.defaultValue(stringLiteralCodeBlock(defaultValueString, formatType))
            }

            property.type is DomainTypeSpec.JsonTypeSpec && defaultValueString != "null" -> {
                builder.defaultValue(jsonLiteralCodeBlock(defaultValueString))
            }

            else -> {
                val format = computeDefaultValueFormat(property, defaultValueString)
                builder.defaultValue(format, defaultValueString)
            }
        }
        return builder.build()
    }

    /** The `JsonPrimitive(…)` call creating the string, number or boolean of this [jsonText]. */
    private fun jsonLiteralCodeBlock(jsonText: String): CodeBlock {
        val value = Json.parseToJsonElement(jsonText).jsonPrimitive
        return CodeBlock.of(if (value.isString) "%M(%S)" else "%M(%L)", jsonPrimitiveFunction, value.content)
    }

    private fun computePropertyDefaultValue(property: ModelPropertySpec): String? =
        when {
            property.schemaDefaultValue != null -> {
                val raw = property.schemaDefaultValue
                if (raw == "null" || !property.isEnum) {
                    raw
                } else {
                    property.enumClassName()?.let { CodeBlock.of("%L.%N", it, raw).toString() }
                }
            }

            property.type.nullable -> {
                "null"
            }

            property.isEnum && defaultEnumValue != null -> {
                property.enumClassName()?.let { "$it.$defaultEnumValue" }
            }

            else -> {
                null
            }
        }

    /** The name of the enum class of this property as written in the generated code, e.g. `Status` or `Base.Status`. */
    private fun ModelPropertySpec.enumClassName(): String? =
        (type.toTypeName(fallbackModelPackage, modelPackageOverrides, stringFormatTypes) as? ClassName)
            ?.simpleNames
            ?.joinToString(".")

    private fun computeDefaultValueFormat(
        property: ModelPropertySpec,
        defaultValueString: String,
    ): String =
        when {
            defaultValueString == "null" -> "%L"
            property.isEnum -> "%L"
            property.type.isString -> "%S"
            else -> "%L"
        }

    private fun buildPropertySpec(property: ModelPropertySpec): PropertySpec {
        val typeName = property.serializableTypeName()
        return PropertySpec
            .builder(property.camelCaseName, typeName)
            .initializer(property.camelCaseName)
            .apply {
                if (property.isOverride) addModifiers(KModifier.OVERRIDE)
                if (property.needsSerialName) {
                    addAnnotation(
                        AnnotationSpec
                            .builder(SerialName::class)
                            .addMember("%S", property.originalName)
                            .build(),
                    )
                }
            }.build()
    }

    private fun serialNameFun(enumName: String): FunSpec =
        FunSpec
            .builder("serialName")
            .returns(STRING)
            .addStatement("return %N.%M().descriptor.getElementName(this.ordinal)", enumName, serializerName)
            .build()

    public fun writeFile(
        name: String,
        typeSpec: TypeSpec?,
    ) {
        val fileSpec =
            FileSpec
                .builder(modelPackage, name)
                .apply {
                    if (typeSpec != null) {
                        if (typeSpec.modifiers.contains(KModifier.SEALED)) {
                            addAnnotation(
                                AnnotationSpec
                                    .builder(optIn)
                                    .addMember(CodeBlock.of("%T::class", experimentalSerializationApi))
                                    .build(),
                            )
                        }
                        addTypes(listOf(typeSpec))
                    } else {
                        addTypeAlias(TypeAliasSpec.builder(name, jsonObject).build())
                    }
                }.build()

        fileSystemWriter.write(fileSpec.toGeneratedFile(), outputDirectory)
    }
}
