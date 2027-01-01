package org.litote.openapi.ktor.client.generator.adapter.parser

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
import org.litote.openapi.ktor.client.generator.domain.uniqueIn

private const val COMPONENTS_KEY = "components"
private const val SCHEMAS_KEY = "schemas"
private const val PROPERTIES_KEY = "properties"
private const val REQUIRED_KEY = "required"
private const val ALL_OF_KEY = "allOf"
private const val ONE_OF_KEY = "oneOf"
private const val TYPE_KEY = "type"
private const val OBJECT_TYPE = "object"
private const val DISCRIMINATOR_KEY = "discriminator"
private const val PROPERTY_NAME_KEY = "propertyName"
private const val MAPPING_KEY = "mapping"
private const val CONTENT_KEY = "content"
private const val SCHEMA_KEY = "schema"

private val compositionKeys = setOf(ONE_OF_KEY, "anyOf", ALL_OF_KEY)

/**
 * Declares the properties that are next to a `oneOf` of several references in each of its variants, since a sealed interface is
 * generated for this `oneOf`, and the data is in the classes of its variants:
 *
 * `"Event": { "properties": { "id": … }, "oneOf": [{ "$ref": "#/components/schemas/Created" }, …] }`: `Created` has an `id`.
 *
 * A variant that is also used elsewhere, where it has no `id`, does not change: the `oneOf` has its own version (`EventCreated`).
 * It applies to the component schemas, to the bodies, and to the schemas that they contain. See [liftUnionProperties] for the other unions.
 */
internal fun declareSharedProperties(jsonContent: String): String {
    val document = Json.parseToJsonElement(jsonContent) as? JsonObject ?: return jsonContent
    return SharedPropertiesDeclarations(document).document().toString()
}

private class SharedPropertiesDeclarations(
    private val document: JsonObject,
) {
    private val components = document.objectAt(COMPONENTS_KEY)
    private val schemas = components.objectAt(SCHEMAS_KEY).toMutableMap()
    private val usedNames = schemas.keys.toMutableSet()

    /** The number of references to each component schema. */
    private val referenceCounts = mutableMapOf<String, Int>().also { countReferences(document, it) }

    /** The component schemas used in an `allOf`: their properties are inherited. */
    private val inheritedNames = mutableSetOf<String>().also { collectInheritedNames(document, it) }

    fun document(): JsonObject {
        declareInNestedUnions()
        schemas.keys.toList().forEach { name ->
            (schemas[name] as? JsonObject)?.let { schemas[name] = declareInVariants(it, name, setOf(name), name in inheritedNames) }
        }
        val newDocument = JsonObject(document.mapValues { [key, value] -> if (key == COMPONENTS_KEY) value else bodies(value, null) })
        if (SCHEMAS_KEY !in components) return newDocument
        val newComponents =
            components.mapValues { [key, value] ->
                if (key == "requestBodies" || key == "responses") namedBodies(value, key) else value
            }
        // The bodies can declare new schemas: they are processed before.
        return JsonObject(newDocument + (COMPONENTS_KEY to JsonObject(newComponents + (SCHEMAS_KEY to JsonObject(schemas)))))
    }

    /** The unions in the component schemas, including the ones of the schemas declared for their variants. */
    private fun declareInNestedUnions() {
        val processedNames = mutableSetOf<String>()
        while (true) {
            val name = schemas.keys.firstOrNull { it !in processedNames } ?: return
            processedNames += name
            (schemas[name] as? JsonObject)?.let { schemas[name] = nestedSchemas(it, name) }
        }
    }

    /** [schema] with the unions of its properties, items, values of map and variants. */
    private fun nestedSchemas(
        schema: JsonObject,
        owner: String,
    ): JsonObject =
        JsonObject(
            schema.mapValues { [key, value] ->
                when {
                    key == PROPERTIES_KEY && value is JsonObject -> {
                        JsonObject(value.mapValues { [name, property] -> nestedSchema(property, "${owner}_$name") })
                    }

                    key == "items" || key == "additionalProperties" -> {
                        nestedSchema(value, owner)
                    }

                    key in compositionKeys && value is JsonArray -> {
                        JsonArray(value.map { if (it is JsonObject) nestedSchemas(it, owner) else it })
                    }

                    else -> {
                        value
                    }
                }
            },
        )

    /** Without `properties`, the union becomes a sealed interface: see [declareSealedUnions]. */
    private fun nestedSchema(
        element: JsonElement,
        owner: String,
    ): JsonElement {
        val schema = (element as? JsonObject)?.let { nestedSchemas(it, owner) } ?: return element
        if (!schema.isUnionOfReferences() || schema.objectAt(PROPERTIES_KEY).isEmpty()) return schema
        return declareInVariants(schema, owner, emptySet()).withoutProperties()
    }

    private fun namedBodies(
        bodies: JsonElement,
        key: String,
    ): JsonElement =
        (bodies as? JsonObject)?.let { JsonObject(it.mapValues { [name, body] -> bodies(body, "${name}_${bodySuffix(key)}") }) } ?: bodies

    private fun bodySuffix(key: String): String = if (key.startsWith("request")) "Request" else "Response"

    /** [element] with the variants of the unions of its bodies. [owner] is the name of the operation, then of the body. */
    private fun bodies(
        element: JsonElement,
        owner: String?,
    ): JsonElement =
        when (element) {
            is JsonArray -> {
                JsonArray(element.map { bodies(it, owner) })
            }

            is JsonObject -> {
                val name = (element["operationId"] as? JsonPrimitive)?.contentOrNull ?: owner
                JsonObject(
                    element.mapValues { [key, value] ->
                        when {
                            key == CONTENT_KEY && value is JsonObject && name != null -> content(value, name)
                            key == "requestBody" || key == "responses" -> bodies(value, name?.let { "${it}_${bodySuffix(key)}" })
                            else -> bodies(value, name)
                        }
                    },
                )
            }

            is JsonPrimitive -> {
                element
            }
        }

    private fun content(
        content: JsonObject,
        owner: String,
    ): JsonObject =
        JsonObject(
            content.mapValues { [_, mediaType] ->
                val schema = (mediaType as? JsonObject)?.get(SCHEMA_KEY) as? JsonObject
                if (schema == null) {
                    mediaType
                } else {
                    JsonObject(mediaType + (SCHEMA_KEY to declareInVariants(nestedSchemas(schema, owner), owner, emptySet())))
                }
            },
        )

    /**
     * The union [schema], with variants that have its properties. It keeps them only when they are inherited.
     *
     * @param visited the names of the unions that contain this one
     */
    private fun declareInVariants(
        schema: JsonObject,
        owner: String,
        visited: Set<String>,
        isInherited: Boolean = false,
    ): JsonObject {
        val variants = schema.arrayAt(ONE_OF_KEY)
        if (!schema.isUnionOfReferences()) return schema
        val discriminator = (schema.objectAt(DISCRIMINATOR_KEY)[PROPERTY_NAME_KEY] as? JsonPrimitive)?.contentOrNull
        val shared = objectProperties(schema, emptySet())
        val newNames = mutableMapOf<String, String>()
        val newVariants =
            variants.map { variant ->
                val name = variant.schemaName()
                if (name == null) {
                    (variant as? JsonObject)?.takeIf { it.isObject() }?.withMissing(shared, discriminator) ?: variant
                } else {
                    val newName = variantName(name, shared, discriminator, owner, visited)
                    if (newName == name) variant else variantReference(newName).also { newNames[name] = newName }
                }
            }
        if (newVariants == variants && variants.none { it.schemaName() in changedInPlace }) return schema
        val union = if (isInherited) schema else schema.withoutProperties()
        return JsonObject(union + (ONE_OF_KEY to JsonArray(newVariants))).withMapping(newNames, discriminator)
    }

    private val changedInPlace = mutableSetOf<String?>()

    /** The name of the schema of the variant [name] with the [shared] properties: itself when it is only used in this union. */
    private fun variantName(
        name: String,
        shared: SharedProperties,
        discriminator: String?,
        owner: String,
        visited: Set<String>,
    ): String {
        val schema = (schemas[name] as? JsonObject)?.takeIf { name !in visited && it.isObject() } ?: return name
        val newSchema = schema.withMissing(shared, discriminator)
        if (newSchema == schema) return name
        val isOnlyHere = referenceCounts[name] == 1
        val newName = if (isOnlyHere) name else "${inlineTypeName(owner)}${inlineTypeName(name)}".uniqueIn(usedNames)
        if (isOnlyHere) {
            changedInPlace += name
        } else {
            referenceCounts[newName] = 1
            countReferences(newSchema, referenceCounts)
        }
        schemas[newName] = newSchema
        schemas[newName] = declareInVariants(newSchema, newName, visited + name + newName)
        return newName
    }

    /**
     * This schema with the [shared] properties that it does not declare, except the [discriminator]: it is added to the JSON when
     * the classes do not have it.
     */
    private fun JsonObject.withMissing(
        shared: SharedProperties,
        discriminator: String?,
    ): JsonObject {
        val missing = shared.schemas - objectProperties(this, emptySet()).schemas.keys - setOfNotNull(discriminator)
        if (missing.isEmpty()) return this
        val required = (arrayAt(REQUIRED_KEY) + missing.keys.filter { it in shared.required }.map { JsonPrimitive(it) }).distinct()
        val content = this + (PROPERTIES_KEY to JsonObject(objectAt(PROPERTIES_KEY) + missing))
        return JsonObject(if (required.isEmpty()) content else content + (REQUIRED_KEY to JsonArray(required)))
    }

    /** The mapping of the discriminator leads to the new variants. The implicit value of a variant is the name of its schema. */
    private fun JsonObject.withMapping(
        newNames: Map<String, String>,
        discriminator: String?,
    ): JsonObject {
        if (discriminator == null || newNames.isEmpty()) return this
        val declaration = objectAt(DISCRIMINATOR_KEY)
        val mapping =
            declaration.objectAt(MAPPING_KEY).mapValues { [_, target] ->
                val name = (target as? JsonPrimitive)?.contentOrNull?.substringAfterLast("/")
                newNames[name]?.let { JsonPrimitive("$SCHEMAS_REF_PREFIX$it") } ?: target
            }
        val implicitValues =
            newNames
                .filterValues { newName ->
                    val target = JsonPrimitive("$SCHEMAS_REF_PREFIX$newName")
                    val property = (schemas[newName] as? JsonObject)?.let { objectProperties(it, emptySet()).schemas[discriminator] }
                    target !in mapping.values && (property as? JsonObject).let { it == null || ("enum" !in it && "const" !in it) }
                }.mapValues { [_, newName] -> JsonPrimitive("$SCHEMAS_REF_PREFIX$newName") }
        val newMapping = mapping + implicitValues
        if (newMapping.isEmpty()) return this
        return JsonObject(this + (DISCRIMINATOR_KEY to JsonObject(declaration + (MAPPING_KEY to JsonObject(newMapping)))))
    }

    /** The properties of [schema], including the ones of its `allOf`. */
    private fun objectProperties(
        schema: JsonObject,
        visited: Set<String>,
    ): SharedProperties {
        val parts =
            schema.arrayAt(ALL_OF_KEY).mapNotNull { part ->
                val name = part.schemaName()
                val target = if (name == null) part else schemas[name].takeIf { name !in visited }
                (target as? JsonObject)?.let { objectProperties(it, visited + setOfNotNull(name)) }
            }
        val required = schema.arrayAt(REQUIRED_KEY).mapNotNull { (it as? JsonPrimitive)?.contentOrNull }
        return SharedProperties(
            schemas = parts.fold(emptyMap<String, JsonElement>()) { all, part -> all + part.schemas } + schema.objectAt(PROPERTIES_KEY),
            required = parts.flatMap { it.required }.toSet() + required,
        )
    }

    private fun variantReference(name: String) = JsonObject(mapOf(REF_KEY to JsonPrimitive("$SCHEMAS_REF_PREFIX$name")))
}

private fun JsonObject.withoutProperties() = JsonObject(this - PROPERTIES_KEY - REQUIRED_KEY - ALL_OF_KEY)

private class SharedProperties(
    val schemas: Map<String, JsonElement>,
    val required: Set<String>,
)

/** Whether a sealed interface is generated for this schema when it is a component or a body. */
internal fun JsonObject.isUnionOfReferences(): Boolean = arrayAt(ONE_OF_KEY).count { it is JsonObject && REF_KEY in it } > 1

private fun JsonObject.isObject(): Boolean =
    this[TYPE_KEY] == JsonPrimitive(OBJECT_TYPE) ||
        (TYPE_KEY !in this && (PROPERTIES_KEY in this || ALL_OF_KEY in this || isUnionOfReferences()))

private fun JsonElement.schemaName(): String? =
    ((this as? JsonObject)?.get(REF_KEY) as? JsonPrimitive)
        ?.contentOrNull
        ?.takeIf { it.startsWith(SCHEMAS_REF_PREFIX) }
        ?.removePrefix(SCHEMAS_REF_PREFIX)

private fun countReferences(
    element: JsonElement,
    counts: MutableMap<String, Int>,
) {
    element.schemaName()?.let { counts[it] = counts.getOrDefault(it, 0) + 1 }
    element.children().forEach { countReferences(it, counts) }
}

private fun collectInheritedNames(
    element: JsonElement,
    names: MutableSet<String>,
) {
    if (element is JsonObject) element.arrayAt(ALL_OF_KEY).mapNotNullTo(names) { it.schemaName() }
    element.children().forEach { collectInheritedNames(it, names) }
}

private fun JsonElement.children(): Collection<JsonElement> =
    when (this) {
        is JsonArray -> this
        is JsonObject -> values
        is JsonPrimitive -> emptyList()
    }

internal fun JsonObject.arrayAt(key: String): List<JsonElement> = (this[key] as? JsonArray).orEmpty()
