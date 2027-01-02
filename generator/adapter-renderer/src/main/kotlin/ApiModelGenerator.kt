package org.litote.openapi.ktor.client.generator.adapter.renderer

import com.squareup.kotlinpoet.AnnotationSpec
import com.squareup.kotlinpoet.BOOLEAN
import com.squareup.kotlinpoet.ClassName
import com.squareup.kotlinpoet.CodeBlock
import com.squareup.kotlinpoet.FileSpec
import com.squareup.kotlinpoet.FunSpec
import com.squareup.kotlinpoet.KModifier
import com.squareup.kotlinpoet.LambdaTypeName
import com.squareup.kotlinpoet.MemberName
import com.squareup.kotlinpoet.ParameterSpec
import com.squareup.kotlinpoet.ParameterizedTypeName.Companion.parameterizedBy
import com.squareup.kotlinpoet.PropertySpec
import com.squareup.kotlinpoet.SET
import com.squareup.kotlinpoet.STRING
import com.squareup.kotlinpoet.TypeAliasSpec
import com.squareup.kotlinpoet.TypeName
import com.squareup.kotlinpoet.TypeSpec
import com.squareup.kotlinpoet.TypeSpec.Companion.anonymousClassBuilder
import com.squareup.kotlinpoet.joinToCode
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonPrimitive
import org.litote.openapi.ktor.client.generator.ApiGeneratorModule
import org.litote.openapi.ktor.client.generator.adapter.writer.KotlinPoetFileWriter
import org.litote.openapi.ktor.client.generator.domain.AdditionalPropertiesSpec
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
     * Package of the string format serializers and of the `Optional` type generated next to `ClientConfiguration`.
     * When null, model properties use the default serializer of their type, and `Optional` is not used.
     */
    private val clientPackage: String? = null,
) : ApiModelGeneratorConfig {
    private val stringFormatTypes: Map<String, StringFormatType> = modules.stringFormatTypes()
    private val optionalTypes: OptionalTypes? = clientPackage?.let { OptionalTypes(it) }

    private companion object {
        private const val KS_PACKAGE = "kotlinx.serialization"
        private const val KSJ_PACKAGE = "kotlinx.serialization.json"

        val serializerName: MemberName = MemberName("kotlinx.serialization.builtins", "serializer")
        val jsonObject: ClassName = ClassName(KSJ_PACKAGE, "JsonObject")
        val jsonClassDiscriminator: ClassName = ClassName(KSJ_PACKAGE, "JsonClassDiscriminator")
        val experimentalSerializationApi: ClassName = ClassName(KS_PACKAGE, "ExperimentalSerializationApi")
        val optIn: ClassName = ClassName("kotlin", "OptIn")
        val encodeDefault: ClassName = ClassName(KS_PACKAGE, "EncodeDefault")
        val encodeDefaultNever: AnnotationSpec =
            AnnotationSpec.builder(encodeDefault).addMember("%T.NEVER", encodeDefault.nestedClass("Mode")).build()
        val experimentalSerializationOptIn: AnnotationSpec =
            AnnotationSpec.builder(optIn).addMember("%T::class", experimentalSerializationApi).build()
        val jsonContentPolymorphicSerializer: ClassName = ClassName(KSJ_PACKAGE, "JsonContentPolymorphicSerializer")
        val keepGeneratedSerializer: ClassName = ClassName(KS_PACKAGE, "KeepGeneratedSerializer")
        val jsonTransformingSerializer: ClassName = ClassName(KSJ_PACKAGE, "JsonTransformingSerializer")
        private const val ADDITIONAL_PROPERTIES_SERIALIZER = "AdditionalPropertiesSerializer"
        private const val VALUE_PROPERTY = "value"
        private const val HAS_KIND = "hasKind"
        private const val HAS_ITEM_KIND = "hasItemKind"

        val pairClass: ClassName = ClassName("kotlin", "Pair")
        val jvmInline: ClassName = ClassName("kotlin.jvm", "JvmInline")
        val jsonArray: ClassName = ClassName(KSJ_PACKAGE, "JsonArray")
        val doubleOrNull: MemberName = MemberName(KSJ_PACKAGE, "doubleOrNull", isExtension = true)
        val intOrNull: MemberName = MemberName(KSJ_PACKAGE, "intOrNull", isExtension = true)
        val longOrNull: MemberName = MemberName(KSJ_PACKAGE, "longOrNull", isExtension = true)
        val booleanOrNull: MemberName = MemberName(KSJ_PACKAGE, "booleanOrNull", isExtension = true)
        val contentOrNull: MemberName = MemberName(KSJ_PACKAGE, "contentOrNull", isExtension = true)
        val jsonPrimitive: ClassName = ClassName(KSJ_PACKAGE, "JsonPrimitive")
        val jsonNull: ClassName = ClassName(KSJ_PACKAGE, "JsonNull")
        val kindPredicate: LambdaTypeName =
            LambdaTypeName.get(parameters = listOf(ParameterSpec.unnamed(ClassName(KSJ_PACKAGE, "JsonElement"))), returnType = BOOLEAN)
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

    /** The type of [spec], nested in [enclosingClass] when it is not null. */
    public fun buildModel(
        spec: ModelSpec,
        enclosingClass: ClassName? = null,
    ): TypeSpec? {
        val transformedSpec = modules.fold(spec) { acc, m -> m.transformModelSpec(acc) }
        val className = enclosingClass?.nestedClass(transformedSpec.name) ?: ClassName(modelPackage, transformedSpec.name)
        return when (transformedSpec) {
            is ModelSpec.EnumSpec -> buildEnumClass(transformedSpec.name, transformedSpec.values)
            is ModelSpec.DataClassSpec -> buildDataClass(transformedSpec, className)
            is ModelSpec.ObjectSpec -> buildObjectClass(transformedSpec)
            is ModelSpec.SealedClassSpec -> buildSealedInterface(transformedSpec)
            is ModelSpec.AliasSpec -> null
            is ModelSpec.InterfaceSpec -> buildInterfaceClass(transformedSpec, className)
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

    private fun buildInterfaceClass(
        spec: ModelSpec.InterfaceSpec,
        className: ClassName,
    ): TypeSpec =
        TypeSpec
            .interfaceBuilder(spec.name)
            .apply {
                addParents(spec.interfaceParentNames, discriminatorValue = null)
                spec.properties.forEach { property ->
                    (val type, val camelCaseName, val nestedModels, val isOverride) = property
                    val typeName = property.optional(type.toTypeName(fallbackModelPackage, modelPackageOverrides, stringFormatTypes))
                    val modifiers = listOfNotNull(KModifier.OVERRIDE.takeIf { isOverride })
                    addProperty(PropertySpec.builder(camelCaseName, typeName, modifiers).build())
                    nestedModels.forEach { nestedModel -> buildModel(nestedModel, className)?.let { addType(it) } }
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
                        buildDiscriminatorSelection(subtypeHints, discriminator, sealedClassName)
                    } else {
                        buildSelectDeserializerBody(subtypeHints, spec.valueSubtypes, sealedClassName)
                    },
                ).build()
        return TypeSpec
            .companionObjectBuilder()
            .superclass(superclass)
            .addSuperclassConstructorParameter("%T::class", sealedClassName)
            .addFunction(selectFun)
            .apply {
                if (subtypeHints.any { it.propertyKinds.isNotEmpty() }) addFunction(buildHasKindFun())
                if (subtypeHints.any { it.itemKinds.isNotEmpty() }) addFunction(buildHasItemKindFun())
            }.build()
    }

    /** Checks the kind of a property. A property that is absent or null has the kind of every subtype. */
    private fun buildHasKindFun(): FunSpec =
        FunSpec
            .builder(HAS_KIND)
            .addModifiers(KModifier.PRIVATE)
            .receiver(jsonElement)
            .addParameter("name", STRING)
            .addParameter("isExpected", kindPredicate)
            .returns(BOOLEAN)
            .addStatement("val value = (this as? %T)?.get(name)", jsonObject)
            .addStatement("return value == null || value is %T || isExpected(value)", jsonNull)
            .build()

    /** Checks the kind of the first item of an array property. An empty array has the kind of every subtype. */
    private fun buildHasItemKindFun(): FunSpec =
        FunSpec
            .builder(HAS_ITEM_KIND)
            .addModifiers(KModifier.PRIVATE)
            .receiver(jsonElement)
            .addParameter("name", STRING)
            .addParameter("isExpected", kindPredicate)
            .returns(BOOLEAN)
            .addStatement("val items = (this as? %T)?.get(name) as? %T", jsonObject, jsonArray)
            .addStatement("val item = items?.firstOrNull { it !is %T }", jsonNull)
            .addStatement("return item == null || isExpected(item)")
            .build()

    /**
     * Selects the subtype from the value of the [discriminator] property, then from its properties when several ones have this value.
     * When the discriminator is absent, the subtype is one of those that do not require it.
     */
    private fun buildDiscriminatorSelection(
        subtypeHints: List<SubtypeHint>,
        discriminator: String,
        sealedInterface: ClassName,
    ): CodeBlock {
        val hintsByValue =
            subtypeHints
                .flatMap { it.discriminatorValues }
                .distinct()
                .associateWith { value -> subtypeHints.filter { value in it.discriminatorValues } }
        val sharedValues = hintsByValue.filterValues { it.size > 1 }
        val code = CodeBlock.builder()
        val optionalHints = subtypeHints.filter { discriminator !in it.requiredSerialNames }
        if (optionalHints.isEmpty()) {
            code.addStatement("val discriminator = ((element as? %T)?.get(%S) as? %T)?.content", jsonObject, discriminator, jsonPrimitive)
        } else {
            code.addStatement(
                "val discriminator = ((element as? %T)?.get(%S) as? %T)?.%M",
                jsonObject,
                discriminator,
                jsonPrimitive,
                contentOrNull,
            )
            val singleHint = optionalHints.singleOrNull()
            if (singleHint != null) {
                code.addStatement("if (discriminator == null) return %T.serializer()", subtypeClassName(singleHint.subtypeName))
            } else {
                code.beginControlFlow("if (discriminator == null)")
                code.add(buildSelectDeserializerBody(optionalHints, emptyList(), sealedInterface))
                code.endControlFlow()
            }
        }
        sharedValues.entries.groupBy({ it.value }, { it.key }).forEach { [hints, values] ->
            val condition = values.joinToString(" || ") { "discriminator == %S" }
            code.beginControlFlow("if ($condition)", *values.toTypedArray())
            code.add(buildSelectDeserializerBody(hints, emptyList(), sealedInterface, isObject = true))
            code.endControlFlow()
        }
        code.beginControlFlow("return when (discriminator)")
        subtypeHints.forEach { (val subtypeName, val discriminatorValues) ->
            val values = discriminatorValues - sharedValues.keys
            if (values.isNotEmpty()) {
                val placeholders = values.joinToString(", ") { "%S" }
                code.addStatement("$placeholders -> %T.serializer()", *values.toTypedArray(), subtypeClassName(subtypeName))
            }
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
     *
     * @param isObject whether the code is in a block where the JSON is known to be an object
     */
    private fun buildSelectDeserializerBody(
        subtypeHints: List<SubtypeHint>,
        valueSubtypes: List<ValueSubtypeSpec>,
        sealedInterface: ClassName,
        isObject: Boolean = false,
    ): CodeBlock {
        val sorted = subtypeHints.sortedByDescending { it.requiredSerialNames.size }
        if (hasAmbiguousSubtypes(sorted)) return buildBestSubtypeSelection(sorted, valueSubtypes, sealedInterface, isObject)
        val code = CodeBlock.builder()
        // A subtype without required property is only recognized from the kind of its properties, else it can only be the fallback.
        val conditionalHints = sorted.dropLast(1).filter { it.requiredSerialNames.isNotEmpty() || it.hasKinds }
        if (conditionalHints.isNotEmpty() || valueSubtypes.isEmpty()) {
            code.add(keysStatement(isObject))
        }
        code.beginControlFlow("return when")
        valueSelections(valueSubtypes).forEach { [condition, className] ->
            code.addStatement("%L·->·%T.serializer()", condition, className)
        }
        conditionalHints.forEach { hint ->
            val condition = CodeBlock.builder()
            if (hint.requiredSerialNames.isEmpty()) {
                val names = (hint.propertyKinds.keys + hint.itemKinds.keys).toTypedArray()
                condition.add("listOf(${names.joinToString { "%S" }}).any·{·it·in·keys·}·&&·", *names)
            }
            condition.add(subtypeCondition(hint))
            code.addStatement("%L·->·%T.serializer()", condition.build(), subtypeClassName(hint.subtypeName))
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

    private fun keysStatement(isObject: Boolean): CodeBlock =
        if (isObject) {
            CodeBlock.of("val keys = element.%M.keys\n", jsonObjectExtension)
        } else {
            CodeBlock.of("val keys = (element as? %T)?.keys ?: emptySet()\n", jsonObject)
        }

    /**
     * Whether the JSON of a subtype can also have all the required properties of a previous one, which does not declare all its
     * properties: some data would be lost. A subtype that nothing identifies is never selected before the last one, which must then
     * declare all its properties.
     */
    private fun hasAmbiguousSubtypes(sorted: List<SubtypeHint>): Boolean =
        sorted.withIndex().any { [index, hint] ->
            sorted.drop(index + 1).any { next ->
                val isUnidentified = hint.requiredSerialNames.isEmpty() && !hint.hasKinds
                next.serialNames.containsAll(hint.requiredSerialNames) &&
                    (!hint.serialNames.containsAll(next.serialNames) || (isUnidentified && hint.serialNames != next.serialNames)) &&
                    hint.constantValues.none { [name, value] -> next.constantValues.getOrDefault(name, value) != value }
            }
        }

    /** Selects, among the subtypes whose required properties are in the JSON, the one that declares the most of its properties. */
    private fun buildBestSubtypeSelection(
        sorted: List<SubtypeHint>,
        valueSubtypes: List<ValueSubtypeSpec>,
        sealedInterface: ClassName,
        isObject: Boolean,
    ): CodeBlock {
        val code = CodeBlock.builder()
        valueSelections(valueSubtypes).forEach { [condition, className] ->
            code.addStatement("if·(%L)·return·%T.serializer()", condition, className)
        }
        code.add(keysStatement(isObject))
        val strategy = deserializationStrategy.parameterizedBy(sealedInterface)
        code.add("val candidates = listOfNotNull<%T>(\n", pairClass.parameterizedBy(strategy, SET.parameterizedBy(STRING)))
        code.indent()
        sorted.forEach { hint ->
            val names = CodeBlock.of("setOf(${hint.serialNames.joinToString { "%S" }})", *hint.serialNames.toTypedArray())
            val candidate = CodeBlock.of("(%T.serializer()·to·%L)", subtypeClassName(hint.subtypeName), names)
            if (hint.requiredSerialNames.isEmpty() && !hint.hasKinds) {
                code.add("%L,\n", candidate)
            } else {
                code.add("%L.takeIf·{ %L },\n", candidate, subtypeCondition(hint))
            }
        }
        code.unindent()
        code.add(")\n")
        code.addStatement(
            "return candidates.maxByOrNull·{ candidate -> candidate.second.count·{ it in keys } }?.first ?: %T.serializer()",
            subtypeClassName(sorted.last().subtypeName),
        )
        return code.build()
    }

    /**
     * The conditions that select the subtypes that are not objects. Several arrays are told apart by their first item, and several
     * strings by the values of their enum: the other strings are read as the one without enum, else as the first one. An integer and
     * a number are told apart by the value: `1` and `1.5`.
     */
    private fun valueSelections(valueSubtypes: List<ValueSubtypeSpec>): List<Pair<CodeBlock, ClassName>> =
        valueSubtypes.groupBy { it.kind }.flatMap { [kind, sameKind] ->
            val byItem = sameKind.distinctBy { it.itemKind }.filter { it.itemKind != null }
            val itemSelections =
                if (byItem.size > 1) {
                    byItem.drop(1).mapNotNull { subtype -> subtype.itemKind?.let { itemCondition(it) to subtype.className() } }
                } else {
                    emptyList()
                }
            val integer = sameKind.firstOrNull { it.type.isInteger }.takeIf { kind == JsonValueKind.NUMBER }
            val decimal = sameKind.firstOrNull { !it.type.isInteger }.takeIf { integer != null }
            val fallback = byItem.firstOrNull() ?: decimal ?: sameKind.firstOrNull { it.values.isEmpty() } ?: sameKind.first()
            val integerSelection =
                integer
                    ?.takeIf { decimal != null }
                    ?.let {
                        val parse = if (it.type.isInt) intOrNull else longOrNull
                        CodeBlock.of("element·is·%T·&&·!element.isString·&&·element.%M·!=·null", jsonPrimitive, parse) to it.className()
                    }
            val valueSelections =
                sameKind
                    .filter { it != fallback && it.values.isNotEmpty() }
                    .map { CodeBlock.of("%L·&&·%L", valueCondition(kind), allowedValuesCondition(it.values)) to it.className() }
            itemSelections + valueSelections + listOfNotNull(integerSelection) + (valueCondition(kind) to fallback.className())
        }

    private val DomainTypeSpec.isInt: Boolean
        get() = this is DomainTypeSpec.PrimitiveSpec && kind == DomainTypeSpec.PrimitiveSpec.KindSpec.INT

    private val DomainTypeSpec.isInteger: Boolean
        get() = isInt || (this is DomainTypeSpec.PrimitiveSpec && kind == DomainTypeSpec.PrimitiveSpec.KindSpec.LONG)

    private fun allowedValuesCondition(values: List<String>): CodeBlock =
        CodeBlock.of("element.content·in·setOf(${values.joinToString { "%S" }})", *values.toTypedArray())

    private fun ValueSubtypeSpec.className(): ClassName = subtypeClassName(owner).nestedClass(name)

    private fun itemCondition(kind: JsonValueKind): CodeBlock {
        val item = CodeBlock.of("(element·as?·%T)?.firstOrNull()", jsonArray)
        val primitive = CodeBlock.of("(%L·as?·%T)", item, jsonPrimitive)
        return when (kind) {
            JsonValueKind.ARRAY -> CodeBlock.of("%L·is·%T", item, jsonArray)
            JsonValueKind.OBJECT -> CodeBlock.of("%L·is·%T", item, jsonObject)
            JsonValueKind.STRING -> CodeBlock.of("%L?.isString·==·true", primitive)
            JsonValueKind.NUMBER -> CodeBlock.of("%L?.takeIf·{·!it.isString·}?.%M·!=·null", primitive, doubleOrNull)
            JsonValueKind.BOOLEAN -> CodeBlock.of("%L?.takeIf·{·!it.isString·}?.%M·!=·null", primitive, booleanOrNull)
        }
    }

    private fun valueCondition(
        kind: JsonValueKind,
        value: String = "element",
    ): CodeBlock =
        when (kind) {
            JsonValueKind.ARRAY -> {
                CodeBlock.of("%N·is·%T", value, jsonArray)
            }

            JsonValueKind.OBJECT -> {
                CodeBlock.of("%N·is·%T", value, jsonObject)
            }

            JsonValueKind.STRING -> {
                CodeBlock.of("%N·is·%T·&&·%N.isString", value, jsonPrimitive, value)
            }

            JsonValueKind.NUMBER -> {
                CodeBlock.of("%N·is·%T·&&·!%N.isString·&&·%N.%M·!=·null", value, jsonPrimitive, value, value, doubleOrNull)
            }

            JsonValueKind.BOOLEAN -> {
                CodeBlock.of("%N·is·%T·&&·!%N.isString·&&·%N.%M·!=·null", value, jsonPrimitive, value, value, booleanOrNull)
            }
        }

    private fun subtypeCondition(hint: SubtypeHint): CodeBlock {
        val conditions = mutableListOf<CodeBlock>()
        if (hint.requiredSerialNames.isNotEmpty()) {
            val placeholders = hint.requiredSerialNames.joinToString(", ") { "%S" }
            conditions += CodeBlock.of("listOf($placeholders).all·{·it·in·keys·}", *hint.requiredSerialNames.toTypedArray())
        }
        hint.constantValues.forEach { [name, value] ->
            conditions += CodeBlock.of("(element.%M[%S]·as?·%T)?.content·==·%S", jsonObjectExtension, name, jsonPrimitive, value)
        }
        hint.propertyKinds.forEach { [name, kind] ->
            conditions += CodeBlock.of("element.%N(%S)·{·%L·}", HAS_KIND, name, valueCondition(kind, "it"))
        }
        hint.itemKinds.forEach { [name, kind] ->
            conditions += CodeBlock.of("element.%N(%S)·{·%L·}", HAS_ITEM_KIND, name, valueCondition(kind, "it"))
        }
        return conditions.joinToCode("·&&·")
    }

    private val SubtypeHint.hasKinds: Boolean get() = propertyKinds.isNotEmpty() || itemKinds.isNotEmpty()

    private fun subtypeClassName(name: String): ClassName = ClassName(modelPackageOverrides.getOrDefault(name, fallbackModelPackage), name)

    private fun buildDataClass(
        spec: ModelSpec.DataClassSpec,
        className: ClassName,
    ): TypeSpec {
        val additionalProperties = spec.additionalProperties
        val properties = spec.properties + listOfNotNull(additionalProperties?.property)
        return TypeSpec
            .classBuilder(spec.name)
            .addModifiers(KModifier.DATA)
            .addAnnotation(
                AnnotationSpec
                    .builder(Serializable::class)
                    .apply {
                        if (additionalProperties !=
                            null
                        ) {
                            addMember("with = %T::class", className.nestedClass(ADDITIONAL_PROPERTIES_SERIALIZER))
                        }
                    }.build(),
            ).apply {
                if (additionalProperties != null) addAnnotation(keepGeneratedSerializer)
                // `@EncodeDefault` is experimental in the oldest supported versions of kotlinx.serialization.
                if (additionalProperties != null || properties.any { it.isDefaultEncoded() || it.isExplicitNull }) {
                    addAnnotation(experimentalSerializationOptIn)
                }
                addParents(spec.sealedParentNames + spec.interfaceParentNames, spec.discriminatorValue)
            }.primaryConstructor(
                FunSpec
                    .constructorBuilder()
                    .apply {
                        properties.forEach { property ->
                            addParameter(buildPropertyParameter(property))
                        }
                    }.build(),
            ).apply {
                properties.forEach { property ->
                    addProperty(buildPropertySpec(property))
                    property.nestedModels.forEach { nestedModel ->
                        buildModel(nestedModel, className)?.let { addType(it) }
                    }
                }
                additionalProperties?.let { addType(buildAdditionalPropertiesSerializer(className, it)) }
            }.build()
    }

    /**
     * Reads the JSON properties that the class [className] does not declare in a map, and writes them next to the declared ones.
     * The properties of the class are read and written by the serializer of the Kotlin plugin.
     */
    private fun buildAdditionalPropertiesSerializer(
        className: ClassName,
        spec: AdditionalPropertiesSpec,
    ): TypeSpec {
        val name = spec.property.originalName
        val knownNames = spec.knownNames.toTypedArray()
        // The older versions of kotlinx.serialization reject the discriminator as an unknown key when the `Json` is strict.
        val discriminators = spec.discriminatorNames.joinToString("") { " - %S" }
        return TypeSpec
            .objectBuilder(ADDITIONAL_PROPERTIES_SERIALIZER)
            .superclass(jsonTransformingSerializer.parameterizedBy(className))
            .addSuperclassConstructorParameter("%T.generatedSerializer()", className)
            .addProperty(
                PropertySpec
                    .builder("knownNames", SET.parameterizedBy(STRING), KModifier.PRIVATE)
                    .initializer("setOf(${knownNames.joinToString { "%S" }})", *knownNames)
                    .build(),
            ).addFunction(
                transformFun("transformDeserialize")
                    .addStatement("if (element !is %T) return element", jsonObject)
                    .addStatement("val additional = element.filterKeys { it !in knownNames }")
                    .addStatement(
                        "return %T(element - additional.keys$discriminators + (%S to %T(additional)))",
                        jsonObject,
                        *spec.discriminatorNames.toTypedArray(),
                        name,
                        jsonObject,
                    ).build(),
            ).addFunction(
                transformFun("transformSerialize")
                    .addStatement("val content = element.%M", jsonObjectExtension)
                    .addStatement("val declared = content - %S", name)
                    .addStatement("val additional = content[%S]?.%M.orEmpty()", name, jsonObjectExtension)
                    .addStatement("return %T(declared + (additional - declared.keys))", jsonObject)
                    .build(),
            ).build()
    }

    private fun transformFun(name: String): FunSpec.Builder =
        FunSpec
            .builder(name)
            .addModifiers(KModifier.OVERRIDE)
            .addParameter("element", jsonElement)
            .returns(jsonElement)

    /**
     * True when the default value of this property must be sent. The one of an unknown enum ([defaultEnumValue]) is not a value
     * of the specification.
     */
    private fun ModelPropertySpec.isDefaultEncoded(): Boolean =
        (schemaDefaultValue != null && (isRequired || isDefaultSent)) || (isRequired && type.nullable)

    private fun ModelPropertySpec.serializableTypeName(): TypeName =
        optional(type.toTypeName(fallbackModelPackage, modelPackageOverrides, stringFormatTypes, formatSerializerPackage = clientPackage))

    /** [typeName], or `Optional<typeName>` when the absence of this property is not the same as null. */
    private fun ModelPropertySpec.optional(typeName: TypeName): TypeName =
        optionalTypes?.takeIf { isExplicitNull }?.of(typeName.copy(nullable = true)) ?: typeName

    private fun buildPropertyParameter(property: ModelPropertySpec): ParameterSpec {
        val typeName = property.serializableTypeName()
        val builder = ParameterSpec.builder(property.camelCaseName, typeName)
        val defaultValueString = computePropertyDefaultValue(property)
        val formatType = property.type.stringFormatType(stringFormatTypes)
        when {
            property.isExplicitNull && optionalTypes != null -> {
                builder.defaultValue("%T", optionalTypes.absent)
            }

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
                if (property.isExplicitNull) addAnnotation(encodeDefaultNever)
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
