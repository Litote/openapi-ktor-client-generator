@file:OptIn(ExperimentalSerializationApi::class)

package shared.properties.api.model

import kotlin.OptIn
import kotlinx.serialization.DeserializationStrategy
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonContentPolymorphicSerializer
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject

@Serializable(with = HolderComplete.Companion::class)
public sealed interface HolderComplete {
  public companion object : JsonContentPolymorphicSerializer<HolderComplete>(HolderComplete::class) {
    override fun selectDeserializer(element: JsonElement): DeserializationStrategy<HolderComplete> {
      val keys = (element as? JsonObject)?.keys ?: emptySet()
      return when {
        listOf("number", "country").all { it in keys } -> Numbered.serializer()
        else -> Card.serializer()
      }
    }
  }
}
