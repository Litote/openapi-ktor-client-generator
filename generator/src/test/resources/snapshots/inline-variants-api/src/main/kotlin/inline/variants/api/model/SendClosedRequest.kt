@file:OptIn(ExperimentalSerializationApi::class)

package `inline`.variants.api.model

import kotlin.OptIn
import kotlinx.serialization.DeserializationStrategy
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonContentPolymorphicSerializer
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject

@Serializable(with = SendClosedRequest.Companion::class)
public sealed interface SendClosedRequest {
  public companion object : JsonContentPolymorphicSerializer<SendClosedRequest>(SendClosedRequest::class) {
    override fun selectDeserializer(element: JsonElement): DeserializationStrategy<SendClosedRequest> {
      val keys = (element as? JsonObject)?.keys ?: emptySet()
      return when {
        listOf("name").all { it in keys } -> SendClosedRequestNamedLabel.serializer()
        else -> SendClosedRequestObject.serializer()
      }
    }
  }
}
