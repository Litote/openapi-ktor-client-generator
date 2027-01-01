@file:OptIn(ExperimentalSerializationApi::class)

package shared.properties.api.model

import kotlin.OptIn
import kotlinx.serialization.DeserializationStrategy
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonContentPolymorphicSerializer
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject

@Serializable(with = SetTransferRequest.Companion::class)
public sealed interface SetTransferRequest {
  public companion object : JsonContentPolymorphicSerializer<SetTransferRequest>(SetTransferRequest::class) {
    override fun selectDeserializer(element: JsonElement): DeserializationStrategy<SetTransferRequest> {
      val keys = (element as? JsonObject)?.keys ?: emptySet()
      return when {
        listOf("number", "reason").all { it in keys } -> SetTransferRequestCard.serializer()
        else -> SetTransferRequestIban.serializer()
      }
    }
  }
}
