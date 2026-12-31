package org.litote.openapi.ktor.client.generator.adapter.parser

import com.squareup.kotlinpoet.ClassName
import com.squareup.kotlinpoet.ParameterizedTypeName
import com.squareup.kotlinpoet.ParameterizedTypeName.Companion.parameterizedBy
import com.squareup.kotlinpoet.TypeName
import com.squareup.kotlinpoet.asClassName
import community.flock.kotlinx.openapi.bindings.Schema
import community.flock.kotlinx.openapi.bindings.SchemaOrReference
import kotlinx.serialization.json.JsonElement

/** An inline object with properties and no `oneOf`, generated as a class. */
internal fun SchemaOrReference.inlineObject(): Schema? =
    (this as? Schema)?.takeIf { it.oneOfSchemas.isNullOrEmpty() && !it.properties.isNullOrEmpty() }

/**
 * The inline object of the array items, or of the map values, of this schema: [ApiModel.getClassName] refers to its class, which
 * must be generated. Null when this schema is itself an inline object.
 */
internal fun SchemaOrReference.inlineItemObject(): Schema? {
    val schema = this as? Schema ?: return null
    val item =
        when (schema.firstApiType) {
            ApiSchemaType.ARRAY -> schema.items
            ApiSchemaType.OBJECT -> (schema.additionalProperties as? SchemaOrReference)?.takeIf { schema.isMapOnly() }
            else -> null
        }
    return item?.let { it.inlineObject() ?: it.inlineItemObject() }
}

private fun Schema.isMapOnly(): Boolean = properties.isNullOrEmpty() && oneOfSchemas.isNullOrEmpty()

/** This type with `JsonElement` instead of the inline class of its items, for the callers that do not generate it. */
internal fun TypeName.withoutInlineItems(): TypeName =
    when (this) {
        is ParameterizedTypeName -> {
            rawType.parameterizedBy(typeArguments.map { it.withoutInlineItems() }).copy(nullable = isNullable, tags = tags)
        }

        is ClassName if packageName.isEmpty() -> {
            JsonElement::class.asClassName()
        }

        else -> {
            this
        }
    }
