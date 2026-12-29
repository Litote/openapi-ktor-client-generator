@file:OptIn(ExperimentalSerializationApi::class)

package request.one.of.api.model

import kotlin.OptIn
import kotlinx.serialization.DeserializationStrategy
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonContentPolymorphicSerializer
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.jsonObject

@Serializable(with = SendInlineRequest.Companion::class)
public sealed interface SendInlineRequest {
  public companion object : JsonContentPolymorphicSerializer<SendInlineRequest>(SendInlineRequest::class) {
    override fun selectDeserializer(element: JsonElement): DeserializationStrategy<SendInlineRequest> {
      val keys = (element as? JsonObject)?.keys ?: emptySet()
      return when {
        listOf("type").all { it in keys } && (element.jsonObject["type"] as? JsonPrimitive)?.content == "creation" -> Creation.serializer()
        else -> Deletion.serializer()
      }
    }
  }
}
