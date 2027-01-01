@file:OptIn(ExperimentalSerializationApi::class)

package shared.properties.api.model

import kotlin.OptIn
import kotlinx.serialization.DeserializationStrategy
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonContentPolymorphicSerializer
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject

@Serializable(with = GetTransferResponse.Companion::class)
public sealed interface GetTransferResponse {
  public companion object : JsonContentPolymorphicSerializer<GetTransferResponse>(GetTransferResponse::class) {
    override fun selectDeserializer(element: JsonElement): DeserializationStrategy<GetTransferResponse> {
      val keys = (element as? JsonObject)?.keys ?: emptySet()
      return when {
        listOf("number", "reason").all { it in keys } -> GetTransferResponseCard.serializer()
        else -> GetTransferResponseIban.serializer()
      }
    }
  }
}
