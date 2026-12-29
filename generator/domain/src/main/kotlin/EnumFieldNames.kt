package org.litote.openapi.ktor.client.generator.domain

import org.litote.openapi.ktor.client.generator.shared.capitalize
import org.litote.openapi.ktor.client.generator.shared.sanitizeToIdentifier
import org.litote.openapi.ktor.client.generator.shared.snakeToCamelCase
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
public fun enumFieldNames(values: List<String>): Map<String, String> = uniqueNames(values, { it.enumFieldName }, { it.spelledFieldName() })

/**
 * The camelCase name of each of the [properties] of a model. Like for [enumFieldNames], the names that would be the same or
 * empty are replaced by the name of their symbols (`+1` -> `plus1`, `-1` -> `minus1`). Two names that only differ by the case
 * of their first letter (`Id`, `id`) are the same: their JVM getters clash.
 */
public fun propertyFieldNames(properties: Collection<String>): Map<String, String> =
    uniqueNames(
        properties,
        { it.sanitizeToIdentifier().snakeToCamelCase() },
        { it.spelledFieldName().lowercase().snakeToCamelCase() },
        clashKey = { it.capitalize() },
    )

/** [clashKey] is the same for two names that cannot be used together. */
private fun uniqueNames(
    values: Collection<String>,
    defaultName: (String) -> String,
    spelledName: (String) -> String,
    clashKey: (String) -> String = { it },
): Map<String, String> {
    val [unique, ambiguous] =
        values
            .distinct()
            .groupBy { clashKey(defaultName(it)) }
            .entries
            .partition { [key, sameNameValues] -> key.isNotEmpty() && sameNameValues.size == 1 }
    val names = unique.map { it.value.single() }.associateWith(defaultName).toMutableMap()
    val usedKeys = unique.map { it.key }.toMutableSet()
    ambiguous.flatMap { it.value }.forEach { value ->
        names[value] = spelledName(value).withSuffixUntil { usedKeys.add(clashKey(it)) }
    }
    return values.distinct().associateWith(names::getValue)
}

/** This name, with a `_2`, `_3`… suffix when it is in [usedNames], to which the result is added. */
public fun String.uniqueIn(usedNames: MutableSet<String>): String = withSuffixUntil(usedNames::add)

private fun String.withSuffixUntil(isAccepted: (String) -> Boolean): String =
    (sequenceOf(this) + generateSequence(2) { it + 1 }.map { "${this}_$it" }).first(isAccepted)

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
