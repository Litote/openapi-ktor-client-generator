package org.litote.openapi.ktor.client.generator.conformance

import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import org.sjf4j.Sjf4j
import org.sjf4j.schema.JsonSchema
import org.sjf4j.schema.SchemaRegistry

private const val DIALECT = "https://json-schema.org/draft/2020-12/schema"
private const val DOCUMENT_ID = "https://openapi.test/document"

/** The keys whose values are not schemas. */
private val valueKeys = setOf("example", "examples", "default", "enum", "const")
private val schemaMapKeys = setOf("properties", "patternProperties", "\$defs")
private val exclusiveLimits = mapOf("exclusiveMinimum" to "minimum", "exclusiveMaximum" to "maximum")

/** Validates JSON values with the schemas of a [document]. The only class that uses the JSON Schema library. */
internal class SchemaValidator(
    private val document: SpecDocument,
    isResponse: Boolean = false,
) {
    private val neverSent = if (isResponse) "writeOnly" else "readOnly"
    private val registry =
        SchemaRegistry().apply {
            val schemas =
                JsonObject(
                    document.root["components"]
                        .asObject()["schemas"]
                        .asObject()
                        .mapValues { [_, it] -> convert(it) },
                )
            index(schema(mapOf("\$id" to JsonPrimitive(DOCUMENT_ID), "components" to JsonObject(mapOf("schemas" to schemas)))))
        }

    /** The errors of a [value], empty when it is valid. */
    fun validate(
        schema: JsonElement,
        value: JsonElement,
    ): List<String> {
        val converted = convert(schema)
        val result = schema(converted.asObject()).formulate(registry).validate(Sjf4j.global().fromJson(value.toString()), false, false)
        return result.errors
            .orEmpty()
            .map { it.toString() }
    }

    private fun schema(content: Map<String, JsonElement>): JsonSchema =
        JsonSchema.fromJson(JsonObject(mapOf("\$schema" to JsonPrimitive(DIALECT)) + content).toString())

    /**
     * Converts a schema to JSON Schema 2020-12: OpenAPI 3.0 uses its own dialect. A `oneOf` becomes an `anyOf`, since the sample
     * values can match several variants.
     */
    private fun convert(element: JsonElement): JsonElement =
        when (element) {
            is JsonArray -> JsonArray(element.map(::convert))
            is JsonObject -> convertSchema(element)
            else -> element
        }

    private fun convertSchema(schema: JsonObject): JsonObject {
        val pathReference = schema.text(REF)?.takeIf { it.startsWith("#/paths/") }
        if (pathReference != null) return convertSchema(document.target(pathReference))
        val reference = schema.text(REF)?.let { REF to JsonPrimitive("$DOCUMENT_ID$it") }
        if (reference != null && document.isOpenApi30) return JsonObject(mapOf(reference))
        val properties = schema["properties"].asObject()
        val content =
            schema.filterNot { [key, value] -> isIgnored(key, value) }.mapValues { [key, value] ->
                when (key) {
                    in valueKeys -> value
                    in schemaMapKeys -> JsonObject(value.asObject().mapValues { [_, it] -> convert(it) })
                    "required" -> JsonArray(value.asList().filterNot { properties[(it as JsonPrimitive).content].isNeverSent() })
                    else -> convert(value)
                }
            } + listOfNotNull(reference)
        val relaxed = content.mapKeys { [key, _] -> if (key == "oneOf" && "anyOf" !in content) "anyOf" else key }
        return if (document.isOpenApi30) convertOpenApi30(relaxed) else JsonObject(relaxed)
    }

    /** The sample values do not follow the regular expressions. An empty enum, which is not valid, accepts any value. */
    private fun isIgnored(
        key: String,
        value: JsonElement,
    ): Boolean = key == "pattern" || (key == "enum" && value.asList().isEmpty())

    private fun JsonElement?.isNeverSent(): Boolean =
        asObject().flag("deprecated") == true || document.resolve(this).flag(neverSent) == true

    private fun convertOpenApi30(schema: Map<String, JsonElement>): JsonObject {
        val content = (schema - "nullable").toMutableMap()
        exclusiveLimits.forEach { [exclusive, limit] ->
            val isExclusive = (content[exclusive] as? JsonPrimitive)?.booleanOrNull ?: return@forEach
            content.remove(exclusive)
            if (isExclusive) content.remove(limit)?.let { content[exclusive] = it }
        }
        val type = content["type"]
        return when {
            schema["nullable"] != JsonPrimitive(true) || content.isEmpty() -> {
                JsonObject(content)
            }

            type == null -> {
                JsonObject(mapOf("anyOf" to JsonArray(listOf(JsonObject(content), JsonObject(mapOf("type" to JsonPrimitive("null")))))))
            }

            else -> {
                val enum = content["enum"]?.let { mapOf("enum" to JsonArray((it.asList() + JsonNull).distinct())) }.orEmpty()
                JsonObject(content + ("type" to JsonArray(listOf(type, JsonPrimitive("null")))) + enum)
            }
        }
    }
}
