@file:OptIn(ExperimentalSerializationApi::class)

package inheritance.api.model

import kotlin.OptIn
import kotlinx.serialization.DeserializationStrategy
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.Serializable
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.JsonContentPolymorphicSerializer
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive

@Serializable(with = Status.Companion::class)
public sealed interface Status {
  public companion object : JsonContentPolymorphicSerializer<Status>(Status::class) {
    override fun selectDeserializer(element: JsonElement): DeserializationStrategy<Status> {
      val discriminator = ((element as? JsonObject)?.get("type") as? JsonPrimitive)?.content
      return when (discriminator) {
        "text" -> TextStatus.serializer()
        "media" -> MediaStatus.serializer()
        "poll" -> PollStatus.serializer()
        else -> throw SerializationException("Unknown value of type: " + discriminator)
      }
    }
  }
}
