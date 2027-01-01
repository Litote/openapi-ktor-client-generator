package org.litote.openapi.ktor.client.generator.adapter.parser

import com.squareup.kotlinpoet.ClassName
import com.squareup.kotlinpoet.CodeBlock
import com.squareup.kotlinpoet.TypeName
import com.squareup.kotlinpoet.asClassName
import community.flock.kotlinx.openapi.bindings.Schema
import community.flock.kotlinx.openapi.bindings.SchemaOrReference
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.doubleOrNull
import kotlinx.serialization.json.floatOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.longOrNull
import org.litote.openapi.ktor.client.generator.domain.enumFieldNames
import org.litote.openapi.ktor.client.generator.shared.capitalize
import org.litote.openapi.ktor.client.generator.shared.sanitizeToIdentifier
import org.litote.openapi.ktor.client.generator.shared.snakeToCamelCase

private const val NULL_LITERAL = "null"
private val nameRegex = "[^A-Za-z0-9]+".toRegex()

/**
 * The characters that a name cannot contain on all the platforms, even between backticks: the JVM refuses a few ones (`.`, `/`…), and
 * Android all the ASCII ones that are not letters, digits, `_`, `$` or `-` (a space is only accepted since Android 11).
 */
private val illegalKotlinNameChars = """[\x00-\x7F&&[^A-Za-z0-9_$\-]]+""".toRegex()

/**
 * This name without the characters that are not accepted on all the platforms, in camel case: `orgs/update` -> `orgsUpdate`. The
 * other characters are kept (`simple-user`).
 */
internal fun String.toKotlinName(): String {
    val parts = split(illegalKotlinNameChars).filter { it.isNotEmpty() }
    return parts.firstOrNull().orEmpty() + parts.drop(1).joinToString("") { it.capitalize() }
}

internal fun constName(name: String): String = name.replace(nameRegex, "_").trim('_').uppercase()

/** Name of the class generated for the inline enum called [name] in the specification. */
internal fun inlineTypeName(name: String): String = name.sanitizeToIdentifier().snakeToCamelCase().capitalize()

internal fun parameterTypeBaseName(name: String): String = name.replace(nameRegex, "_")

internal fun parameterVariableName(name: String): String {
    val normalized = parameterTypeBaseName(name)
    return normalized.snakeToCamelCase().replaceFirstChar { it.lowercase() }
}

/** The string values of the `enum` of this schema. */
internal val Schema.enumValues: List<String> get() = enum.orEmpty().mapNotNull { it.contentOrNull }

/** The constant of this [value] of an enum, null when the enum does not have it. */
private fun enumConstantName(
    value: String,
    enumValues: List<String>,
): String? = enumFieldNames(enumValues)[value]

internal fun parameterDefaultLiteral(
    schemaOrReference: SchemaOrReference?,
    typeName: TypeName,
): CodeBlock? {
    val schema = schemaOrReference as? Schema ?: return null
    val defaultValue = schema.default as? JsonPrimitive ?: return null
    return when {
        typeName is ClassName && typeName.isInlineEnum() -> {
            enumConstantName(defaultValue.content, schema.enumValues)?.let { CodeBlock.of("%L.%N", typeName.simpleName, it) }
        }

        typeName.isString() -> {
            defaultValue.contentOrNull?.let { CodeBlock.of("%S", it) }
        }

        typeName.isBoolean() -> {
            defaultValue.booleanOrNull?.let { CodeBlock.of("%L", it) }
        }

        typeName.isLong() -> {
            defaultValue.longOrNull?.let { CodeBlock.of("%L", it) }
        }

        typeName.isDouble() -> {
            defaultValue.doubleOrNull?.let { CodeBlock.of("%L", it) }
        }

        typeName.isFloat() -> {
            defaultValue.floatOrNull?.let { CodeBlock.of("%LF", it) }
        }

        typeName.isInt() -> {
            defaultValue.intOrNull?.let { CodeBlock.of("%L", it) }
        }

        else -> {
            null
        }
    }
}

/**
 * Default value of a model property, as stored in `ModelPropertySpec.schemaDefaultValue`: a Kotlin literal for numbers and
 * booleans (e.g. `default: 25` on a `number` property becomes `25.0`), the raw text for strings, the name of the constant
 * for enums and the JSON text for untyped properties.
 * Null when the default is not a value of the type: it would otherwise be rendered as code.
 */
internal fun propertyDefaultLiteral(
    defaultValue: JsonPrimitive,
    typeName: TypeName,
    enumValues: List<String> = emptyList(),
): String? =
    when {
        defaultValue is JsonNull -> NULL_LITERAL.takeIf { typeName.isNullable }
        typeName.isInlineEnum() -> enumConstantName(defaultValue.content, enumValues)
        typeName.copy(nullable = false) == JsonElement::class.asClassName() -> defaultValue.toString()
        typeName.isString() -> defaultValue.content.takeIf { it != NULL_LITERAL }
        defaultValue.isString -> null
        typeName.isBoolean() -> defaultValue.booleanOrNull?.toString()
        typeName.isInt() -> defaultValue.intOrNull?.toString()
        typeName.isLong() -> defaultValue.longOrNull?.toString()
        typeName.isDouble() -> defaultValue.doubleOrNull?.toString()
        typeName.isFloat() -> defaultValue.floatOrNull?.let { "${it}F" }
        else -> null
    }

/** True for the class of an inline enum, the only inline class with a default value. */
private fun TypeName.isInlineEnum(): Boolean = this is ClassName && packageName.isEmpty()
