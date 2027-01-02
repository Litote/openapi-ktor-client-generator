package org.litote.openapi.ktor.client.generator.adapter.parser

import com.squareup.kotlinpoet.ClassName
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
import org.litote.openapi.ktor.client.generator.domain.DefaultValueSpec
import org.litote.openapi.ktor.client.generator.domain.enumFieldNames
import org.litote.openapi.ktor.client.generator.domain.propertyFieldNames
import org.litote.openapi.ktor.client.generator.shared.capitalize
import org.litote.openapi.ktor.client.generator.shared.replaceNonIdentifierChars
import org.litote.openapi.ktor.client.generator.shared.sanitizeToIdentifier
import org.litote.openapi.ktor.client.generator.shared.snakeToCamelCase
import org.litote.openapi.ktor.client.generator.shared.toUpperSnakeCase

private const val NULL_LITERAL = "null"

/** Kotlin has no literal for this value: `-9223372036854775808` is the opposite of a number that is too large. */
private const val MIN_LONG_LITERAL = "kotlin.Long.MIN_VALUE"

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

internal fun constName(name: String): String =
    name
        .replaceNonIdentifierChars("_")
        .trim('_')
        .uppercase()
        .ifEmpty { symbolName(name).toUpperSnakeCase() }

/** Name of the class generated for the inline enum called [name] in the specification. */
internal fun inlineTypeName(name: String): String =
    name
        .sanitizeToIdentifier()
        .snakeToCamelCase()
        .ifEmpty { symbolName(name) }
        .capitalize()

internal fun parameterTypeBaseName(name: String): String =
    name.replaceNonIdentifierChars("_").let { if (it == "_") symbolName(name) else it }

/** The name of the characters of [name], which has neither letter nor digit: `*` -> `asterisk`. */
private fun symbolName(name: String): String = propertyFieldNames(listOf(name)).getValue(name)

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

/** The default value of a parameter, null when it is not declared or when it is not a value of the type. */
internal fun parameterDefaultValue(
    schemaOrReference: SchemaOrReference?,
    typeName: TypeName,
): DefaultValueSpec? {
    val schema = schemaOrReference as? Schema ?: return null
    val defaultValue = (schema.default as? JsonPrimitive)?.takeUnless { it is JsonNull } ?: return null
    return when {
        typeName is ClassName && typeName.isInlineEnum() -> {
            enumConstantName(defaultValue.content, schema.enumValues)?.let { DefaultValueSpec.EnumDefaultSpec(typeName.simpleName, it) }
        }

        typeName.isString() -> {
            DefaultValueSpec.StringDefaultSpec(defaultValue.content)
        }

        typeName.isBoolean() -> {
            defaultValue.booleanOrNull?.let { DefaultValueSpec.BooleanDefaultSpec(it) }
        }

        typeName.isLong() -> {
            defaultValue.longOrNull?.let { DefaultValueSpec.LongDefaultSpec(it) }
        }

        typeName.isDouble() -> {
            defaultValue.doubleOrNull?.let { DefaultValueSpec.DoubleDefaultSpec(it) }
        }

        typeName.isFloat() -> {
            defaultValue.floatOrNull?.let { DefaultValueSpec.FloatDefaultSpec(it) }
        }

        typeName.isInt() -> {
            defaultValue.intOrNull?.let { DefaultValueSpec.IntDefaultSpec(it) }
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
        typeName.isLong() -> defaultValue.longOrNull?.let { if (it == Long.MIN_VALUE) MIN_LONG_LITERAL else it.toString() }
        typeName.isDouble() -> defaultValue.doubleOrNull?.toString()
        typeName.isFloat() -> defaultValue.floatOrNull?.let { "${it}F" }
        else -> null
    }

/** True for the class of an inline enum, the only inline class with a default value. */
private fun TypeName.isInlineEnum(): Boolean = this is ClassName && packageName.isEmpty()
