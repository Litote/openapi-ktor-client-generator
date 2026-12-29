package org.litote.openapi.ktor.client.generator.domain

/**
 * Pure domain representation of a Kotlin type, independent of KotlinPoet.
 */
public sealed class DomainTypeSpec {
    public abstract val nullable: Boolean

    /**
     * Kotlin primitive / standard types.
     *
     * [format] is the OpenAPI `format` of a `string` schema (e.g. `date-time`, `uuid`), kept so that
     * modules can map it to a richer Kotlin type at render time. `null` when absent.
     */
    public data class PrimitiveSpec(
        val kind: KindSpec,
        override val nullable: Boolean = false,
        val format: String? = null,
    ) : DomainTypeSpec() {
        public enum class KindSpec { STRING, INT, LONG, DOUBLE, FLOAT, BOOLEAN }
    }

    /** `List<element>` */
    public data class ListTypeSpec(
        val element: DomainTypeSpec,
        override val nullable: Boolean = false,
    ) : DomainTypeSpec()

    /** `Set<element>` */
    public data class SetTypeSpec(
        val element: DomainTypeSpec,
        override val nullable: Boolean = false,
    ) : DomainTypeSpec()

    /** `Map<String, value>` */
    public data class MapTypeSpec(
        val value: DomainTypeSpec,
        override val nullable: Boolean = false,
    ) : DomainTypeSpec()

    /** Reference to a named class in the model package. */
    public data class ModelReferenceSpec(
        val name: String,
        override val nullable: Boolean = false,
    ) : DomainTypeSpec()

    /**
     * A class generated inline (no package prefix), such as an inline enum or
     * an inline nested object generated within a parent class.
     *
     * [owner] is the name of the model declaring the class when it is referenced from another model: a property
     * overriding the one of an interface uses the type nested in this interface. `null` otherwise.
     */
    public data class InlineTypeSpec(
        val name: String,
        val isEnum: Boolean = false,
        override val nullable: Boolean = false,
        val owner: String? = null,
    ) : DomainTypeSpec()

    /** Free-form JSON (`JsonElement`). */
    public data class JsonTypeSpec(
        override val nullable: Boolean = false,
    ) : DomainTypeSpec()

    /** Raw binary content (`ByteArray`), e.g. an `application/octet-stream` or `image/png` response body. */
    public data class BinaryTypeSpec(
        override val nullable: Boolean = false,
    ) : DomainTypeSpec()

    public fun asNullable(): DomainTypeSpec =
        when (this) {
            is PrimitiveSpec -> copy(nullable = true)
            is ListTypeSpec -> copy(nullable = true)
            is SetTypeSpec -> copy(nullable = true)
            is MapTypeSpec -> copy(nullable = true)
            is ModelReferenceSpec -> copy(nullable = true)
            is InlineTypeSpec -> copy(nullable = true)
            is JsonTypeSpec -> copy(nullable = true)
            is BinaryTypeSpec -> copy(nullable = true)
        }

    public val isString: Boolean get() = this is PrimitiveSpec && kind == PrimitiveSpec.KindSpec.STRING
    public val isPrimitive: Boolean get() = this is PrimitiveSpec

    public fun asNonNullable(): DomainTypeSpec =
        when (this) {
            is PrimitiveSpec -> copy(nullable = false)
            is ListTypeSpec -> copy(nullable = false)
            is SetTypeSpec -> copy(nullable = false)
            is MapTypeSpec -> copy(nullable = false)
            is ModelReferenceSpec -> copy(nullable = false)
            is InlineTypeSpec -> copy(nullable = false)
            is JsonTypeSpec -> copy(nullable = false)
            is BinaryTypeSpec -> copy(nullable = false)
        }
}
