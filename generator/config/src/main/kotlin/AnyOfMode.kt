package org.litote.openapi.ktor.client.generator

/**
 * Defines the type generated for an `anyOf` with several schemas other than null.
 *
 * @see ApiGeneratorConfiguration.anyOfMode
 */
public enum class AnyOfMode {
    /** A `JsonElement` (default behaviour): the value can match several schemas, and all its data is kept. */
    JSON,

    /**
     * A sealed interface, like a `oneOf`. The class that declares the most of the properties of the JSON is selected: the
     * properties that only the other schemas declare are lost.
     *
     * The type stays a `JsonElement` when a schema does not describe its content, when two schemas that are not objects have
     * the same JSON type (e.g. a string and an enum), and in the parameters and the forms.
     */
    SEALED,
}
