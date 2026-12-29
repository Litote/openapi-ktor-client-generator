package org.litote.openapi.ktor.client.generator.adapter.parser

import com.squareup.kotlinpoet.ClassName
import com.squareup.kotlinpoet.CodeBlock
import com.squareup.kotlinpoet.TypeName
import community.flock.kotlinx.openapi.bindings.Schema
import community.flock.kotlinx.openapi.bindings.SchemaOrReference
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.doubleOrNull
import kotlinx.serialization.json.floatOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.longOrNull
import org.litote.openapi.ktor.client.generator.domain.enumFieldName
import org.litote.openapi.ktor.client.generator.domain.enumFieldNames
import org.litote.openapi.ktor.client.generator.shared.capitalize
import org.litote.openapi.ktor.client.generator.shared.sanitizeToIdentifier
import org.litote.openapi.ktor.client.generator.shared.snakeToCamelCase

private val nameRegex = "[^A-Za-z0-9]+".toRegex()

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

private fun enumConstantName(
    value: String,
    enumValues: List<String>,
): String = enumFieldNames(enumValues)[value] ?: value.enumFieldName

internal fun parameterDefaultLiteral(
    schemaOrReference: SchemaOrReference?,
    typeName: TypeName,
): CodeBlock? {
    val schema = schemaOrReference as? Schema ?: return null
    val defaultValue = schema.default as? JsonPrimitive ?: return null
    val isEnum = !schema.enum.isNullOrEmpty()
    return when {
        isEnum -> {
            defaultValue.contentOrNull?.let {
                CodeBlock.of("%L.%N", (typeName as ClassName).simpleName, enumConstantName(it, schema.enumValues))
            }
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
 * Raw default value of a model property, converted to a valid Kotlin literal for numeric types
 * (e.g. `default: 25` on a `number` property becomes `25.0`). Other values are returned as declared.
 * A string default of an enum becomes the name of its constant. On a number or a boolean, it has no value: `null`,
 * since it would otherwise be rendered as code.
 */
internal fun propertyDefaultLiteral(
    defaultValue: JsonPrimitive,
    typeName: TypeName,
    isEnum: Boolean,
    enumValues: List<String> = emptyList(),
): String? =
    when {
        defaultValue.isString && isEnum -> enumConstantName(defaultValue.content, enumValues)
        defaultValue.isString && (typeName.isNumeric() || typeName.isBoolean()) -> null
        defaultValue.isString -> defaultValue.content
        typeName.isDouble() -> defaultValue.doubleOrNull?.toString() ?: defaultValue.content
        typeName.isFloat() -> defaultValue.floatOrNull?.let { "${it}F" } ?: defaultValue.content
        else -> defaultValue.content
    }

private fun TypeName.isNumeric(): Boolean = isInt() || isLong() || isDouble() || isFloat()
