package org.litote.openapi.ktor.client.generator.domain

/**
 * Hints used by a [ModelSpec.SealedClassSpec] to generate a `JsonContentPolymorphicSerializer`
 * that selects the correct subtype from the content of the JSON.
 *
 * @param subtypeName name of the sealed subtype class
 * @param requiredSerialNames JSON property names that are required in the subtype's schema
 * @param constantValues value of the required JSON properties that only accept one, by name
 * @param discriminatorValues values of the discriminator property that identify the subtype, when the parent has a discriminator
 * @param serialNames all the JSON property names of the subtype, required or not: they tell apart the subtypes whose required
 *   properties are all in the JSON
 * @param propertyKinds kind of the properties that another subtype declares with another kind
 * @param itemKinds kind of the items of the array properties that another subtype declares with other items
 */
public data class SubtypeHint(
    val subtypeName: String,
    val requiredSerialNames: List<String>,
    val constantValues: Map<String, String> = emptyMap(),
    val discriminatorValues: List<String> = emptyList(),
    val serialNames: Set<String> = emptySet(),
    val propertyKinds: Map<String, JsonValueKind> = emptyMap(),
    val itemKinds: Map<String, JsonValueKind> = emptyMap(),
)

/** The kind of a JSON value, which selects a [ValueSubtypeSpec], or a subtype from one of its properties. */
public enum class JsonValueKind {
    ARRAY,
    STRING,
    NUMBER,
    BOOLEAN,
    OBJECT,
}

/**
 * A variant of a `oneOf` that is not an object, such as an array: as its Kotlin type cannot implement the sealed interface, it
 * is wrapped in a `value class` nested in this interface.
 *
 * @param name name of the generated class
 * @param type type of the wrapped value
 * @param kind kind of JSON value that is read as this subtype
 * @param owner name of the sealed interface that contains the class
 * @param itemKind kind of the items when [kind] is an array, null when it is unknown: it tells apart several arrays
 * @param values values of an enum, empty when any value is accepted: they tell apart several strings
 */
public data class ValueSubtypeSpec(
    val name: String,
    val type: DomainTypeSpec,
    val kind: JsonValueKind,
    val owner: String,
    val itemKind: JsonValueKind? = null,
    val values: List<String> = emptyList(),
)

/**
 * The property of a class that holds the JSON properties that its schema accepts without declaring them.
 *
 * @param property the property, whose type is a map
 * @param knownNames the names of the JSON properties that are not in the map: the declared ones, including the ones that are not
 *   generated, and [discriminatorNames]
 * @param discriminatorNames the names of the discriminators of the sealed parents that the class does not declare
 */
public data class AdditionalPropertiesSpec(
    val property: ModelPropertySpec,
    val knownNames: Set<String>,
    val discriminatorNames: Set<String> = emptySet(),
)

/**
 * Domain representation of a generated model class.
 *
 * The sealed hierarchy mirrors the different kinds of Kotlin code that can be produced:
 * - [DataClassSpec] → `data class`
 * - [EnumSpec] → `enum class`
 * - [SealedClassSpec] → `sealed interface`
 * - [ObjectSpec] → `object`
 * - [AliasSpec] → type alias to `JsonObject`
 * - [InterfaceSpec] → `interface` (for allOf-only composition schemas)
 */
public sealed class ModelSpec {
    public abstract val name: String

    public data class DataClassSpec(
        override val name: String,
        val properties: List<ModelPropertySpec>,
        /** Names of the sealed parents: one for each `oneOf` that contains this schema. */
        val sealedParentNames: List<String> = emptyList(),
        /** Value for `@SerialName` when this is a sealed subtype. */
        val discriminatorValue: String? = null,
        /** Names of interfaces this class implements (from allOf $ref to interface-only schemas). */
        val interfaceParentNames: List<String> = emptyList(),
        /** Null when the schema does not explicitly accept other properties than [properties]. */
        val additionalProperties: AdditionalPropertiesSpec? = null,
    ) : ModelSpec()

    public data class EnumSpec(
        override val name: String,
        val values: List<String>,
        val defaultValue: String? = null,
    ) : ModelSpec()

    public data class SealedClassSpec(
        override val name: String,
        /** Property name used as the JSON discriminator key. */
        val discriminatorPropertyName: String? = null,
        /**
         * When non-null, a `JsonContentPolymorphicSerializer` companion is generated: it selects the subtype from the value of
         * [discriminatorPropertyName], else from the required JSON properties, and writes a subtype as it is.
         * When null, kotlinx.serialization adds the discriminator to the JSON.
         */
        val subtypeHints: List<SubtypeHint>? = null,
        /** The variants that are not objects, including the ones of the `oneOf` that are subtypes of this one. */
        val valueSubtypes: List<ValueSubtypeSpec> = emptyList(),
        /** Names of the sealed parents: one for each `oneOf` that contains this schema. */
        val sealedParentNames: List<String> = emptyList(),
    ) : ModelSpec()

    public data class ObjectSpec(
        override val name: String,
        /** Names of the sealed parents: one for each `oneOf` that contains this schema. */
        val sealedParentNames: List<String> = emptyList(),
        val discriminatorValue: String? = null,
    ) : ModelSpec()

    /** Schema with no properties and no enum values → alias to `JsonObject`. */
    public data class AliasSpec(
        override val name: String,
    ) : ModelSpec()

    /**
     * Schema referenced only via `allOf` in other schemas — generated as a Kotlin `interface`.
     * The implementing classes can also have sealed parents (e.g. from `oneOf`).
     */
    public data class InterfaceSpec(
        override val name: String,
        /** The properties that are not inherited from [interfaceParentNames], or that override an inherited one. */
        val properties: List<ModelPropertySpec>,
        /** Names of the interfaces that this one extends (from its own `allOf`). */
        val interfaceParentNames: List<String> = emptyList(),
    ) : ModelSpec()
}
