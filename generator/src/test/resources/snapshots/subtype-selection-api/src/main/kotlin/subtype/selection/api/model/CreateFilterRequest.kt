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

@Serializable(with = CreateFilterRequest.Companion::class)
public sealed interface CreateFilterRequest {
  public companion object : JsonContentPolymorphicSerializer<CreateFilterRequest>(CreateFilterRequest::class) {
    override fun selectDeserializer(element: JsonElement): DeserializationStrategy<CreateFilterRequest> {
      val keys = (element as? JsonObject)?.keys ?: emptySet()
      val candidates = listOfNotNull<Pair<DeserializationStrategy<CreateFilterRequest>, Set<String>>>(
        (NameFilter.serializer() to setOf("name", "locale")),
        (DateFilter.serializer() to setOf("after", "before", "locale")),
      )
      return candidates.maxByOrNull { candidate -> candidate.second.count { it in keys } }?.first ?: DateFilter.serializer()
    }
  }
}
