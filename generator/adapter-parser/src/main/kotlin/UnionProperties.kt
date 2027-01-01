package org.litote.openapi.ktor.client.generator.adapter.parser

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull

private const val COMPONENTS_KEY = "components"
private const val SCHEMAS_KEY = "schemas"
private const val PROPERTIES_KEY = "properties"
private const val REQUIRED_KEY = "required"
private const val ALL_OF_KEY = "allOf"
private const val ONE_OF_KEY = "oneOf"
private const val ANY_OF_KEY = "anyOf"
private const val TYPE_KEY = "type"
private const val STRING_TYPE = "string"
private const val OBJECT_TYPE = "object"

/** The keys that do not change the type of a property. */
private val annotationKeys = setOf("description", "title", "example", "examples")

private val anySchema = JsonObject(emptyMap())

/**
 * Declares the properties of the variants of a `oneOf` or an `anyOf` in the object that contains it, since a class is generated for
 * this object, not for its variants. They are optional, unless all the variants require them. The union is:
 * - next to the `properties`: `{ "properties": { "id": … }, "oneOf": [{ "properties": { "text": … } }, …] }`;
 * - or in the `allOf` of the object: `{ "allOf": [{ "$ref": "#/components/schemas/Union" }, { "properties": … }] }`.
 *
 * A `oneOf` with several references is a sealed interface, even next to `properties`: it does not change.
 */
internal fun liftUnionProperties(jsonContent: String): String {
    val document = Json.parseToJsonElement(jsonContent) as? JsonObject ?: return jsonContent
    val components = document.objectAt(COMPONENTS_KEY)
    val lifting = UnionPropertiesLifting(components.objectAt(SCHEMAS_KEY))
    val newDocument = lifting.lift(document) as JsonObject
    if (SCHEMAS_KEY !in components) return newDocument.toString()
    val newComponents = JsonObject(newDocument.objectAt(COMPONENTS_KEY) + (SCHEMAS_KEY to lifting.componentSchemas()))
    return JsonObject(newDocument + (COMPONENTS_KEY to newComponents)).toString()
}

private class UnionPropertiesLifting(
    private val schemas: JsonObject,
) {
    fun componentSchemas(): JsonObject = JsonObject(schemas.mapValues { [name, schema] -> lift(schema, name) })

    /** [element] and the schemas that it contains, with the properties of their unions. */
    fun lift(
        element: JsonElement,
        componentName: String? = null,
    ): JsonElement =
        when (element) {
            is JsonArray -> {
                JsonArray(element.map { lift(it) })
            }

            is JsonObject -> {
                val properties = liftedProperties(element, componentName)
                val schema = JsonObject(element.mapValues { [_, value] -> lift(value) })
                if (properties.isEmpty()) schema else schema.withProperties(properties)
            }

            is JsonPrimitive -> {
                element
            }
        }

    /** An inline `allOf` without `properties` is not generated as a class, unlike the one of a component. */
    private fun liftedProperties(
        schema: JsonObject,
        componentName: String?,
    ): Map<String, UnionProperty> {
        val hasProperties = schema.objectAt(PROPERTIES_KEY).isNotEmpty()
        if (schema.isUnionOfReferences() || (!hasProperties && !(componentName != null && ALL_OF_KEY in schema))) return emptyMap()
        return allOfUnionProperties(schema, setOfNotNull(componentName)) +
            (if (hasProperties) unionProperties(schema, emptySet()) else emptyMap())
    }

    /**
     * The properties of the unions that are in the `allOf` of [schema], except the ones that have it as a variant: it inherits from them,
     * and it is not one of their other variants.
     */
    private fun allOfUnionProperties(
        schema: JsonObject,
        visited: Set<String>,
    ): Map<String, UnionProperty> =
        schema.arrayAt(ALL_OF_KEY).fold(emptyMap()) { properties, part ->
            val [target, names] = resolve(part, visited) ?: return@fold properties
            val inherited = properties + allOfUnionProperties(target, names)
            if (target.hasVariant(visited)) inherited else inherited + unionProperties(target, names)
        }

    /** Whether one of the [names] is a variant of this union, directly or in another union. */
    private fun JsonObject.hasVariant(
        names: Set<String>,
        visited: Set<String> = emptySet(),
    ): Boolean =
        (arrayAt(ONE_OF_KEY) + arrayAt(ANY_OF_KEY)).any { variant ->
            val name = variant.referencedName()
            name != null && name !in visited && (name in names || (schemas[name] as? JsonObject)?.hasVariant(names, visited + name) == true)
        }

    /** The properties of the variants of the unions of [schema]. */
    private fun unionProperties(
        schema: JsonObject,
        visited: Set<String>,
    ): Map<String, UnionProperty> =
        listOf(ONE_OF_KEY, ANY_OF_KEY).fold(emptyMap()) { properties, key ->
            val variants =
                schema.arrayAt(key).mapNotNull { element ->
                    val variant = resolve(element, visited)
                    when {
                        variant == null -> emptyMap()
                        variant.first.canBeObject() -> allProperties(variant.first, variant.second)
                        else -> null
                    }
                }
            properties + merge(variants)
        }

    /** The properties of a variant, including the ones of its `allOf` and of its own unions. */
    private fun allProperties(
        schema: JsonObject,
        visited: Set<String>,
    ): Map<String, UnionProperty> {
        val required = schema.arrayAt(REQUIRED_KEY).mapNotNull { (it as? JsonPrimitive)?.contentOrNull }.toSet()
        val inherited =
            schema.arrayAt(ALL_OF_KEY).fold(emptyMap<String, UnionProperty>()) { properties, part ->
                val [target, names] = resolve(part, visited) ?: return@fold properties
                properties + allProperties(target, names)
            }
        val own = schema.objectAt(PROPERTIES_KEY).mapValues { [_, property] -> UnionProperty(property, isRequired = false) }
        return (unionProperties(schema, visited) + inherited + own).mapValues { [name, property] ->
            if (name in required) property.copy(isRequired = true) else property
        }
    }

    private fun merge(variants: List<Map<String, UnionProperty>>): Map<String, UnionProperty> =
        variants.flatMap { it.keys }.distinct().associateWith { name ->
            val declarations = variants.mapNotNull { it[name] }
            UnionProperty(
                schema = mergeSchemas(declarations.map { it.schema }),
                isRequired = declarations.size == variants.size && declarations.all { it.isRequired },
            )
        }

    /** The schema of a property declared by several variants: any value is accepted when their types are not the same. */
    private fun mergeSchemas(declarations: List<JsonElement>): JsonElement =
        when {
            declarations.distinctBy { if (it is JsonObject) it - annotationKeys else it }.size == 1 -> declarations.first()
            declarations.all { it is JsonObject && it[TYPE_KEY] == JsonPrimitive(STRING_TYPE) } -> stringSchema(declarations)
            else -> anySchema
        }

    /** Strings with different values (e.g. the constant that tells the variants apart) or formats. */
    private fun stringSchema(declarations: List<JsonElement>): JsonObject {
        val format = declarations.map { (it as JsonObject)["format"] }.distinct().singleOrNull()
        return JsonObject(listOfNotNull(TYPE_KEY to JsonPrimitive(STRING_TYPE), format?.let { "format" to it }).toMap())
    }

    /** The schema of [element] and the names of the components already followed. Null for a recursive or an unknown reference. */
    private fun resolve(
        element: JsonElement,
        visited: Set<String>,
    ): Pair<JsonObject, Set<String>>? {
        val schema = element as? JsonObject ?: return null
        val name = schema.referencedName() ?: return schema to visited
        val target = schemas[name] as? JsonObject
        return if (target == null || name in visited) null else target to visited + name
    }
}

private fun JsonElement.referencedName(): String? =
    ((this as? JsonObject)?.get(REF_KEY) as? JsonPrimitive)?.contentOrNull?.removePrefix(SCHEMAS_REF_PREFIX)

private data class UnionProperty(
    val schema: JsonElement,
    val isRequired: Boolean,
)

/** This schema with [properties], except the ones that it already declares. */
private fun JsonObject.withProperties(properties: Map<String, UnionProperty>): JsonObject {
    val declared = objectAt(PROPERTIES_KEY)
    val newProperties = properties - declared.keys
    if (newProperties.isEmpty()) return this
    val required = arrayAt(REQUIRED_KEY) + newProperties.filterValues { it.isRequired }.keys.map { JsonPrimitive(it) }
    val content = this + (PROPERTIES_KEY to JsonObject(declared + newProperties.mapValues { it.value.schema }))
    return JsonObject(if (required.isEmpty()) content else content + (REQUIRED_KEY to JsonArray(required.distinct())))
}

/** Whether the values of this schema can be objects: the other variants never describe the object that contains the union. */
private fun JsonObject.canBeObject(): Boolean {
    val type = this[TYPE_KEY]
    return type == null || type == JsonPrimitive(OBJECT_TYPE) || (type is JsonArray && JsonPrimitive(OBJECT_TYPE) in type)
}
