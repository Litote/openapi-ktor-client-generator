@file:OptIn(ExperimentalSerializationApi::class)

package mastodon.api.model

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

@Serializable(with = StatusEditQuote.Companion::class)
public sealed interface StatusEditQuote {
  public companion object : JsonContentPolymorphicSerializer<StatusEditQuote>(StatusEditQuote::class) {
    override fun selectDeserializer(element: JsonElement): DeserializationStrategy<StatusEditQuote> {
      val keys = (element as? JsonObject)?.keys ?: emptySet()
      val candidates = listOfNotNull<Pair<DeserializationStrategy<StatusEditQuote>, Set<String>>>(
        (Quote.serializer() to setOf("state", "quoted_status")).takeIf { listOf("state").all { it in keys } },
        (ShallowQuote.serializer() to setOf("state", "quoted_status_id")).takeIf { listOf("state").all { it in keys } },
      )
      return candidates.maxByOrNull { candidate -> candidate.second.count { it in keys } }?.first ?: ShallowQuote.serializer()
    }
  }
}
