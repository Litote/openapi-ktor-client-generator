@file:OptIn(ExperimentalSerializationApi::class)

package subtype.selection.api.model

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

@Serializable(with = CreateStatusRequest.Companion::class)
public sealed interface CreateStatusRequest {
  public companion object : JsonContentPolymorphicSerializer<CreateStatusRequest>(CreateStatusRequest::class) {
    override fun selectDeserializer(element: JsonElement): DeserializationStrategy<CreateStatusRequest> {
      val keys = (element as? JsonObject)?.keys ?: emptySet()
      val candidates = listOfNotNull<Pair<DeserializationStrategy<CreateStatusRequest>, Set<String>>>(
        (TextStatus.serializer() to setOf("status", "language")).takeIf { listOf("status").all { it in keys } },
        (MediaStatus.serializer() to setOf("status", "language", "media_ids")).takeIf { listOf("media_ids").all { it in keys } },
        (PollStatus.serializer() to setOf("status", "language", "poll")).takeIf { listOf("poll").all { it in keys } },
      )
      return candidates.maxByOrNull { candidate -> candidate.second.count { it in keys } }?.first ?: PollStatus.serializer()
    }
  }
}
