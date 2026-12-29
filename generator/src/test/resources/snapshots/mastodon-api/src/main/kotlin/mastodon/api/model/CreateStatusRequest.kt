@file:OptIn(ExperimentalSerializationApi::class)

package mastodon.api.model

import kotlin.OptIn
import kotlinx.serialization.DeserializationStrategy
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonContentPolymorphicSerializer
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject

@Serializable(with = CreateStatusRequest.Companion::class)
public sealed interface CreateStatusRequest {
  public companion object : JsonContentPolymorphicSerializer<CreateStatusRequest>(CreateStatusRequest::class) {
    override fun selectDeserializer(element: JsonElement): DeserializationStrategy<CreateStatusRequest> {
      val keys = (element as? JsonObject)?.keys ?: emptySet()
      return when {
        listOf("status").all { it in keys } -> TextStatus.serializer()
        listOf("media_ids").all { it in keys } -> MediaStatus.serializer()
        else -> PollStatus.serializer()
      }
    }
  }
}
