package org.litote.openapi.ktor.client.generator.domain

public fun analyzeModelUsage(spec: GenerationSpec): Map<String, Set<String>> {
    val allModels = spec.models.associateBy { it.name }
    val usage: MutableMap<String, MutableSet<String>> =
        spec.models
            .associate { it.name to mutableSetOf<String>() }
            .toMutableMap()

    spec.clients.forEach { client ->
        val directRefs = collectDirectRefs(client)
        val allRefs = resolveTransitiveDeps(directRefs, allModels)
        allRefs.forEach { modelName ->
            usage.getOrPut(modelName) { mutableSetOf() }.add(client.name)
        }
    }

    propagateUsage(usage, allModels)

    return usage
}

private fun collectModelRefs(type: DomainTypeSpec): Set<String> =
    when (type) {
        is DomainTypeSpec.ModelReferenceSpec -> setOf(type.name)

        is DomainTypeSpec.ListTypeSpec -> collectModelRefs(type.element)

        is DomainTypeSpec.SetTypeSpec -> collectModelRefs(type.element)

        is DomainTypeSpec.MapTypeSpec -> collectModelRefs(type.value)

        is DomainTypeSpec.InlineTypeSpec -> setOfNotNull(type.owner)

        is DomainTypeSpec.PrimitiveSpec,
        is DomainTypeSpec.JsonTypeSpec,
        is DomainTypeSpec.BinaryTypeSpec,
        -> emptySet()
    }

public fun collectModelRefs(model: ModelSpec): Set<String> =
    when (model) {
        is ModelSpec.DataClassSpec -> {
            val refs = mutableSetOf<String>()
            refs.addAll(model.sealedParentNames)
            refs.addAll(model.interfaceParentNames)
            (model.properties + listOfNotNull(model.additionalProperties?.property)).forEach { (val type, val nestedModels) ->
                refs.addAll(collectModelRefs(type))
                nestedModels.forEach { nested -> refs.addAll(collectModelRefs(nested)) }
            }
            refs
        }

        is ModelSpec.ObjectSpec -> {
            val refs = mutableSetOf<String>()
            refs.addAll(model.sealedParentNames)
            refs
        }

        is ModelSpec.InterfaceSpec -> {
            val refs = mutableSetOf<String>()
            refs.addAll(model.interfaceParentNames)
            model.properties.forEach { (val type, val nestedModels) ->
                refs.addAll(collectModelRefs(type))
                nestedModels.forEach { nested -> refs.addAll(collectModelRefs(nested)) }
            }
            refs
        }

        is ModelSpec.SealedClassSpec -> {
            model.sealedParentNames.toSet() + model.valueSubtypes.flatMap { collectModelRefs(it.type) }
        }

        is ModelSpec.EnumSpec,
        is ModelSpec.AliasSpec,
        -> {
            emptySet()
        }
    }

private fun collectDirectRefs(client: ClientSpec): Set<String> {
    val refs = mutableSetOf<String>()
    client.operations.forEach { (val parameters, val requestBody, val inlineModels, val responses, val sseEvents) ->
        parameters.forEach { (val type, val additionalModel) ->
            refs.addAll(collectModelRefs(type))
            additionalModel?.let { refs.addAll(collectModelRefs(it)) }
        }
        requestBody?.let { body ->
            refs.addAll(collectModelRefs(body.type))
            body.formFields.forEach { field -> refs.addAll(collectModelRefs(field.type)) }
        }
        inlineModels.forEach { model -> refs.addAll(collectModelRefs(model)) }
        responses.forEach { response -> response.bodyType?.let { refs.addAll(collectModelRefs(it)) } }
        sseEvents.forEach { event -> refs.addAll(collectModelRefs(event.dataType)) }
    }
    return refs
}

private fun resolveTransitiveDeps(
    directRefs: Set<String>,
    allModels: Map<String, ModelSpec>,
): Set<String> {
    val resolved = mutableSetOf<String>()
    val frontier = ArrayDeque(directRefs.toList())
    while (frontier.isNotEmpty()) {
        val name = frontier.removeFirst()
        if (resolved.add(name)) {
            val model = allModels[name] ?: continue
            collectModelRefs(model).forEach { dep ->
                if (dep !in resolved) frontier.add(dep)
            }
        }
    }
    return resolved
}

/**
 * Propagates the client sets until stable (fixpoint), from each model to the models it references and from each sealed parent
 * to its subtypes.
 *
 * A sealed parent and its subtypes must be generated in the same module. As a subtype references its parents, all the models
 * linked by parent relationships, even indirectly, end up with the same client set.
 */
private fun propagateUsage(
    usage: MutableMap<String, MutableSet<String>>,
    allModels: Map<String, ModelSpec>,
) {
    val subtypes: Map<String, List<String>> =
        allModels.values
            .flatMap { model -> model.sealedParents().map { it to model.name } }
            .groupBy({ [parent, _] -> parent }, { [_, subtype] -> subtype })
    val dependencies = allModels.mapValues { [name, model] -> collectModelRefs(model) + subtypes[name].orEmpty() }

    var changed = true
    while (changed) {
        changed = false
        dependencies.forEach { [name, dependencyNames] ->
            val clients = usage[name].orEmpty().toSet()
            dependencyNames.forEach { dependency ->
                if (usage.getOrPut(dependency) { mutableSetOf() }.addAll(clients)) changed = true
            }
        }
    }
}

private fun ModelSpec.sealedParents(): List<String> =
    when (this) {
        is ModelSpec.DataClassSpec -> sealedParentNames
        is ModelSpec.ObjectSpec -> sealedParentNames
        is ModelSpec.SealedClassSpec -> sealedParentNames
        else -> emptyList()
    }

/**
 * Computes the direct Gradle compile dependencies between per-group shared subprojects.
 *
 * For each group in [sharedGroups], finds which OTHER groups contain models that are
 * directly referenced by models in this group. Groups form a DAG (no cycles) because
 * transitive analysis ensures a model referenced by a group's model will have a SUPERSET
 * client-group, never a strict subset (which would create a cycle).
 *
 * @return map from each SharedGroupSpec to the set of SharedGroupSpecs it depends on
 */
public fun computeGroupDeps(sharedGroups: List<SharedGroupSpec>): Map<SharedGroupSpec, Set<SharedGroupSpec>> {
    val modelToGroup: Map<String, SharedGroupSpec> =
        sharedGroups
            .flatMap { group -> group.spec.models.map { model -> model.name to group } }
            .toMap()

    return sharedGroups.associateWith { group ->
        group.spec.models
            .flatMap { model -> collectModelRefs(model) }
            .mapNotNull { refName ->
                val depGroup = modelToGroup[refName]
                if (depGroup != null && depGroup != group) depGroup else null
            }.toSet()
    }
}
