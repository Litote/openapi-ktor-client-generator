package org.litote.openapi.ktor.client.generator.adapter.parser

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.put
import org.litote.openapi.ktor.client.generator.domain.uniqueIn
import org.litote.openapi.ktor.client.generator.shared.capitalize
import org.litote.openapi.ktor.client.generator.shared.replaceNonIdentifierChars
import org.litote.openapi.ktor.client.generator.shared.snakeToCamelCase

private const val ONE_OF_KEY = "oneOf"
private const val PROPERTIES_KEY = "properties"
private const val ADDITIONAL_PROPERTIES_KEY = "additionalProperties"
private const val REQUIRED_KEY = "required"
private const val TITLE_KEY = "title"
private const val TYPE_KEY = "type"
private const val ENUM_KEY = "enum"
private const val OPERATION_ID_KEY = "operationId"
private const val REQUEST_SUFFIX = "Request"
private const val RESPONSE_SUFFIX = "Response"
private const val NULL_TYPE = "null"
private const val OBJECT_TYPE = "object"

/** The keys of a variant that only restricts the properties declared next to the `oneOf`. */
private val constraintKeys = setOf(REQUIRED_KEY, PROPERTIES_KEY, TYPE_KEY, TITLE_KEY, "description", ADDITIONAL_PROPERTIES_KEY)

/** The names of the variants without title that are not objects. "Value" avoids a class called `String` or `Boolean`. */
private val valueLabels =
    mapOf(
        "array" to "ArrayValue",
        "string" to "StringValue",
        "number" to "NumberValue",
        "integer" to "NumberValue",
        "boolean" to "BooleanValue",
    )

/**
 * Declares the inline variants of the `oneOf` of the component schemas, request bodies and response bodies as component schemas,
 * so that a `oneOf` only contains references:
 *
 * `"Pet": { "oneOf": [{ "title": "cat", ... }, { "type": "string" }] }` -> `PetCat` and `PetStringValue`.
 *
 * A `oneOf` with a variant that has no Kotlin equivalent (null, free-form object, nested composition) does not change.
 */
internal fun declareInlineVariants(jsonContent: String): String {
    val document = Json.parseToJsonElement(jsonContent) as? JsonObject ?: return jsonContent
    return InlineVariantDeclarations(document).document().toString()
}

private class InlineVariantDeclarations(
    private val document: JsonObject,
) {
    private val components = document.objectAt("components")
    private val schemas = components.objectAt("schemas")
    private val usedNames = schemas.keys.toMutableSet()
    private val declaredSchemas = mutableMapOf<String, JsonElement>()

    fun document(): JsonObject {
        val newSchemas = schemas.mapValues { [name, schema] -> declareVariants(schema, name) }
        val newBodies =
            components.objectAt("requestBodies").mapValues { [name, body] -> requestBody(body, "${className(name)}$REQUEST_SUFFIX") }
        val newResponses =
            components
                .objectAt("responses")
                .mapValues { [name, response] -> response(response, "${className(name)}$RESPONSE_SUFFIX") }
        val newPaths = document.objectAt("paths").mapValues { [_, pathItem] -> operations(pathItem) }
        if (declaredSchemas.isEmpty() && newPaths == document["paths"]) return document

        val newComponents =
            components.replacing("requestBodies", newBodies).replacing("responses", newResponses) +
                ("schemas" to JsonObject(newSchemas + declaredSchemas))
        return JsonObject(document.replacing("paths", newPaths) + ("components" to JsonObject(newComponents)))
    }

    /** The operations of a path item, and the ones of its `additionalOperations` (OpenAPI 3.2). */
    private fun operations(element: JsonElement): JsonElement =
        (element as? JsonObject)?.mapObject { [key, value] ->
            when {
                key == ADDITIONAL_OPERATIONS_KEY -> operations(value)
                value is JsonObject && OPERATION_ID_KEY in value -> operation(value)
                else -> value
            }
        } ?: element

    private fun operation(operation: JsonObject): JsonObject {
        val operationId = (operation[OPERATION_ID_KEY] as? JsonPrimitive)?.contentOrNull ?: return operation
        val name = className(operationId)
        return operation.mapObject { [key, value] ->
            when (key) {
                "requestBody" -> requestBody(value, "$name$REQUEST_SUFFIX")
                "responses" -> (value as? JsonObject)?.mapFirst { response(it, "$name$RESPONSE_SUFFIX") } ?: value
                else -> value
            }
        }
    }

    /** Only the schema of the first media type of a request is generated. */
    private fun requestBody(
        body: JsonElement,
        owner: String,
    ): JsonElement =
        body.withContent { content ->
            val [mediaType, value] = content.entries.firstOrNull() ?: return@withContent content
            JsonObject(content + (mediaType to mediaType(value, owner)))
        }

    private fun response(
        response: JsonElement,
        owner: String,
    ): JsonElement = response.withContent { content -> content.mapFirst { mediaType(it, owner) } }

    private fun mediaType(
        mediaType: JsonElement,
        owner: String,
    ): JsonElement {
        val schema = (mediaType as? JsonObject)?.get("schema") ?: return mediaType
        return JsonObject(mediaType + ("schema" to declareVariants(schema, owner)))
    }

    /** Replaces the first value that [transform] changes: only one `oneOf` response is generated for each operation. */
    private fun JsonObject.mapFirst(transform: (JsonElement) -> JsonElement): JsonObject {
        entries.forEach { [key, value] ->
            val newValue = transform(value)
            if (newValue != value) return JsonObject(this + (key to newValue))
        }
        return this
    }

    private fun declareVariants(
        schema: JsonElement,
        owner: String,
    ): JsonElement {
        val variants = (schema as? JsonObject)?.get(ONE_OF_KEY) as? JsonArray ?: return schema
        if (schema.properties().isNotEmpty()) {
            return if (variants.all { it.isConstraintOf(schema) }) JsonObject(schema - ONE_OF_KEY - "discriminator") else schema
        }
        val labels = variants.map { if (it.isReference()) null else (it as? JsonObject)?.variantLabel(variants - it) ?: return schema }
        if (variants.size < 2 || labels.all { it == null } || schema.type().let { it != null && it != OBJECT_TYPE }) return schema
        val references =
            variants.zip(labels) { variant, label ->
                if (label == null) {
                    variant
                } else {
                    val name = "${inlineTypeName(owner)}$label".uniqueIn(usedNames)
                    declaredSchemas[name] = variant
                    buildJsonObject { put(REF_KEY, "$SCHEMAS_REF_PREFIX$name") }
                }
            }
        return JsonObject(schema + (ONE_OF_KEY to JsonArray(references)))
    }

    /** True for a variant such as `{ "required": ["name"] }`, which does not add any property to [parent]. */
    private fun JsonElement.isConstraintOf(parent: JsonObject): Boolean =
        this is JsonObject && constraintKeys.containsAll(keys) && parent.properties().keys.containsAll(properties().keys)

    /**
     * The end of the name of the schema declared for this variant: its title, else the only value of one of its required
     * properties (`"event": { "enum": ["thread.created"] }`), else a required property that [others] do not require, else its
     * type. Null when it is not supported.
     */
    private fun JsonObject.variantLabel(others: List<JsonElement>): String? {
        if (!isVariant()) return null
        val valueLabel = valueLabels[type()]
        val title = (this[TITLE_KEY] as? JsonPrimitive)?.contentOrNull?.toLabel()
        val otherNames = others.flatMap { (it as? JsonObject)?.requiredNames().orEmpty() }.toSet()
        return title
            ?: valueLabel
            ?: constantValue()?.toLabel()
            ?: requiredNames().firstOrNull { it !in otherNames }?.toLabel()
            ?: "Object"
    }

    private fun JsonObject.constantValue(): String? {
        val required = requiredNames()
        return properties()
            .filterKeys { it in required }
            .values
            .firstNotNullOfOrNull { property ->
                val schema = property as? JsonObject
                val value = schema?.get("const") ?: (schema?.get(ENUM_KEY) as? JsonArray)?.singleOrNull()
                (value as? JsonPrimitive)?.takeIf { it.isString }?.content
            }
    }

    private fun JsonObject.requiredNames(): List<String> =
        (this[REQUIRED_KEY] as? JsonArray).orEmpty().mapNotNull { (it as? JsonPrimitive)?.contentOrNull }

    private fun String.toLabel(): String? =
        replaceNonIdentifierChars(" ").split(' ').joinToString("") { it.snakeToCamelCase().capitalize() }.ifEmpty { null }

    private fun JsonElement.isReference(): Boolean = this is JsonObject && REF_KEY in this

    private fun className(name: String): String = name.toKotlinName().snakeToCamelCase().capitalize()

    private fun JsonElement.withContent(transform: (JsonObject) -> JsonObject): JsonElement {
        val content = (this as? JsonObject)?.get("content") as? JsonObject ?: return this
        return JsonObject(this + ("content" to transform(content)))
    }

    private fun JsonObject.replacing(
        key: String,
        value: Map<String, JsonElement>,
    ): JsonObject = if (key in this) JsonObject(this + (key to JsonObject(value))) else this

    private fun JsonObject.mapObject(transform: (Map.Entry<String, JsonElement>) -> JsonElement): JsonObject =
        JsonObject(mapValues(transform))
}

/** Whether this schema can be a variant of a sealed interface: an object that declares its content, or a value with a single type. */
internal fun JsonObject.isVariant(): Boolean =
    (this["nullable"] as? JsonPrimitive)?.booleanOrNull != true &&
        ONE_OF_KEY !in this &&
        "anyOf" !in this &&
        (type() in valueLabels || isDeclaredObject())

/** The kind of JSON value of this variant, the same for an integer and a number. Null for an object. */
internal fun JsonObject.variantKind(): String? = type()?.takeIf { it in valueLabels }?.let { if (it == "integer") "number" else it }

/** The kind of the JSON values of this schema, the same for an integer and a number. Null when it is not known. */
internal fun JsonObject.jsonKind(): String? =
    when (val type = (this[TYPE_KEY] as? JsonArray)?.singleValueType() ?: type()) {
        "integer" -> "number"
        NULL_TYPE -> null
        else -> type
    }

/** The type other than null, `["array", "null"]` -> `array`. */
private fun JsonArray.singleValueType(): String? = mapNotNull { (it as? JsonPrimitive)?.contentOrNull }.singleOrNull { it != NULL_TYPE }

private fun JsonObject.isDeclaredObject(): Boolean {
    val type = type()
    if (type != null && type != OBJECT_TYPE) return false
    val isClosed = type != null && (this[ADDITIONAL_PROPERTIES_KEY] as? JsonPrimitive)?.booleanOrNull == false
    return properties().isNotEmpty() || "allOf" in this || isClosed
}

/** The type of this schema, `null` for several ones. */
private fun JsonObject.type(): String? =
    when (val type = this[TYPE_KEY]) {
        is JsonPrimitive -> type.contentOrNull
        is JsonArray -> (type.singleOrNull() as? JsonPrimitive)?.contentOrNull ?: NULL_TYPE
        else -> null
    }

private fun JsonObject.properties(): JsonObject = objectAt(PROPERTIES_KEY)

internal fun JsonObject.objectAt(key: String): JsonObject = this[key] as? JsonObject ?: JsonObject(emptyMap())
