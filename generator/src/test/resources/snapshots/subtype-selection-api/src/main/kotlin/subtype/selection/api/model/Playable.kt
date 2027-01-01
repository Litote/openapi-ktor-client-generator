@file:OptIn(ExperimentalSerializationApi::class)

package subtype.selection.api.model

import kotlin.OptIn
import kotlinx.serialization.DeserializationStrategy
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.Serializable
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.JsonContentPolymorphicSerializer
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull

@Serializable(with = Playable.Companion::class)
public sealed interface Playable {
  public companion object : JsonContentPolymorphicSerializer<Playable>(Playable::class) {
    override fun selectDeserializer(element: JsonElement): DeserializationStrategy<Playable> {
      val discriminator = ((element as? JsonObject)?.get("type") as? JsonPrimitive)?.contentOrNull
      if (discriminator == null) {
        val keys = (element as? JsonObject)?.keys ?: emptySet()
        return when {
          listOf("album").all { it in keys } -> Track.serializer()
          else -> Episode.serializer()
        }
      }
      return when (discriminator) {
        "track" -> Track.serializer()
        "episode" -> Episode.serializer()
        "advert" -> Advert.serializer()
        else -> throw SerializationException("Unknown value of type: " + discriminator)
      }
    }
  }
}
