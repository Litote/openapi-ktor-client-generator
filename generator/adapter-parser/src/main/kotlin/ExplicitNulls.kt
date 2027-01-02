package org.litote.openapi.ktor.client.generator.adapter.parser

import io.github.oshai.kotlinlogging.KotlinLogging
import org.litote.openapi.ktor.client.generator.domain.DomainTypeSpec
import org.litote.openapi.ktor.client.generator.domain.GenerationSpec
import org.litote.openapi.ktor.client.generator.domain.ModelPropertySpec
import org.litote.openapi.ktor.client.generator.domain.ModelSpec
import org.litote.openapi.ktor.client.generator.domain.OperationSpec
import org.litote.openapi.ktor.client.generator.domain.collectModelRefs

/**
 * Keeps [ModelPropertySpec.isExplicitNull] only where it is useful and compiles:
 * - in the models that a request body can contain: the other ones are only read;
 * - when all the classes that share a property through an interface (`allOf`) agree, since its type must be the same in all of them.
 */
internal fun GenerationSpec.withExplicitNullInRequests(): GenerationSpec = ExplicitNulls(this).filter()

private val logger = KotlinLogging.logger {}

private class ExplicitNulls(
    private val spec: GenerationSpec,
) {
    private val models = spec.models.associateBy { it.name }

    private val subtypes: Map<String, List<String>> =
        spec.models
            .flatMap { model -> (model.sealedParents() + model.interfaces()).filter { it != model.name }.map { it to model.name } }
            .groupBy({ it.first }, { it.second })

    private val allModels: List<ModelSpec> =
        (
            spec.models +
                spec.clients.flatMap { client ->
                    client.operations.flatMap { it.allInlineModels() }
                }
        ).flatMap { it.withNestedModels() }

    /** The interfaces linked by the classes that implement them, for each interface. */
    private val interfaceGroups: Map<String, Set<String>> =
        allModels.map { it.interfaces() }.filter { it.isNotEmpty() }.fold(emptyMap()) { groups, names ->
            val group = names + names.flatMap { groups[it].orEmpty() }
            groups + group.associateWith { group }
        }

    private val requestModels: Set<String> =
        withDependencies(
            spec.clients.flatMap { client ->
                client.operations.flatMap { operation ->
                    operation.requestTypes().flatMap { it.modelNames() } +
                        operation.allInlineModels().filter { operation.isInRequest(it) }.flatMap { collectModelRefs(it) }
                }
            },
        )

    /** The names of the properties that a class or an interface of the group does not declare with an explicit null. */
    private val otherProperties: Map<Set<String>, Set<String>> =
        allModels
            .groupBy { it.interfaceGroup() }
            .mapValues { [_, models] ->
                models
                    .flatMap { it.properties() }
                    .filterNot { it.isExplicitNull }
                    .map { it.originalName }
                    .toSet()
            }

    fun filter(): GenerationSpec {
        warnAboutSharedProperties()
        return spec.copy(
            models = spec.models.map { filter(it, it.name in requestModels) },
            clients =
                spec.clients.map { client ->
                    client.copy(operations = client.operations.map(::filter))
                },
        )
    }

    private fun warnAboutSharedProperties() {
        allModels
            .filter { model -> model.interfaceGroup().any { it in requestModels } }
            .forEach { model ->
                val excludedNames = otherProperties[model.interfaceGroup()].orEmpty()
                model.properties().filter { it.isExplicitNull && it.originalName in excludedNames }.forEach { property ->
                    logger.warn {
                        "An explicit null cannot be sent for ${model.name}.${property.originalName}: " +
                            "another class with the same allOf declares this property as required, or without null"
                    }
                }
            }
    }

    private fun filter(operation: OperationSpec): OperationSpec =
        operation.copy(
            requestBody =
                operation.requestBody?.let { body ->
                    body.copy(inlineModels = body.inlineModels.map { filter(it, isInRequest = true) })
                },
            inlineModels = operation.inlineModels.map { filter(it, operation.isInRequest(it)) },
        )

    private fun filter(
        model: ModelSpec,
        isInRequest: Boolean,
    ): ModelSpec {
        val group = model.interfaceGroup()
        val isKept = isInRequest || group.any { it in requestModels }
        val excludedNames = if (group.isEmpty()) emptySet() else otherProperties[group].orEmpty()
        val properties =
            model.properties().map { property ->
                property.copy(
                    isExplicitNull = property.isExplicitNull && isKept && property.originalName !in excludedNames,
                    nestedModels = property.nestedModels.map { filter(it, isKept) },
                )
            }
        return when (model) {
            is ModelSpec.DataClassSpec -> {
                val additionalProperties = model.additionalProperties
                val property =
                    additionalProperties?.property?.let { it.copy(nestedModels = it.nestedModels.map { nested -> filter(nested, isKept) }) }
                model.copy(
                    properties = properties,
                    additionalProperties = property?.let { additionalProperties.copy(property = it) },
                )
            }

            is ModelSpec.InterfaceSpec -> {
                model.copy(properties = properties)
            }

            else -> {
                model
            }
        }
    }

    private fun ModelSpec.interfaceGroup(): Set<String> = interfaces().firstNotNullOfOrNull { interfaceGroups[it] }.orEmpty()

    /** The models [names], and all the ones that their JSON can contain. */
    private fun withDependencies(names: List<String>): Set<String> {
        val result = mutableSetOf<String>()
        val remaining = ArrayDeque(names)
        while (remaining.isNotEmpty()) {
            val name = remaining.removeFirst()
            if (result.add(name)) {
                remaining += models[name]?.let { collectModelRefs(it) }.orEmpty() + subtypes[name].orEmpty()
            }
        }
        return result
    }
}

private fun OperationSpec.allInlineModels(): List<ModelSpec> = inlineModels + requestBody?.inlineModels.orEmpty()

private fun OperationSpec.requestTypes(): List<DomainTypeSpec> =
    requestBody?.let { body -> body.formFields.map { it.type } + body.type }.orEmpty()

/** Whether the inline model [model] is the one of the body of the request, or of its items. */
private fun OperationSpec.isInRequest(model: ModelSpec): Boolean =
    model in requestBody?.inlineModels.orEmpty() || requestTypes().any { model.name in it.inlineNames() }

private fun DomainTypeSpec.inlineNames(): Set<String> =
    when (this) {
        is DomainTypeSpec.InlineTypeSpec -> setOf(name)
        is DomainTypeSpec.ListTypeSpec -> element.inlineNames()
        is DomainTypeSpec.SetTypeSpec -> element.inlineNames()
        is DomainTypeSpec.MapTypeSpec -> value.inlineNames()
        else -> emptySet()
    }

private fun DomainTypeSpec.modelNames(): Set<String> =
    when (this) {
        is DomainTypeSpec.ModelReferenceSpec -> setOf(name)
        is DomainTypeSpec.ListTypeSpec -> element.modelNames()
        is DomainTypeSpec.SetTypeSpec -> element.modelNames()
        is DomainTypeSpec.MapTypeSpec -> value.modelNames()
        else -> emptySet()
    }

private fun ModelSpec.properties(): List<ModelPropertySpec> =
    when (this) {
        is ModelSpec.DataClassSpec -> properties
        is ModelSpec.InterfaceSpec -> properties
        else -> emptyList()
    }

private fun ModelSpec.withNestedModels(): List<ModelSpec> {
    val additionalProperty = (this as? ModelSpec.DataClassSpec)?.additionalProperties?.property
    return (properties() + listOfNotNull(additionalProperty)).flatMap { it.nestedModels }.flatMap { it.withNestedModels() } + this
}

/** The interfaces that this model implements, and itself when it is one. */
private fun ModelSpec.interfaces(): Set<String> =
    when (this) {
        is ModelSpec.DataClassSpec -> interfaceParentNames.toSet()
        is ModelSpec.InterfaceSpec -> interfaceParentNames.toSet() + name
        else -> emptySet()
    }

private fun ModelSpec.sealedParents(): List<String> =
    when (this) {
        is ModelSpec.DataClassSpec -> sealedParentNames
        is ModelSpec.ObjectSpec -> sealedParentNames
        is ModelSpec.SealedClassSpec -> sealedParentNames
        else -> emptyList()
    }
