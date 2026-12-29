package org.litote.openapi.ktor.client.generator.adapter.parser

import community.flock.kotlinx.openapi.bindings.Schema
import io.github.oshai.kotlinlogging.KotlinLogging
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
import org.litote.openapi.ktor.client.generator.domain.ModelSpec
import org.litote.openapi.ktor.client.generator.domain.SubtypeHint

private val logger = KotlinLogging.logger {}

/**
 * Chooses how the `oneOf` models of [models] are read and written:
 * - without discriminator, the subtype is selected from its required properties;
 * - with a discriminator that the subtypes declare as a property, the subtype is selected from the value of this property. The
 *   polymorphic serializer of kotlinx.serialization cannot be used: it adds the discriminator itself and fails when a
 *   property has the same name;
 * - else the discriminator is added by kotlinx.serialization (no [ModelSpec.SealedClassSpec.subtypeHints]).
 */
internal fun ApiModel.withSubtypeHints(models: List<ModelSpec>): List<ModelSpec> {
    val modelsByName = models.associateBy { it.name }
    return models.map { model -> if (model is ModelSpec.SealedClassSpec) withSubtypeHints(model, modelsByName) else model }
}

private fun ApiModel.withSubtypeHints(
    model: ModelSpec.SealedClassSpec,
    models: Map<String, ModelSpec>,
): ModelSpec.SealedClassSpec {
    val discriminator = model.discriminatorPropertyName
    val leaves = leafSubtypes(model.name, models)
    val hints =
        when {
            discriminator == null -> {
                leaves.map { SubtypeHint(it, requiredProperties(it), constantValues = constantValues(it)) }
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
    return model.copy(subtypeHints = hints.ifEmpty { null })
}

/** The classes that implement the sealed interface [parentName], directly or through another sealed interface. */
private fun ApiModel.leafSubtypes(
    parentName: String,
    models: Map<String, ModelSpec>,
    visited: MutableSet<String> = mutableSetOf(),
): List<String> =
    sealedParents[parentName].orEmpty().filter(visited::add).flatMap { name ->
        val model = models[name]
        when {
            model is ModelSpec.SealedClassSpec -> {
                leafSubtypes(name, models, visited)
            }

            model.isClass() -> {
                listOf(name)
            }

            else -> {
                logger.warn { "$name is not an object: it is not supported in the oneOf of $parentName" }
                emptyList()
            }
        }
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
    return listOf(schema) + schema.allOf.orEmpty().mapNotNull { resolveSchema(it) }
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
