package org.litote.openapi.ktor.client.generator.adapter.parser

import community.flock.kotlinx.openapi.bindings.Schema
import io.github.oshai.kotlinlogging.KotlinLogging
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
import org.litote.openapi.ktor.client.generator.domain.JsonValueKind
import org.litote.openapi.ktor.client.generator.domain.ModelSpec
import org.litote.openapi.ktor.client.generator.domain.SubtypeHint
import org.litote.openapi.ktor.client.generator.domain.ValueSubtypeSpec
import org.litote.openapi.ktor.client.generator.domain.uniqueIn

private val logger = KotlinLogging.logger {}

/** The types that a value class can wrap: a nested class with one of these names would hide them. */
private val kotlinTypeNames = setOf("String", "Int", "Long", "Float", "Double", "Boolean", "List", "Set", "Map", "JsonElement")

/**
 * Chooses how the `oneOf` models of [models] are read and written:
 * - without discriminator, the subtype is selected from its required properties;
 * - with a discriminator that the subtypes declare as a property, the subtype is selected from the value of this property. The
 *   polymorphic serializer of kotlinx.serialization cannot be used: it adds the discriminator itself and fails when a
 *   property has the same name;
 * - else the discriminator is added by kotlinx.serialization (no [ModelSpec.SealedClassSpec.subtypeHints]).
 */
internal fun ApiModel.withSubtypeHints(
    models: List<ModelSpec>,
    modelPackage: String,
): List<ModelSpec> {
    // The model of an inlined schema (array, map) is the class of its items, not a subtype.
    val modelsByName = models.associateBy { it.name }.filterKeys { name -> schemas[name]?.let { isInlinedSchema(name, it) } != true }
    return models.map { model -> if (model is ModelSpec.SealedClassSpec) withSubtypeHints(model, modelsByName, modelPackage) else model }
}

private fun ApiModel.withSubtypeHints(
    model: ModelSpec.SealedClassSpec,
    models: Map<String, ModelSpec>,
    modelPackage: String,
): ModelSpec.SealedClassSpec {
    val discriminator = model.discriminatorPropertyName
    val leaves = leafSubtypes(model.name, models)
    val valueSubtypes = if (discriminator == null) valueSubtypes(model.name, models, modelPackage) else emptyList()
    val hints =
        when {
            discriminator == null -> {
                leaves
                    .map {
                        SubtypeHint(
                            subtypeName = it,
                            requiredSerialNames = requiredProperties(it),
                            constantValues = constantValues(it),
                            serialNames = mergedProperties(it).keys,
                        )
                    }.let { hints -> withDistinctiveKinds(hints) }
            }

            leaves.all { discriminator in mergedProperties(it) } -> {
                sealedParents[model.name]
                    .orEmpty()
                    .distinct()
                    .filter { models[it].isClass() }
                    .map { SubtypeHint(it, requiredProperties(it), discriminatorValues = discriminatorValues(it, model.name)) }
            }

            else -> {
                emptyList()
            }
        }
    return model.copy(
        subtypeHints = hints.takeIf { it.isNotEmpty() || valueSubtypes.isNotEmpty() },
        valueSubtypes = valueSubtypes,
    )
}

/**
 * Adds the kinds of the properties that tell the subtypes apart: the ones that several subtypes declare with different kinds.
 * The required properties that are not needed to select a subtype are removed, see [selectingProperties].
 */
private fun ApiModel.withDistinctiveKinds(hints: List<SubtypeHint>): List<SubtypeHint> {
    val properties =
        hints.associate { hint -> hint.subtypeName to mergedProperties(hint.subtypeName).mapValues { resolveSchema(it.value) } }
    val propertyKinds = properties.mapValues { [_, schemas] -> schemas.mapValues { it.value?.propertyKind } }
    val itemKinds = properties.mapValues { [_, schemas] -> schemas.mapValues { resolveSchema(it.value?.items)?.propertyKind } }
    return hints.map { hint ->
        val others = hints.filter { it != hint }.map { it.subtypeName }
        hint.copy(
            requiredSerialNames = hint.selectingProperties(hints),
            propertyKinds = propertyKinds.distinctive(hint.subtypeName, others),
            itemKinds = itemKinds.distinctive(hint.subtypeName, others),
        )
    }
}

/**
 * The required properties that select this subtype among [hints]. The ones that its schema does not declare, often by mistake, are
 * ignored when a constant is enough to select it: a server that does not send them would have its responses rejected.
 */
private fun SubtypeHint.selectingProperties(hints: List<SubtypeHint>): List<String> {
    val isIdentified =
        hints.filter { it != this }.all { other ->
            constantValues.any { [name, value] -> other.constantValues.getOrDefault(name, value) != value }
        }
    return if (isIdentified) requiredSerialNames.filter { it in serialNames } else requiredSerialNames
}

private fun Map<String, Map<String, JsonValueKind?>>.distinctive(
    subtypeName: String,
    others: List<String>,
): Map<String, JsonValueKind> =
    buildMap {
        this@distinctive.getValue(subtypeName).forEach { [property, kind] ->
            if (kind != null && others.any { other -> this@distinctive.getValue(other)[property].let { it != null && it != kind } }) {
                put(property, kind)
            }
        }
    }

/** The kind of the values of this schema, null when it is not known or when there can be several ones. */
private val Schema.propertyKind: JsonValueKind?
    get() = jsonValueKind.takeIf { oneOfSchemas.isNullOrEmpty() && anyOfSchemas.isNullOrEmpty() }

/** The sealed interface [parentName] and the ones that it contains. */
private fun ApiModel.sealedTree(
    parentName: String,
    models: Map<String, ModelSpec>,
    visited: MutableSet<String> = mutableSetOf(),
): Set<String> {
    if (visited.add(parentName)) {
        sealedParents[parentName]
            .orEmpty()
            .filter { models[it] is ModelSpec.SealedClassSpec }
            .forEach { sealedTree(it, models, visited) }
    }
    return visited
}

/** The classes that implement the sealed interface [parentName], directly or through another sealed interface. */
private fun ApiModel.leafSubtypes(
    parentName: String,
    models: Map<String, ModelSpec>,
    visited: MutableSet<String> = mutableSetOf(),
): List<String> =
    sealedParents[parentName].orEmpty().filter { models[it].isClass() && visited.add(it) }.flatMap { name ->
        if (models[name] is ModelSpec.SealedClassSpec) leafSubtypes(name, models, visited) else listOf(name)
    }

/** The variants of the sealed interface [parentName] that are not objects. */
private fun ApiModel.valueSubtypes(
    parentName: String,
    models: Map<String, ModelSpec>,
    modelPackage: String,
): List<ValueSubtypeSpec> {
    val subtypes =
        sealedTree(parentName, models).flatMap { owner ->
            val usedNames = mutableSetOf(owner, "Companion")
            sealedParents[owner]
                .orEmpty()
                .distinct()
                .filterNot { models[it].isClass() }
                .mapNotNull { name -> valueSubtype(name, owner, usedNames, modelPackage) }
        }
    subtypes.groupBy { Triple(it.kind, it.itemKind, it.values) }.filterValues { it.size > 1 }.forEach { [kinds, sameKind] ->
        logger.warn {
            "$parentName has several ${kinds.first.name.lowercase()} variants of the same type: all of them are read as ${sameKind.first().name}"
        }
    }
    return subtypes
}

private fun ApiModel.valueSubtype(
    name: String,
    owner: String,
    usedNames: MutableSet<String>,
    modelPackage: String,
): ValueSubtypeSpec? {
    val schema = schemas[name]
    val kind = schema?.jsonValueKind
    if (kind == null || kind == JsonValueKind.OBJECT) {
        logger.warn { "$name is not supported in the oneOf of $owner" }
        return null
    }
    return ValueSubtypeSpec(
        name = valueClassName(name, owner).uniqueIn(usedNames),
        type = referencedType(name).toDomainType(modelPackage).asNonNullable(),
        kind = kind,
        owner = owner,
        itemKind = if (kind == JsonValueKind.ARRAY) resolveSchema(schema.items)?.jsonValueKind else null,
        values = if (kind == JsonValueKind.STRING) schema.allowedValues() else emptyList(),
    )
}

private val Schema.jsonValueKind: JsonValueKind?
    get() =
        when (firstApiType) {
            ApiSchemaType.ARRAY -> JsonValueKind.ARRAY
            ApiSchemaType.STRING -> JsonValueKind.STRING
            ApiSchemaType.NUMBER, ApiSchemaType.INTEGER -> JsonValueKind.NUMBER
            ApiSchemaType.BOOLEAN -> JsonValueKind.BOOLEAN
            ApiSchemaType.OBJECT -> JsonValueKind.OBJECT
            else -> JsonValueKind.OBJECT.takeIf { !properties.isNullOrEmpty() }
        }

/** The name of a value class is nested in [owner]: it does not repeat the name of the owner given to an inline variant. */
private fun ApiModel.valueClassName(
    name: String,
    owner: String,
): String {
    val className = inlineTypeName(name)
    val shortName = className.removePrefix(inlineTypeName(owner))
    val isValidName = shortName.firstOrNull()?.isUpperCase() == true && shortName !in kotlinTypeNames && shortName !in schemas
    return if (isValidName) shortName else className
}

private fun ModelSpec?.isClass(): Boolean =
    this is ModelSpec.DataClassSpec || this is ModelSpec.ObjectSpec || this is ModelSpec.SealedClassSpec

/** The value of the discriminator of the first sealed parent of [name] that has one, added by kotlinx.serialization. */
internal fun ApiModel.discriminatorValue(name: String): String? =
    sealedSubTypes[name].orEmpty().firstNotNullOfOrNull { discriminatorValues(name, it).firstOrNull() }

/**
 * The values of the discriminator of [parentName] for the subtype [name]: the ones of the mapping, else the ones of the enum of
 * its property, else its name. Empty when the parent has no discriminator.
 */
private fun ApiModel.discriminatorValues(
    name: String,
    parentName: String,
): List<String> {
    val parent = sealedSchema(parentName) ?: return emptyList()
    val discriminator = parent.discriminatorPropertyName ?: return emptyList()
    val mappedValues =
        parent.discriminatorMapping
            .orEmpty()
            .filterValues { it.substringAfterLast("/") == name }
            .keys
            .toList()
    return mappedValues
        .ifEmpty { (mergedProperties(name)[discriminator] as? Schema)?.allowedValues().orEmpty() }
        .ifEmpty { listOf(name) }
}

private fun ApiModel.schemaParts(name: String): List<Schema> {
    val schema = schemas[name] ?: return emptyList()
    return listOf(schema) + allOfParts(schema)
}

private fun ApiModel.mergedProperties(name: String) =
    schemaParts(name).flatMap { it.properties?.entries.orEmpty() }.associate { it.key to it.value }

/** The required properties of the schema [name]. A writeOnly property is absent from responses: it cannot identify a subtype. */
private fun ApiModel.requiredProperties(name: String): List<String> {
    val writeOnlyNames = mergedProperties(name).filterValues { (it as? Schema)?.isWriteOnly == true }.keys
    return schemaParts(name).flatMap { it.required.orEmpty() }.distinct().filterNot { it in writeOnlyNames }
}

/** The value of the required properties of the schema [name] that only accept one. */
private fun ApiModel.constantValues(name: String): Map<String, String> {
    val properties = mergedProperties(name)
    return requiredProperties(name)
        .mapNotNull { property ->
            (properties[property] as? Schema)?.allowedValues()?.singleOrNull()?.let { property to it }
        }.toMap()
}

private fun Schema.allowedValues(): List<String> =
    (constValue as? JsonPrimitive)?.contentOrNull?.let(::listOf) ?: enum.orEmpty().mapNotNull { it.contentOrNull }
