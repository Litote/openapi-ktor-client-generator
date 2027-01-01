package org.litote.openapi.ktor.client.generator.conformance

import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.doubleOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.longOrNull
import kotlinx.serialization.json.put
import java.util.UUID

private const val REQUEST_DEPTH = 4

/** The responses have more nested objects than the requests. */
private const val RESPONSE_DEPTH = 3
private val unionKeys = listOf("oneOf", "anyOf")
private val typeKeys = setOf("type", "properties", "additionalProperties", "items", "enum", "const", "allOf", "oneOf", "anyOf", REF)

/**
 * Creates JSON values from the schemas of a [document].
 *
 * @property index the index of the variant of the unions and of the value of the enums
 * @property onlyRequired whether the optional properties are omitted, and the nullable ones null
 * @property isResponse whether the values are read by the client: `readOnly` properties are present, `writeOnly` ones absent
 */
internal class SampleValues(
    private val document: SpecDocument,
    val index: Int = 0,
    private val onlyRequired: Boolean = false,
    private val isResponse: Boolean = false,
) {
    private var counter = index * 100
    private val maxDepth = if (isResponse) RESPONSE_DEPTH else REQUEST_DEPTH
    private val neverSent = if (isResponse) "writeOnly" else "readOnly"

    /** The number of variants of the largest union or enum met. */
    var variantCount: Int = 1
        private set

    /** Null when the schema has no finite value within the recursion limit. */
    fun create(
        schema: JsonElement?,
        text: (Int) -> String = { "s$it é/&=?+%" },
    ): JsonElement? = create(schema, Context(text))

    fun isNullable(schema: JsonElement?): Boolean = flatten(schema, emptySet())?.isNullable == true

    /** Whether [schema] declares its properties, or the schema of any property. */
    fun hasProperties(schema: JsonElement?): Boolean =
        flatten(schema, emptySet())?.content.orEmpty().let { "properties" in it || "additionalProperties" in it }

    private class Context(
        val text: (Int) -> String,
        val references: Set<String> = emptySet(),
        val depth: Int = 0,
    ) {
        fun visiting(
            references: Set<String>,
            depth: Int = this.depth,
        ) = Context(text, references, depth)
    }

    /** A schema without `$ref`, `allOf` nor union, since they are merged in it, and the references followed to build it. */
    private class FlatSchema(
        val content: JsonObject,
        val references: Set<String>,
        val isNullable: Boolean,
    )

    private fun create(
        schema: JsonElement?,
        context: Context,
    ): JsonElement? {
        val flat = flatten(schema, context.references) ?: return null
        val content = flat.content
        val nested = context.visiting(flat.references)
        val type =
            (content["type"] as? JsonPrimitive)?.content
                ?: content["type"]
                    .asList()
                    .map { (it as JsonPrimitive).content }
                    .filter { it != "null" }
                    .ifEmpty { null }
                    ?.pick()
        return when {
            onlyRequired && flat.isNullable && context.depth > 0 -> JsonNull
            "const" in content -> content["const"]
            onlyRequired && content["default"].let { it != null && it != JsonNull } -> content["default"]
            "enum" in content -> content["enum"].asList().filter { it != JsonNull }.pick()
            type == "null" -> JsonNull
            type == "array" || (type == null && "items" in content) -> array(content, nested)
            type == "boolean" -> JsonPrimitive(content.flag("default") != true)
            type == "integer" -> JsonPrimitive(integer(content))
            type == "number" -> JsonPrimitive(number(content))
            type == "string" -> JsonPrimitive(string(content, context.text))
            type == "object" || "properties" in content || "additionalProperties" in content -> objectValue(content, nested)
            else -> buildJsonObject { put("free", counter++) }
        }
    }

    private fun <T> List<T>.pick(): T {
        variantCount = maxOf(variantCount, size)
        return this[index % size]
    }

    private fun flatten(
        schema: JsonElement?,
        references: Set<String>,
    ): FlatSchema? {
        val declared = schema.asObject()
        declared.text(REF)?.let { reference ->
            if (reference in references) return null
            return flatten(document.target(reference), references + reference)
        }
        var content = declared
        var visited = references
        var isNullable = declared.flag("nullable") == true || declared["type"].asList().any { it == JsonPrimitive("null") }

        val parts = declared["allOf"].asList()
        if (parts.isNotEmpty()) {
            var merged = EMPTY_OBJECT
            parts.forEach { part ->
                val flat = flatten(part, visited) ?: return null
                visited = visited + flat.references
                merged = merged.merge(flat.content)
            }
            content = merged.merge(declared)
        }
        unionKeys.filter { it in declared }.forEach { key ->
            val variants = declared[key].asList().filterNot { it.isNullOnly() }
            val hasNullVariant = variants.size < declared[key].asList().size
            // The type of a schema does not make null valid when no variant accepts it.
            isNullable = hasNullVariant || (isNullable && declared["type"].asList().isEmpty())
            val finite = variants.filter { flatten(it, visited) != null }
            if (finite.isEmpty()) return null
            val chosen = finite.pick()
            val flat = flatten(chosen, visited) ?: return null
            // A variant that only restricts the properties declared next to the union has no type.
            val isConstraint = "properties" in declared && document.resolve(chosen).keys.none { it in typeKeys }
            visited = visited + flat.references
            isNullable = isNullable || flat.isNullable
            content = content.merge(flat.content)
            if (!isConstraint) content = content.withDiscriminator(declared["discriminator"].asObject(), chosen.asObject().text(REF))
        }
        return FlatSchema(JsonObject(content - "allOf" - unionKeys.toSet()), visited, isNullable)
    }

    /** Whether the only value is null: `{ "type": "null" }`, or `{ "enum": [null] }` with OpenAPI 3.0. */
    private fun JsonElement.isNullOnly(): Boolean {
        val schema = document.resolve(this)
        return schema.text("type") == "null" || schema["enum"].asList().let { it.isNotEmpty() && it.all { value -> value == JsonNull } }
    }

    private fun JsonObject.allowedValues(): List<JsonElement> = this["const"]?.let { listOf(it) } ?: this["enum"].asList()

    private fun JsonObject.merge(other: JsonObject): JsonObject {
        val merged = this + other
        val declared = this["properties"].asObject()
        val properties =
            declared +
                other["properties"].asObject().mapValues { [name, property] ->
                    // A property declared twice follows both schemas.
                    val previous = declared[name]
                    if (previous == null || previous == property) {
                        property
                    } else {
                        JsonObject(mapOf("allOf" to JsonArray(listOf(previous, property))))
                    }
                }
        val required = (this["required"].asList() + other["required"].asList()).distinct()
        // A more specific schema can restrict the values, and declare a constant with an enum.
        val values =
            other
                .allowedValues()
                .filter { it in allowedValues() }
                .ifEmpty { other.allowedValues() }
                .ifEmpty { allowedValues() }
        return JsonObject(
            merged - "const" - "enum" +
                listOfNotNull(
                    ("enum" to JsonArray(values)).takeIf { values.isNotEmpty() },
                    ("properties" to JsonObject(properties)).takeIf { properties.isNotEmpty() },
                    ("required" to JsonArray(required)).takeIf { required.isNotEmpty() },
                ),
        )
    }

    private fun JsonObject.withDiscriminator(
        discriminator: JsonObject,
        reference: String?,
    ): JsonObject {
        val property = discriminator.text("propertyName") ?: return this
        val mapped =
            discriminator["mapping"].asObject().entries.firstOrNull { [_, target] ->
                val value = (target as JsonPrimitive).content
                value == reference || "#/components/schemas/$value" == reference
            }
        // The value can come from the mapping of a union that is in this one.
        val declared = flatten(this["properties"].asObject()[property], emptySet())?.content ?: EMPTY_OBJECT
        if (mapped == null && declared.allowedValues().isNotEmpty()) return this
        val value = JsonPrimitive(mapped?.key ?: reference?.substringAfterLast('/') ?: return this)
        return merge(
            buildJsonObject {
                put("properties", buildJsonObject { put(property, buildJsonObject { put("const", value) }) })
                put("required", JsonArray(listOf(JsonPrimitive(property))))
            },
        )
    }

    private fun objectValue(
        schema: JsonObject,
        context: Context,
    ): JsonObject? {
        val required = schema["required"].asList().map { (it as JsonPrimitive).content }
        val properties = schema["properties"].asObject()
        val minimum = (schema["minProperties"] as? JsonPrimitive)?.intOrNull ?: 0
        val added = (properties.keys - required.toSet()).take(maxOf(0, minimum - required.size))
        val nested = context.visiting(context.references, context.depth + 1)
        val values =
            properties.mapNotNull { [name, property] ->
                val isRequired = name in required || name in added
                val resolved = document.resolve(property)
                when {
                    // A reference next to `deprecated` only declares the type: the keyword is ignored, as in OpenAPI 3.0.
                    REF !in property.asObject() && property.asObject().flag("deprecated") == true -> {
                        null
                    }

                    property.asObject().flag(neverSent) == true || resolved.flag(neverSent) == true -> {
                        null
                    }

                    !isRequired && (onlyRequired || context.depth >= maxDepth) -> {
                        null
                    }

                    else -> {
                        val value = create(property, nested) ?: if (isRequired) return null else return@mapNotNull null
                        // An optional property with its default value is not sent in a request, unless it is a constant.
                        val isConstant = "const" in resolved || resolved["enum"].asList().size == 1
                        (name to value).takeIf { isRequired || isResponse || isConstant || value != resolved["default"] }
                    }
                }
            }
        val additional = schema["additionalProperties"]
        val hasFreeProperties =
            additional is JsonObject || additional == JsonPrimitive(true) || (additional == null && properties.isEmpty())
        val free =
            if (hasFreeProperties && !onlyRequired && context.depth < maxDepth) {
                val names = schema["propertyNames"].asObject()["enum"].asList()
                val name = if (names.isEmpty()) "key ${counter++}" else names.pick().asText()
                val nullValues = if (names.isEmpty() && isNullable(additional)) mapOf("null key" to JsonNull) else emptyMap()
                create(additional as? JsonObject, nested)?.let { mapOf(name to it) + nullValues }.orEmpty()
            } else {
                emptyMap()
            }
        return JsonObject(values.toMap() + free)
    }

    private fun array(
        schema: JsonObject,
        context: Context,
    ): JsonArray {
        val minimum = (schema["minItems"] as? JsonPrimitive)?.intOrNull ?: if (onlyRequired) 1 else 2
        val maximum = (schema["maxItems"] as? JsonPrimitive)?.intOrNull ?: Int.MAX_VALUE
        val firstItems = schema["prefixItems"].asList()
        val items =
            List(minOf(minimum, maximum)) {
                create(firstItems.getOrNull(it) ?: schema["items"], context.visiting(context.references, context.depth + 1))
            }
        val values = items.filterNotNull().withNull(schema["items"])
        return JsonArray(if (schema.flag("uniqueItems") == true) values.distinct() else values)
    }

    /** The last of several items is null when their [schema] allows it. */
    private fun List<JsonElement>.withNull(schema: JsonElement?): List<JsonElement> =
        if (size > 1 && isNullable(schema)) dropLast(1) + JsonNull else this

    private fun integer(schema: JsonObject): Long {
        val minimum = (schema["minimum"] as? JsonPrimitive)?.longOrNull
        val maximum = (schema["maximum"] as? JsonPrimitive)?.longOrNull
        val value = (minimum ?: 0) + 1 + counter++
        return if (maximum != null) minOf(value, maximum) else value
    }

    private fun number(schema: JsonObject): Double {
        val minimum = (schema["minimum"] as? JsonPrimitive)?.doubleOrNull
        val maximum = (schema["maximum"] as? JsonPrimitive)?.doubleOrNull
        val value = (minimum ?: 0.0) + counter++ + 0.5
        return if (maximum != null) minOf(value, maximum) else value
    }

    private fun string(
        schema: JsonObject,
        text: (Int) -> String,
    ): String {
        val number = counter++
        val minimum = (schema["minLength"] as? JsonPrimitive)?.intOrNull ?: 0
        val maximum = (schema["maxLength"] as? JsonPrimitive)?.intOrNull ?: Int.MAX_VALUE
        return when (schema.text("format")) {
            "date" -> "2024-01-%02d".format(number % 28 + 1)
            "date-time" -> "2024-01-02T03:04:%02dZ".format(number % 59 + 1)
            "time" -> "03:04:%02dZ".format(number % 59 + 1)
            "uuid" -> UUID(0, number.toLong()).toString()
            "uri", "url" -> "https://example.org/$number?a=b&c=d"
            "email" -> "user$number@example.org"
            "byte" -> "czE="
            else -> text(number).take(maximum).padEnd(minimum, 'x')
        }
    }
}
