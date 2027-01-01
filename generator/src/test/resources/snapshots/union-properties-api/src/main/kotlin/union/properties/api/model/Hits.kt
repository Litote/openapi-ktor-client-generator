@file:OptIn(ExperimentalSerializationApi::class)

package union.properties.api.model

import kotlin.OptIn
import kotlinx.serialization.DeserializationStrategy
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonContentPolymorphicSerializer
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject

@Serializable(with = Hits.Companion::class)
public sealed interface Hits {
  public companion object : JsonContentPolymorphicSerializer<Hits>(Hits::class) {
    override fun selectDeserializer(element: JsonElement): DeserializationStrategy<Hits> {
      val keys = (element as? JsonObject)?.keys ?: emptySet()
      return when {
        listOf("page", "total").all { it in keys } -> HitsPage.serializer()
        else -> HitsLimit.serializer()
      }
    }
  }
}
