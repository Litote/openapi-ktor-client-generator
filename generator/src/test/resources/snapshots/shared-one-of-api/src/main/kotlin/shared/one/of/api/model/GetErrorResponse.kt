@file:OptIn(ExperimentalSerializationApi::class)

package shared.one.of.api.model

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

@Serializable(with = GetErrorResponse.Companion::class)
public sealed interface GetErrorResponse {
  public companion object : JsonContentPolymorphicSerializer<GetErrorResponse>(GetErrorResponse::class) {
    override fun selectDeserializer(element: JsonElement): DeserializationStrategy<GetErrorResponse> {
      val keys = (element as? JsonObject)?.keys ?: emptySet()
      val candidates = listOfNotNull<Pair<DeserializationStrategy<GetErrorResponse>, Set<String>>>(
        (BasicError.serializer() to setOf("message")),
        (RuleError.serializer() to setOf("message", "rule")),
      )
      return candidates.maxByOrNull { candidate -> candidate.second.count { it in keys } }?.first ?: RuleError.serializer()
    }
  }
}
