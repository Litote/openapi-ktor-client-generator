@file:OptIn(ExperimentalSerializationApi::class)

package `inline`.variants.api.model

import kotlin.OptIn
import kotlinx.serialization.DeserializationStrategy
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonContentPolymorphicSerializer
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.jsonObject

@Serializable(with = Event.Companion::class)
public sealed interface Event {
  public companion object : JsonContentPolymorphicSerializer<Event>(Event::class) {
    override fun selectDeserializer(element: JsonElement): DeserializationStrategy<Event> {
      val keys = (element as? JsonObject)?.keys ?: emptySet()
      return when {
        listOf("event", "data").all { it in keys } && (element.jsonObject["event"] as? JsonPrimitive)?.content == "label.created" -> EventLabelCreated.serializer()
        else -> EventLabelDeleted.serializer()
      }
    }
  }
}
