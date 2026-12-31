package org.litote.openapi.ktor.client.generator.conformance

import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlin.reflect.KClass
import kotlin.reflect.KParameter

internal const val MAX_VARIANTS = 30
internal val formTypes = setOf("application/x-www-form-urlencoded", "multipart/form-data")

/** OpenAPI ignores the header parameters with these names. */
internal val ignoredHeaders = setOf("accept", "content-type", "authorization")
internal val yamlTypes = setOf("application/yaml", "application/x-yaml")
internal val sequenceTypes = setOf("application/x-ndjson", "application/jsonl", "application/json-seq")

internal fun String.isStructured(): Boolean = this == "*/*" || this in yamlTypes || this in sequenceTypes || endsWith("json")

internal fun KParameter.enumConstants(): Array<out Any>? =
    (type.classifier as? KClass<*>)?.takeIf { name == "requestContentType" }?.java?.enumConstants

/** The sample values to call a [function] with, checked with the specification of the [operation]. */
internal class SampleArguments(
    private val document: SpecDocument,
    private val validator: SchemaValidator,
    private val clients: GeneratedClients,
    private val operation: SpecOperation,
    private val function: GeneratedFunction,
    private val samples: SampleValues,
    private val isRequiredOnly: Boolean,
) {
    /** The parameters and samples that do not follow the specification. */
    val problems = mutableListOf<String>()

    /** The values of the parameters given to the function. */
    val values: Map<SpecParameter, JsonElement> field = mutableMapOf()

    /** The value of the body given to the function. */
    var body: JsonElement? = null
        private set

    /** The arguments of the function, [block] included when it takes one. */
    fun create(block: suspend (Any?) -> Unit): Map<KParameter, Any?> {
        val arguments = mutableMapOf<KParameter, Any?>()
        val remaining = function.parameters.associateBy { it.name.orEmpty().normalized() }.toMutableMap()
        remaining.remove("block")?.let { arguments[it] = block }
        remaining.remove("requestcontenttype")?.let { parameter ->
            val constants = parameter.enumConstants().orEmpty()
            arguments[parameter] = constants[samples.index % constants.size]
        }
        addBody(remaining, arguments)
        val names = mutableSetOf<String>()
        operation.parameters.filter { it.isGenerated }.forEach { parameter ->
            val name = parameter.name.normalized()
            // The parameters after the first one with a name have a suffix: their location, and a number if this name is used too.
            val candidates =
                if (names.add(name)) {
                    listOf(name, "${name}parameter")
                } else {
                    listOf("$name${parameter.location}2", "$name${parameter.location}")
                }
            val target = candidates.firstNotNullOfOrNull { remaining.remove(it) }
            if (target == null) {
                if (parameter.location != "header" || parameter.name.lowercase() !in ignoredHeaders) {
                    problems += "Parameter not generated: ${parameter.name} in ${parameter.location}"
                }
            } else if (parameter.isRequired || !isRequiredOnly) {
                addParameter(parameter, target, arguments)
            }
        }
        remaining.keys.forEach { problems += "Unknown parameter generated: $it" }
        return arguments
    }

    private fun addParameter(
        parameter: SpecParameter,
        target: KParameter,
        arguments: MutableMap<KParameter, Any?>,
    ) {
        // A header holds only ASCII characters, and a comma separates the items of a list.
        val value =
            if (parameter.location ==
                "header"
            ) {
                samples.create(parameter.schema) { "s$it x" }?.withoutNullItems()
            } else {
                samples.create(parameter.schema)?.withoutNullItems()
            }
        if (value == null) return
        problems += validator.validate(parameter.schema ?: EMPTY_OBJECT, value).map { "Invalid sample of ${parameter.name}: $it" }
        values[parameter] = value
        arguments[target] = clients.decode(target.type, value)
    }

    private fun addBody(
        remaining: MutableMap<String, KParameter>,
        arguments: MutableMap<KParameter, Any?>,
    ) {
        val form = remaining["form"]?.takeIf { operation.bodies.keys.any { it in formTypes } }
        val target = form ?: remaining["request"]?.takeIf { operation.bodies.isNotEmpty() }
        if (target == null) {
            if (operation.bodies.any { [type, content] ->
                    if (type in formTypes) hasFields(content) else isDescribed(type, content)
                }
            ) {
                problems += "Body not generated: ${operation.bodies.keys}"
            }
            return
        }
        remaining.remove(target.name)
        if (isRequiredOnly && !operation.isBodyRequired && target.isOptional) return
        val candidates = operation.bodies.filterKeys { (it in formTypes) == (form != null) }
        val [mediaType, content] = candidates.entries.firstOrNull { it.key.isStructured() } ?: candidates.entries.first()
        if (form == null && !mediaType.isStructured()) {
            body = JsonPrimitive(FILE_CONTENT)
            arguments[target] = if (target.type.classifier == String::class) FILE_CONTENT else FILE_CONTENT.encodeToByteArray()
            return
        }
        val schema = content["schema"] ?: content["itemSchema"] ?: EMPTY_OBJECT
        val isSequence = mediaType in sequenceTypes && document.resolve(schema).text("type") != "array"
        val value = if (form == null) samples.create(schema) else formValue(schema)
        if (value == null) return
        problems += validator.validate(schema, value).map { "Invalid sample of the body: $it" }
        body = if (isSequence) JsonArray(listOf(value)) else value
        arguments[target] =
            if (form == null) {
                clients.decode(target.type, body ?: value)
            } else {
                clients.decodeForm(target.type, value.asObject().mapKeys { it.key.normalized() })
            }
    }

    /** A JSON body needs a schema, unlike the raw ones. */
    private fun isDescribed(
        mediaType: String,
        content: JsonObject,
    ): Boolean = "schema" in content || "itemSchema" in content || !mediaType.isStructured()

    /** A form that declares no field is not generated. */
    private fun hasFields(form: JsonObject): Boolean = document.resolve(form["schema"])["properties"].asObject().isNotEmpty()

    /** A sample of a form, whose files all have the same content. */
    private fun formValue(schema: JsonElement): JsonElement? {
        val properties = document.resolve(schema)["properties"].asObject()
        return samples.create(schema)?.let { value ->
            JsonObject(
                value.asObject().mapValues { [name, field] ->
                    val property = document.resolve(properties[name])
                    when {
                        property.isFile() -> JsonPrimitive(FILE_CONTENT)
                        document.resolve(property["items"]).isFile() -> JsonArray(field.asList().map { JsonPrimitive(FILE_CONTENT) })
                        else -> field.withoutNullItems()
                    }
                },
            )
        }
    }

    private fun JsonObject.isFile(): Boolean = text("type") == "string" && text("format") == "binary"
}

/** Null has no representation in the arrays of the parameters and of the forms. */
private fun JsonElement.withoutNullItems(): JsonElement = if (this is JsonArray) JsonArray(filter { it != JsonNull }) else this
