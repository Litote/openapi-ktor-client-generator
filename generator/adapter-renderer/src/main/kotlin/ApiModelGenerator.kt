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
import org.litote.openapi.ktor.client.generator.domain.JsonValueKind
import org.litote.openapi.ktor.client.generator.domain.ModelPropertySpec
import org.litote.openapi.ktor.client.generator.domain.ModelSpec
import org.litote.openapi.ktor.client.generator.domain.SubtypeHint
import org.litote.openapi.ktor.client.generator.domain.ValueSubtypeSpec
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
        private const val KS_PACKAGE = "kotlinx.serialization"
        private const val KSJ_PACKAGE = "kotlinx.serialization.json"

        val serializerName: MemberName = MemberName("kotlinx.serialization.builtins", "serializer")
        val jsonObject: ClassName = ClassName(KSJ_PACKAGE, "JsonObject")
        val jsonClassDiscriminator: ClassName = ClassName(KSJ_PACKAGE, "JsonClassDiscriminator")
        val experimentalSerializationApi: ClassName = ClassName(KS_PACKAGE, "ExperimentalSerializationApi")
        val optIn: ClassName = ClassName("kotlin", "OptIn")
        val encodeDefault: ClassName = ClassName(KS_PACKAGE, "EncodeDefault")
        val experimentalSerializationOptIn: AnnotationSpec =
            AnnotationSpec.builder(optIn).addMember("%T::class", experimentalSerializationApi).build()
        val jsonContentPolymorphicSerializer: ClassName = ClassName(KSJ_PACKAGE, "JsonContentPolymorphicSerializer")
        private const val VALUE_PROPERTY = "value"

        val jvmInline: ClassName = ClassName("kotlin.jvm", "JvmInline")
        val jsonArray: ClassName = ClassName(KSJ_PACKAGE, "JsonArray")
        val doubleOrNull: MemberName = MemberName(KSJ_PACKAGE, "doubleOrNull", isExtension = true)
        val booleanOrNull: MemberName = MemberName(KSJ_PACKAGE, "booleanOrNull", isExtension = true)
        val jsonPrimitive: ClassName = ClassName(KSJ_PACKAGE, "JsonPrimitive")
        val jsonObjectExtension: MemberName = MemberName(KSJ_PACKAGE, "jsonObject", isExtension = true)
        val serializationException: ClassName = ClassName(KS_PACKAGE, "SerializationException")
        val jsonPrimitiveFunction: MemberName = MemberName(KSJ_PACKAGE, "JsonPrimitive")
        val jsonElement: ClassName = ClassName(KSJ_PACKAGE, "JsonElement")
        val deserializationStrategy: ClassName = ClassName(KS_PACKAGE, "DeserializationStrategy")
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
            is ModelSpec.SealedClassSpec -> buildSealedInterface(transformedSpec)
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
                addParents(spec.sealedParentNames, spec.discriminatorValue)
            }.build()

    private fun TypeSpec.Builder.addParents(
        parentNames: List<String>,
        discriminatorValue: String?,
    ) {
        parentNames.distinct().forEach { parentName ->
            addSuperinterface(ClassName(modelPackageOverrides.getOrDefault(parentName, fallbackModelPackage), parentName))
        }
        discriminatorValue?.let { serialName ->
            addAnnotation(AnnotationSpec.builder(SerialName::class).addMember("%S", serialName).build())
        }
    }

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

    private fun buildSealedInterface(spec: ModelSpec.SealedClassSpec): TypeSpec {
        val sealedClassName = ClassName(modelPackage, spec.name)
        val serializableAnnotation =
            if (spec.subtypeHints != null) {
                val companionClass = ClassName(modelPackage, spec.name, "Companion")
                AnnotationSpec.builder(Serializable::class).addMember("with = %T::class", companionClass).build()
            } else {
                AnnotationSpec.builder(Serializable::class).build()
            }
        return TypeSpec
            .interfaceBuilder(spec.name)
            .addModifiers(KModifier.SEALED)
            .addAnnotation(serializableAnnotation)
            .apply {
                addParents(spec.sealedParentNames, discriminatorValue = null)
                spec.discriminatorPropertyName?.takeIf { spec.subtypeHints == null }?.let { discriminatorProp ->
                    addAnnotation(
                        AnnotationSpec
                            .builder(jsonClassDiscriminator)
                            .addMember("%S", discriminatorProp)
                            .build(),
                    )
                }
                spec.subtypeHints?.let { hints ->
                    spec.valueSubtypes.filter { it.owner == spec.name }.forEach { addType(buildValueSubtype(it, sealedClassName)) }
                    addType(buildPolymorphicSerializerCompanion(sealedClassName, hints, spec))
                }
            }.build()
    }

    private fun buildPolymorphicSerializerCompanion(
        sealedClassName: ClassName,
        subtypeHints: List<SubtypeHint>,
        spec: ModelSpec.SealedClassSpec,
    ): TypeSpec {
        val discriminator = spec.discriminatorPropertyName
        val superclass = jsonContentPolymorphicSerializer.parameterizedBy(sealedClassName)
        val returnType: TypeName = deserializationStrategy.parameterizedBy(sealedClassName)
        val selectFun =
            FunSpec
                .builder("selectDeserializer")
                .addModifiers(KModifier.OVERRIDE)
                .addParameter("element", jsonElement)
                .returns(returnType)
                .addCode(
                    if (discriminator != null) {
                        buildDiscriminatorSelection(subtypeHints, discriminator)
                    } else {
                        buildSelectDeserializerBody(subtypeHints, spec.valueSubtypes)
                    },
                ).build()
        return TypeSpec
            .companionObjectBuilder()
            .superclass(superclass)
            .addSuperclassConstructorParameter("%T::class", sealedClassName)
            .addFunction(selectFun)
            .build()
    }

    /** Selects the subtype from the value of the [discriminator] property. */
    private fun buildDiscriminatorSelection(
        subtypeHints: List<SubtypeHint>,
        discriminator: String,
    ): CodeBlock {
        val code = CodeBlock.builder()
        code.addStatement(
            "val discriminator = ((element as? %T)?.get(%S) as? %T)?.content",
            jsonObject,
            discriminator,
            jsonPrimitive,
        )
        code.beginControlFlow("return when (discriminator)")
        subtypeHints.forEach { (val subtypeName, val discriminatorValues) ->
            val placeholders = discriminatorValues.joinToString(", ") { "%S" }
            val args: Array<Any> = (discriminatorValues + listOf(subtypeClassName(subtypeName))).toTypedArray()
            code.addStatement("$placeholders -> %T.serializer()", *args)
        }
        code.addStatement("else -> throw %T(%S + discriminator)", serializationException, "Unknown value of $discriminator: ")
        code.endControlFlow()
        return code.build()
    }

    /** The class that wraps a variant which is not an object: it is not visible in the JSON. */
    private fun buildValueSubtype(
        subtype: ValueSubtypeSpec,
        sealedInterface: ClassName,
    ): TypeSpec {
        val typeName =
            subtype.type.toTypeName(fallbackModelPackage, modelPackageOverrides, stringFormatTypes, formatSerializerPackage = clientPackage)
        return TypeSpec
            .classBuilder(subtype.name)
            .addModifiers(KModifier.VALUE)
            .addAnnotation(Serializable::class)
            .addAnnotation(jvmInline)
            .addSuperinterface(sealedInterface)
            .primaryConstructor(FunSpec.constructorBuilder().addParameter(VALUE_PROPERTY, typeName).build())
            .addProperty(PropertySpec.builder(VALUE_PROPERTY, typeName).initializer(VALUE_PROPERTY).build())
            .build()
    }

    /**
     * Selects a subtype that is not an object from the kind of JSON value, else the subtype whose required properties are in the
     * JSON, starting with the one that has the most.
     */
    private fun buildSelectDeserializerBody(
        subtypeHints: List<SubtypeHint>,
        valueSubtypes: List<ValueSubtypeSpec>,
    ): CodeBlock {
        val sorted = subtypeHints.sortedByDescending { it.requiredSerialNames.size }
        val code = CodeBlock.builder()
        // A subtype without required property matches any JSON: it can only be the fallback.
        val conditionalHints = sorted.dropLast(1).filter { it.requiredSerialNames.isNotEmpty() }
        if (conditionalHints.isNotEmpty() || valueSubtypes.isEmpty()) {
            code.addStatement("val keys = (element as? %T)?.keys ?: emptySet()", jsonObject)
        }
        code.beginControlFlow("return when")
        valueSubtypes.distinctBy { it.kind }.forEach { subtype ->
            val className = subtypeClassName(subtype.owner).nestedClass(subtype.name)
            code.addStatement("%L·->·%T.serializer()", valueCondition(subtype.kind), className)
        }
        conditionalHints.forEach { hint ->
            code.addStatement("%L·->·%T.serializer()", subtypeCondition(hint), subtypeClassName(hint.subtypeName))
        }
        val fallback = sorted.lastOrNull()
        if (fallback != null) {
            code.addStatement("else -> %T.serializer()", subtypeClassName(fallback.subtypeName))
        } else {
            code.addStatement("else -> throw %T(%S)", serializationException, "Unexpected kind of JSON value")
        }
        code.endControlFlow()
        return code.build()
    }

    private fun valueCondition(kind: JsonValueKind): CodeBlock =
        when (kind) {
            JsonValueKind.ARRAY -> CodeBlock.of("element·is·%T", jsonArray)
            JsonValueKind.STRING -> CodeBlock.of("element·is·%T·&&·element.isString", jsonPrimitive)
            JsonValueKind.NUMBER -> CodeBlock.of("element·is·%T·&&·!element.isString·&&·element.%M·!=·null", jsonPrimitive, doubleOrNull)
            JsonValueKind.BOOLEAN -> CodeBlock.of("element·is·%T·&&·!element.isString·&&·element.%M·!=·null", jsonPrimitive, booleanOrNull)
        }

    private fun subtypeCondition(hint: SubtypeHint): CodeBlock {
        val placeholders = hint.requiredSerialNames.joinToString(", ") { "%S" }
        val condition = CodeBlock.builder().add("listOf($placeholders).all·{·it·in·keys·}", *hint.requiredSerialNames.toTypedArray())
        hint.constantValues.forEach { [name, value] ->
            condition.add("·&&·(element.%M[%S]·as?·%T)?.content·==·%S", jsonObjectExtension, name, jsonPrimitive, value)
        }
        return condition.build()
    }

    private fun subtypeClassName(name: String): ClassName = ClassName(modelPackageOverrides.getOrDefault(name, fallbackModelPackage), name)

    private fun buildDataClass(spec: ModelSpec.DataClassSpec): TypeSpec =
        TypeSpec
            .classBuilder(spec.name)
            .addModifiers(KModifier.DATA)
            .addAnnotation(AnnotationSpec.builder(Serializable::class).build())
            .apply {
                // `@EncodeDefault` is experimental in the oldest supported versions of kotlinx.serialization.
                if (spec.properties.any { it.isDefaultEncoded() }) addAnnotation(experimentalSerializationOptIn)
                addParents(spec.sealedParentNames + spec.interfaceParentNames, spec.discriminatorValue)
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

    /**
     * True when the default value of this property must be sent. The one of an unknown enum ([defaultEnumValue]) is not a value
     * of the specification.
     */
    private fun ModelPropertySpec.isDefaultEncoded(): Boolean = isRequired && (schemaDefaultValue != null || type.nullable)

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
                if (property.isDefaultEncoded()) addAnnotation(encodeDefault)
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
                            addAnnotation(experimentalSerializationOptIn)
                        }
                        addTypes(listOf(typeSpec))
                    } else {
                        addTypeAlias(TypeAliasSpec.builder(name, jsonObject).build())
                    }
                }.build()

        fileSystemWriter.write(fileSpec.toGeneratedFile(), outputDirectory)
    }
}
