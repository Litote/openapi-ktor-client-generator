@file:OptIn(ExperimentalSerializationApi::class)

package subtype.selection.api.model

import kotlin.OptIn
import kotlin.Pair
import kotlin.String
import kotlin.collections.List
import kotlin.collections.Set
import kotlin.jvm.JvmInline
import kotlinx.serialization.DeserializationStrategy
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonContentPolymorphicSerializer
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject

@Serializable(with = SetAttachmentsRequest.Companion::class)
public sealed interface SetAttachmentsRequest {
  @Serializable
  @JvmInline
  public value class LabelNames(
    public val `value`: List<String>,
  ) : SetAttachmentsRequest

  public companion object : JsonContentPolymorphicSerializer<SetAttachmentsRequest>(SetAttachmentsRequest::class) {
    override fun selectDeserializer(element: JsonElement): DeserializationStrategy<SetAttachmentsRequest> {
      if (element is JsonArray) return LabelNames.serializer()
      val keys = (element as? JsonObject)?.keys ?: emptySet()
      val candidates = listOfNotNull<Pair<DeserializationStrategy<SetAttachmentsRequest>, Set<String>>>(
        (TextStatus.serializer() to setOf("status", "language")).takeIf { listOf("status").all { it in keys } },
        (PollStatus.serializer() to setOf("status", "language", "poll")).takeIf { listOf("poll").all { it in keys } },
      )
      return candidates.maxByOrNull { candidate -> candidate.second.count { it in keys } }?.first ?: PollStatus.serializer()
    }
  }
}
