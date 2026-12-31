@file:OptIn(ExperimentalSerializationApi::class)

package variant.kinds.api.model

import kotlin.OptIn
import kotlin.Pair
import kotlin.String
import kotlin.collections.Set
import kotlinx.serialization.DeserializationStrategy
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonContentPolymorphicSerializer
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject

@Serializable(with = OptionalMessage.Companion::class)
public sealed interface OptionalMessage {
  public companion object : JsonContentPolymorphicSerializer<OptionalMessage>(OptionalMessage::class) {
    override fun selectDeserializer(element: JsonElement): DeserializationStrategy<OptionalMessage> {
      val keys = (element as? JsonObject)?.keys ?: emptySet()
      val candidates = listOfNotNull<Pair<DeserializationStrategy<OptionalMessage>, Set<String>>>(
        (FullMessage.serializer() to setOf("content", "tts")),
        (PartialMessage.serializer() to setOf("content")),
      )
      return candidates.maxByOrNull { candidate -> candidate.second.count { it in keys } }?.first ?: PartialMessage.serializer()
    }
  }
}
