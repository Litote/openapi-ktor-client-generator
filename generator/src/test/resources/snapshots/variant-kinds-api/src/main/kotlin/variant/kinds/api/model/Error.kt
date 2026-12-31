@file:OptIn(ExperimentalSerializationApi::class)

package variant.kinds.api.model

import kotlin.Boolean
import kotlin.OptIn
import kotlin.String
import kotlinx.serialization.DeserializationStrategy
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonContentPolymorphicSerializer
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject

@Serializable(with = Error.Companion::class)
public sealed interface Error {
  public companion object : JsonContentPolymorphicSerializer<Error>(Error::class) {
    override fun selectDeserializer(element: JsonElement): DeserializationStrategy<Error> {
      val keys = (element as? JsonObject)?.keys ?: emptySet()
      return when {
        listOf("message").all { it in keys } && element.hasItemKind("errors") { it is JsonObject } -> DetailedError.serializer()
        else -> SimpleError.serializer()
      }
    }

    private fun JsonElement.hasItemKind(name: String, isExpected: (JsonElement) -> Boolean): Boolean {
      val items = (this as? JsonObject)?.get(name) as? JsonArray
      val item = items?.firstOrNull { it !is JsonNull }
      return item == null || isExpected(item)
    }
  }
}
