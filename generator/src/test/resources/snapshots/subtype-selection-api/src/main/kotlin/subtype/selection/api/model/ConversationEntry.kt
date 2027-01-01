@file:OptIn(ExperimentalSerializationApi::class)

package subtype.selection.api.model

import kotlin.OptIn
import kotlinx.serialization.DeserializationStrategy
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.Serializable
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.JsonContentPolymorphicSerializer
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.jsonObject

@Serializable(with = ConversationEntry.Companion::class)
public sealed interface ConversationEntry {
  public companion object : JsonContentPolymorphicSerializer<ConversationEntry>(ConversationEntry::class) {
    override fun selectDeserializer(element: JsonElement): DeserializationStrategy<ConversationEntry> {
      val discriminator = ((element as? JsonObject)?.get("type") as? JsonPrimitive)?.content
      if (discriminator == "message") {
        val keys = element.jsonObject.keys
        return when {
          listOf("type", "role", "parts", "id").all { it in keys } && (element.jsonObject["role"] as? JsonPrimitive)?.content == "assistant" -> AssistantMessage.serializer()
          listOf("type", "role", "content").all { it in keys } -> ShortMessage.serializer()
          else -> UserMessage.serializer()
        }
      }
      return when (discriminator) {
        "function_call" -> FunctionCall.serializer()
        "item_reference" -> ItemReference.serializer()
        else -> throw SerializationException("Unknown value of type: " + discriminator)
      }
    }
  }
}
