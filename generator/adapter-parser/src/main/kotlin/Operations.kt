package org.litote.openapi.ktor.client.generator.adapter.parser

import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull

/** The methods that have their own field in a path item. `query` only exists since OpenAPI 3.2. */
internal val httpMethods = setOf("get", "put", "post", "delete", "options", "head", "patch", "trace", "query")

/** The field of a path item that holds the operations of the other methods, by method (OpenAPI 3.2). */
internal const val ADDITIONAL_OPERATIONS_KEY = "additionalOperations"

internal const val PATHS_KEY = "paths"

/** This path item with each of its operations replaced by the result of [transform]. */
internal fun JsonObject.mapOperations(transform: (JsonObject) -> JsonObject): JsonObject =
    JsonObject(
        mapValues { [key, value] ->
            when {
                value !is JsonObject -> value
                key in httpMethods -> transform(value)
                key == ADDITIONAL_OPERATIONS_KEY -> value.mapObjects(transform)
                else -> value
            }
        },
    )

/** This object with each value that is an object replaced by the result of [transform]. */
internal fun JsonObject.mapObjects(transform: (JsonObject) -> JsonObject): JsonObject =
    JsonObject(mapValues { [_, value] -> if (value is JsonObject) transform(value) else value })

/** The text of the value of [key], null when it is not a primitive. */
internal fun JsonObject.textAt(key: String): String? = (this[key] as? JsonPrimitive)?.contentOrNull

/** The end of the chain of references that starts with this object, null when it is not found. [find] gives the target of a reference. */
internal fun JsonElement.followReferences(find: (String) -> JsonElement?): JsonObject? {
    val visited = mutableSetOf<String>()
    var current = this as? JsonObject
    while (current != null) {
        val reference = current.textAt(REF_KEY) ?: return current
        current = if (visited.add(reference)) find(reference) as? JsonObject else null
    }
    return null
}
