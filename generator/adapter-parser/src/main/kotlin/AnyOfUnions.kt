package org.litote.openapi.ktor.client.generator.adapter.parser

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.contentOrNull
import org.litote.openapi.ktor.client.generator.domain.uniqueIn

private const val ANY_OF = "anyOf"
private const val ONE_OF = "oneOf"
private const val ALL_OF = "allOf"
private const val PROPERTIES = "properties"
private const val ITEMS = "items"
private const val ADDITIONAL_PROPERTIES = "additionalProperties"
private const val NULLABLE = "nullable"
private const val SCHEMA = "schema"
private const val TYPE = "type"
private const val DISCRIMINATOR = "discriminator"
private const val PATH_SEPARATOR = "/"

/** The keys of a union: they move to the new component schema. */
private val unionKeys = setOf(ANY_OF, DISCRIMINATOR)
private val compositionKeys = setOf(ALL_OF, ONE_OF, ANY_OF)

/** The keys that change the type of a schema: an `anyOf` declared next to one of them is not the whole type. */
private val otherTypeKeys = setOf(PROPERTIES, ITEMS, ADDITIONAL_PROPERTIES, ALL_OF, ONE_OF, "enum", "const", "not", REF_KEY)
private val untypedMediaTypes = setOf("application/x-www-form-urlencoded", "multipart/form-data", "text/event-stream")
private val nullVariant = JsonObject(mapOf(TYPE to JsonPrimitive("null")))

/**
 * Replaces the `anyOf` of the component schemas and of the bodies by a `oneOf`, generated as a sealed interface:
 * - the one of a component schema becomes a `oneOf`;
 * - another one becomes a reference to a new component schema, named after its position:
 *   `"Charge": { "properties": { "customer": { "anyOf": [...] } } }` -> `ChargeCustomer`.
 *
 * An `anyOf` whose variants cannot be told apart does not change.
 */
internal fun declareAnyOfUnions(jsonContent: String): String {
    val document = Json.parseToJsonElement(jsonContent) as? JsonObject ?: return jsonContent
    return AnyOfUnionDeclarations(document).document().toString()
}

private class AnyOfUnionDeclarations(
    private val document: JsonObject,
) {
    private val components = document.objectAt("components")
    private val schemas = components.objectAt("schemas")
    private val usedNames = schemas.keys.toMutableSet()
    private val declaredSchemas = linkedMapOf<String, JsonElement>()

    private val sealedUnions = SealedUnions(schemas)

    /** The name of the schema declared for each union, by wanted name: a property declared again by a subtype keeps its type. */
    private val declaredNames = mutableMapOf<Pair<String, JsonElement>, String>()

    fun document(): JsonObject {
        val newSchemas = schemas.mapValues { [name, schema] -> componentSchema(schema, name) }
        val newComponents =
            JsonObject(
                components.mapValues { [key, value] ->
                    when (key) {
                        "requestBodies" -> value.mapBodies("RequestBody")
                        "responses" -> value.mapBodies("ResponseBody")
                        else -> value
                    }
                },
            )
        val newPaths =
            document.objectAt("paths").mapValues { [path, item] -> (item as? JsonObject)?.let { pathItem(it, path) } ?: item }
        if (declaredSchemas.isEmpty() && newSchemas == schemas) return document
        return JsonObject(
            document + ("paths" to JsonObject(newPaths)) +
                ("components" to JsonObject(newComponents + ("schemas" to JsonObject(newSchemas + declaredSchemas)))),
        )
    }

    private fun JsonElement.mapBodies(suffix: String): JsonElement =
        (this as? JsonObject)?.let { bodies -> JsonObject(bodies.mapValues { [name, body] -> body(body, "${className(name)}$suffix") }) }
            ?: this

    /** The operations of a path item, and the ones of its `additionalOperations` (OpenAPI 3.2). */
    private fun pathItem(
        item: JsonObject,
        path: String,
    ): JsonObject =
        JsonObject(
            item.mapValues { [key, value] ->
                when {
                    value !is JsonObject -> value
                    key == "additionalOperations" -> pathItem(value, path)
                    "responses" in value || "requestBody" in value -> operation(value, "${key}_$path")
                    else -> value
                }
            },
        )

    private fun operation(
        operation: JsonObject,
        defaultName: String,
    ): JsonObject {
        val name = className((operation["operationId"] as? JsonPrimitive)?.contentOrNull ?: defaultName)
        return JsonObject(
            operation.mapValues { [key, value] ->
                when {
                    key == "requestBody" -> body(value, "${name}RequestBody")
                    key == "responses" && value is JsonObject -> JsonObject(value.mapValues { body(it.value, "${name}ResponseBody") })
                    else -> value
                }
            },
        )
    }

    private fun body(
        body: JsonElement,
        owner: String,
    ): JsonElement {
        val content = (body as? JsonObject)?.get("content") as? JsonObject ?: return body
        val newContent =
            content.mapValues { [mediaType, value] ->
                val schema = (value as? JsonObject)?.get(SCHEMA)
                if (schema == null || mediaType.substringBefore(';').trim().lowercase() in untypedMediaTypes) {
                    value
                } else {
                    JsonObject(value + (SCHEMA to schema(schema, owner)))
                }
            }
        return JsonObject(body + ("content" to JsonObject(newContent)))
    }

    private fun componentSchema(
        element: JsonElement,
        name: String,
    ): JsonElement {
        val schema = nestedSchemas(element, name) as? JsonObject ?: return element
        return when {
            !sealedUnions.isSealedUnion(element) -> schema
            schema.acceptsNull() -> schema.toReference("${inlineTypeName(name)}Value")
            else -> schema.toOneOf()
        }
    }

    /** Replaces the `anyOf` of [element], a schema that is not a component, by a reference to a new component schema. */
    private fun schema(
        element: JsonElement,
        owner: String,
    ): JsonElement {
        val schema = nestedSchemas(element, owner) as? JsonObject ?: return element
        return if (sealedUnions.isSealedUnion(element)) schema.toReference(inlineTypeName(owner)) else schema
    }

    private fun nestedSchemas(
        element: JsonElement,
        owner: String,
    ): JsonElement {
        val schema = element as? JsonObject ?: return element
        return JsonObject(
            schema.mapValues { [key, value] ->
                when {
                    key == PROPERTIES && value is JsonObject -> {
                        JsonObject(value.mapValues { [name, property] -> schema(property, propertyOwner(owner, name, property)) })
                    }

                    key == ITEMS || key == ADDITIONAL_PROPERTIES -> {
                        schema(value, owner)
                    }

                    key in compositionKeys && value is JsonArray -> {
                        JsonArray(value.map { nestedSchemas(it, owner) })
                    }

                    else -> {
                        value
                    }
                }
            },
        )
    }

    /** `ChargeCustomer` for the property `customer` of `Charge`, or of a schema that has it from `Charge` with `allOf`. */
    private fun propertyOwner(
        owner: String,
        name: String,
        property: JsonElement,
    ): String {
        val union = (property as? JsonObject)?.get(ANY_OF)
        val declaringOwner = if (union == null) owner else inheritedOwner(owner, name, union) ?: owner
        return "${inlineTypeName(declaringOwner)}${inlineTypeName(name)}"
    }

    /** The component schema, among the ones in the `allOf` of [owner], that declares the property with the same [union]. */
    private fun inheritedOwner(
        owner: String,
        propertyName: String,
        union: JsonElement,
        visited: Set<String> = emptySet(),
    ): String? {
        val parts = (schemas[owner] as? JsonObject)?.get(ALL_OF) as? JsonArray
        if (parts == null || owner in visited) return null
        return parts.mapNotNull { it.referencedSchemaName() }.firstNotNullOfOrNull { parent ->
            inheritedOwner(parent, propertyName, union, visited + owner)
                ?: parent.takeIf { (schemas[it] as? JsonObject)?.declaresUnion(propertyName, union) == true }
        }
    }

    private fun JsonObject.declaresUnion(
        propertyName: String,
        union: JsonElement,
    ): Boolean =
        (objectAt(PROPERTIES)[propertyName] as? JsonObject)?.get(ANY_OF) == union ||
            (this[ALL_OF] as? JsonArray).orEmpty().any { it is JsonObject && it.declaresUnion(propertyName, union) }

    /** This schema, whose `anyOf` is a reference to the component schema [name] declared for it. */
    private fun JsonObject.toReference(name: String): JsonObject {
        val union = JsonObject(filterKeys { it in unionKeys }).toOneOf()
        val uniqueName = declaredNames.getOrPut(name to union) { name.uniqueIn(usedNames).also { declaredSchemas[it] = union } }
        val reference = JsonObject(mapOf(REF_KEY to JsonPrimitive("$SCHEMAS_REF_PREFIX$uniqueName")))
        val variants = listOfNotNull(reference, nullVariant.takeIf { acceptsNull() })
        return JsonObject(this - unionKeys - NULLABLE - TYPE + (ANY_OF to JsonArray(variants)))
    }

    private fun JsonObject.toOneOf(): JsonObject = JsonObject(this - ANY_OF - TYPE + (ONE_OF to JsonArray(valueVariants())))

    private fun className(name: String): String = inlineTypeName(name.toKotlinName().replace(PATH_SEPARATOR, "_"))
}

/** Finds the unions whose variants can be told apart. */
private class SealedUnions(
    private val schemas: JsonObject,
) {
    /**
     * True for an `anyOf` of at least two variants other than null, with at most one variant for each kind of JSON value other
     * than an object, and whose objects have distinctive properties. A discriminator is always enough for the objects.
     */
    fun isSealedUnion(element: JsonElement): Boolean {
        if (element !is JsonObject || element.keys.any { it in otherTypeKeys } || element.valueVariants().size < 2) return false
        val variants = variants(element, emptySet()) ?: return false
        val valueKinds = variants.mapNotNull { it.variantKind() }
        val objects = variants.filter { it.variantKind() == null }.map { ObjectVariant(properties(it), required(it)) }
        return valueKinds.size == valueKinds.toSet().size &&
            (DISCRIMINATOR in element || objects.indices.all { i -> objects.drop(i + 1).none { it.isLike(objects[i]) } })
    }

    /** The variants of this schema, or the schema itself. Null when one of them has no Kotlin equivalent. */
    private fun variants(
        element: JsonElement,
        visited: Set<String>,
    ): List<JsonObject>? {
        val schema = element as? JsonObject ?: return null
        val name = schema.referencedSchemaName()
        val union = schema[ONE_OF] as? JsonArray ?: schema.valueVariants().takeIf { ANY_OF in schema }
        return when {
            name != null -> schemas[name]?.takeIf { name !in visited }?.let { variants(it, visited + name) }
            union != null -> unionVariants(schema, union, visited)
            schema.isVariant() -> listOf(schema)
            else -> null
        }
    }

    private fun unionVariants(
        schema: JsonObject,
        union: List<JsonElement>,
        visited: Set<String>,
    ): List<JsonObject>? {
        if (union.size < 2 || schema.keys.any { it in otherTypeKeys && it != ONE_OF }) return null
        val variants = union.map { variants(it, visited) }
        return if (null in variants) null else variants.filterNotNull().flatten()
    }

    /** The properties of an object, with the ones of its `allOf`, by name. */
    private fun properties(
        schema: JsonObject,
        visited: Set<String> = emptySet(),
    ): Map<String, PropertyShape> =
        parts(schema, visited).fold(emptyMap<String, PropertyShape>()) { properties, [part, names] ->
            properties + properties(part, names)
        } + schema.objectAt(PROPERTIES).mapValues { shape(it.value) }

    private fun required(
        schema: JsonObject,
        visited: Set<String> = emptySet(),
    ): Set<String> =
        parts(schema, visited).flatMap { [part, names] -> required(part, names) }.toSet() +
            (schema["required"] as? JsonArray).orEmpty().mapNotNull { (it as? JsonPrimitive)?.contentOrNull }

    /** The schemas of the `allOf`, with the names of the schemas already followed. */
    private fun parts(
        schema: JsonObject,
        visited: Set<String>,
    ): List<Pair<JsonObject, Set<String>>> =
        (schema[ALL_OF] as? JsonArray).orEmpty().mapNotNull { part ->
            val name = part.referencedSchemaName()
            val target = if (name == null) part else schemas[name].takeIf { name !in visited }
            (target as? JsonObject)?.let { it to visited + setOfNotNull(name) }
        }

    private fun shape(property: JsonElement): PropertyShape {
        val schema = resolve(property)
        val values = schema["const"]?.let(::listOf) ?: (schema["enum"] as? JsonArray).orEmpty()
        return PropertyShape(schema.simpleKind(), resolve(schema[ITEMS]).simpleKind(), values.singleOrNull())
    }

    private fun resolve(element: JsonElement?): JsonObject {
        val visited = mutableSetOf<String>()
        var schema = element
        while (true) {
            val name = schema?.referencedSchemaName()?.takeIf(visited::add) ?: break
            schema = schemas[name]
        }
        return schema as? JsonObject ?: JsonObject(emptyMap())
    }

    private fun JsonObject.simpleKind(): String? = if (ONE_OF in this || ANY_OF in this) null else jsonKind()
}

/** What tells a property apart from the one of another schema with the same name. */
private data class PropertyShape(
    val kind: String?,
    val itemKind: String?,
    val constant: JsonElement?,
)

private class ObjectVariant(
    private val properties: Map<String, PropertyShape>,
    private val required: Set<String>,
) {
    /** Whether nothing tells the two objects apart: same names of properties, same kinds, and no different required constant. */
    fun isLike(other: ObjectVariant): Boolean =
        properties.keys == other.properties.keys &&
            properties.none { [name, shape] ->
                val otherShape = other.properties.getValue(name)
                shape.kind.differsFrom(otherShape.kind) ||
                    shape.itemKind.differsFrom(otherShape.itemKind) ||
                    (name in required && name in other.required && shape.constant.differsFrom(otherShape.constant))
            }

    private fun Any?.differsFrom(other: Any?): Boolean = this != null && other != null && this != other
}

private fun JsonObject.valueVariants(): List<JsonElement> = (this[ANY_OF] as? JsonArray).orEmpty().filter { it != nullVariant }

private fun JsonObject.acceptsNull(): Boolean =
    nullVariant in (this[ANY_OF] as? JsonArray).orEmpty() || (this[NULLABLE] as? JsonPrimitive)?.booleanOrNull == true

private fun JsonElement.referencedSchemaName(): String? =
    ((this as? JsonObject)?.get(REF_KEY) as? JsonPrimitive)?.contentOrNull?.substringAfter(SCHEMAS_REF_PREFIX, "")?.ifEmpty { null }
