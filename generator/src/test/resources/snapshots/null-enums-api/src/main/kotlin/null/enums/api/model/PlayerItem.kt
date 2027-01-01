@file:OptIn(ExperimentalSerializationApi::class)

package `null`.enums.api.model

import kotlin.OptIn
import kotlinx.serialization.DeserializationStrategy
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonContentPolymorphicSerializer
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.jsonObject

@Serializable(with = PlayerItem.Companion::class)
public sealed interface PlayerItem {
  public companion object : JsonContentPolymorphicSerializer<PlayerItem>(PlayerItem::class) {
    override fun selectDeserializer(element: JsonElement): DeserializationStrategy<PlayerItem> {
      val keys = (element as? JsonObject)?.keys ?: emptySet()
      return when {
        listOf("type", "show").all { it in keys } && (element.jsonObject["type"] as? JsonPrimitive)?.content == "episode" -> Episode.serializer()
        else -> Track.serializer()
      }
    }
  }
}
