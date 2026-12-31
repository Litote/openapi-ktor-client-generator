@file:OptIn(ExperimentalSerializationApi::class)

package `null`.items.api.model

import kotlin.OptIn
import kotlinx.serialization.DeserializationStrategy
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonContentPolymorphicSerializer
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject

@Serializable(with = Event.Companion::class)
public sealed interface Event {
  public companion object : JsonContentPolymorphicSerializer<Event>(Event::class) {
    override fun selectDeserializer(element: JsonElement): DeserializationStrategy<Event> {
      val keys = (element as? JsonObject)?.keys ?: emptySet()
      return when {
        listOf("author").all { it in keys } -> Created.serializer()
        else -> Deleted.serializer()
      }
    }
  }
}
