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
import kotlinx.serialization.json.JsonPrimitive

@Serializable(with = Labels.Companion::class)
public sealed interface Labels {
  public companion object : JsonContentPolymorphicSerializer<Labels>(Labels::class) {
    override fun selectDeserializer(element: JsonElement): DeserializationStrategy<Labels> {
      val keys = (element as? JsonObject)?.keys ?: emptySet()
      return when {
        listOf("labels").any { it in keys } && element.hasItemKind("labels") { it is JsonPrimitive && it.isString } -> NamedLabels.serializer()
        else -> DescribedLabels.serializer()
      }
    }

    private fun JsonElement.hasItemKind(name: String, isExpected: (JsonElement) -> Boolean): Boolean {
      val items = (this as? JsonObject)?.get(name) as? JsonArray
      val item = items?.firstOrNull { it !is JsonNull }
      return item == null || isExpected(item)
    }
  }
}
