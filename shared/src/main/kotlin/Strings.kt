package org.litote.openapi.ktor.client.generator.shared

import java.text.Normalizer

/**
 * Returns a capitalized string.
 */
public fun String.capitalize(): String = if (firstOrNull()?.isLowerCase() == true) replaceFirstChar { it.uppercase() } else this

/**
 * Returns a uncapitalized string.
 */
public fun String.uncapitalize(): String = if (firstOrNull()?.isUpperCase() == true) replaceFirstChar { it.lowercase() } else this

/** A lowercase letter, of any alphabet. */
private const val LOWERCASE = "[\\p{Ll}&&[\\x{0}-\\x{FFFF}]]"

/**
 * A character that a Kotlin identifier cannot contain, or an underscore. The letters and the digits of every alphabet are accepted,
 * except the ones that need two UTF-16 characters, which the Kotlin compiler refuses.
 */
private const val NON_IDENTIFIER_CHAR = "(?:[^\\p{L}\\p{Nd}]|[\\x{10000}-\\x{10FFFF}])"

private val nonIdentifierCharsRegex = "$NON_IDENTIFIER_CHAR+".toRegex()

/** Replaces each group of characters that are neither letters nor digits by [replacement]: `per-page` -> `per_page`. */
public fun String.replaceNonIdentifierChars(replacement: String): String = composed().replace(nonIdentifierCharsRegex, replacement)

/** This text with each accent in the same character as its letter, since an accent alone is not a letter. */
private fun String.composed(): String = Normalizer.normalize(this, Normalizer.Form.NFC)

private val snakeToCamelCaseRegex = "_$LOWERCASE".toRegex()

/**
 * Returns true when this string contains an underscore.
 */
public fun String.isSnakeCase(): Boolean = contains('_')

/**
 * Converts snake_case to camelCase by uppercasing each character after an underscore.
 */
public fun String.snakeToCamelCase(): String =
    replace(snakeToCamelCaseRegex) { it.value.last().uppercase() }
        .replace("_", "")

private val illegalIdentifierCharRegex = "(?!_)$NON_IDENTIFIER_CHAR".toRegex()
private val sanitizeToCamelCaseRegex = "$NON_IDENTIFIER_CHAR$LOWERCASE".toRegex()

/**
 * Returns true when this string contains characters that are not valid in a Kotlin identifier.
 */
public fun String.hasIllegalIdentifierChars(): Boolean = illegalIdentifierCharRegex.containsMatchIn(this)

/**
 * Converts a string with illegal identifier characters to a valid camelCase identifier.
 * For example, "planetiler:buildtime" -> "planetilerBuildtime"
 */
public fun String.sanitizeToIdentifier(): String =
    composed()
        .replace(sanitizeToCamelCaseRegex) { it.value.last().uppercase() }
        .replace(illegalIdentifierCharRegex, "")

private val tagToCamelCaseRegex = "-$LOWERCASE".toRegex()

/**
 * Converts dash-separated tags to camelCase by uppercasing characters after dashes,
 * removing remaining dashes, and capitalizing the result.
 */
public fun String.tagToCamelCase(): String = replace(tagToCamelCaseRegex) { it.value.last().uppercase() }.replace("-", "").capitalize()

/**
 * Returns a string that ends with the specified suffix.
 * If the string already ends with the suffix, returns the original string unchanged.
 * Otherwise, appends the suffix to the string.
 */
public fun String.ensureEndsWith(suffix: String): String = if (endsWith(suffix)) this else this + suffix

private const val SHARED_GROUP_DIR_MAX_LEN = 64

/**
 * Converts a set of client names to a shared-group directory name.
 *
 * Short form (total length ≤ [SHARED_GROUP_DIR_MAX_LEN]):
 * `{OrderClient, UserClient}` → `"shared-order-user"`
 *
 * Long form (would exceed limit): uses the first sorted client name + 8-char SHA-256 hash of the full sorted list
 * to ensure uniqueness without exceeding filesystem limits.
 * `{A, B, C, D, ...many...}` → `"shared-accounts-a1b2c3d4"`
 */
public fun Set<String>.toSharedGroupDirName(): String {
    val parts = sorted().map { it.removeSuffix("Client").lowercase() }
    val fullName = "shared-${parts.joinToString("-")}"
    if (fullName.length <= SHARED_GROUP_DIR_MAX_LEN) return fullName
    val hash =
        java.security.MessageDigest
            .getInstance("SHA-256")
            .digest(parts.joinToString(",").toByteArray())
            .take(4)
            .joinToString("") { "%02x".format(it) }
    return "shared-${parts.first()}-$hash"
}

private val camelCaseToSnakeCaseRegex = "(\\p{Ll})(\\p{Lu})".toRegex()

/**
 * Converts camelCase or dash-separated strings to UPPER_SNAKE_CASE.
 * For example:
 * - "camelCase" -> "CAMEL_CASE"
 * - "my-tag" -> "MY_TAG"
 * - "myTagName" -> "MY_TAG_NAME"
 * - "my-tagName" -> "MY_TAG_NAME"
 */
public fun String.toUpperSnakeCase(): String =
    replace("-", "_")
        .replace(camelCaseToSnakeCaseRegex) { "${it.groupValues[1]}_${it.groupValues[2]}" }
        .uppercase()
