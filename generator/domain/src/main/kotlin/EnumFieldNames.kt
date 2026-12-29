package org.litote.openapi.ktor.client.generator.domain

import org.litote.openapi.ktor.client.generator.shared.sanitizeToIdentifier
import org.litote.openapi.ktor.client.generator.shared.toUpperSnakeCase

private const val EMPTY_VALUE_NAME = "EMPTY"
private val identifierChar = "[A-Za-z0-9]".toRegex()
private val nonIdentifierChars = "[^A-Za-z0-9]+".toRegex()

/**
 * Converts a raw string value (e.g. from an OpenAPI enum) to a valid Kotlin UPPER_SNAKE_CASE identifier.
 * Several values can have the same name: use [enumFieldNames] to name the constants of an enum.
 *
 * The empty value is named `EMPTY`; a value without letter or digit is named after the Unicode name of its characters
 * (`*` -> `ASTERISK`).
 */
public val String.enumFieldName: String
    get() {
        val name = sanitizeToIdentifier().toUpperSnakeCase()
        return when {
            name.any { it.isLetterOrDigit() } -> name
            isEmpty() -> EMPTY_VALUE_NAME
            else -> spelledFieldName()
        }
    }

/**
 * The constant name of each of the [values] of an enum. Values that would have the same [enumFieldName] are told apart by
 * the name of their symbols (`+1` -> `PLUS_1`, `-1` -> `MINUS_1`), then by a `_2`, `_3`… suffix (`asc`, `ASC`).
 */
public fun enumFieldNames(values: List<String>): Map<String, String> {
    val [unique, ambiguous] =
        values
            .distinct()
            .groupBy { it.enumFieldName }
            .values
            .partition { it.size == 1 }
    val names = unique.flatten().associateWith { it.enumFieldName }.toMutableMap()
    val usedNames = names.values.toMutableSet()
    ambiguous.flatten().forEach { value ->
        val name = value.spelledFieldName()
        names[value] = (sequenceOf(name) + generateSequence(2) { it + 1 }.map { "${name}_$it" }).first(usedNames::add)
    }
    return values.distinct().associateWith(names::getValue)
}

/** The name of this value with its symbols replaced by their name. */
private fun String.spelledFieldName(): String =
    codePoints()
        .toArray()
        .joinToString("") { char ->
            val text = String(Character.toChars(char))
            if (text.matches(identifierChar)) text else " ${symbolName(char)} "
        }.trim()
        .replace(nonIdentifierChars, "_")
        .toUpperSnakeCase()
        .ifEmpty { EMPTY_VALUE_NAME }

private fun symbolName(codePoint: Int): String =
    when (codePoint) {
        '+'.code -> "PLUS"
        '-'.code -> "MINUS"
        else -> Character.getName(codePoint) ?: "U$codePoint"
    }
