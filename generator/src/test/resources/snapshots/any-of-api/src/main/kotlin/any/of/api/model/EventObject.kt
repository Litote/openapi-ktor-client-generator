@file:OptIn(ExperimentalSerializationApi::class)

package any.of.api.model

import kotlin.OptIn
import kotlinx.serialization.DeserializationStrategy
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonContentPolymorphicSerializer
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject

@Serializable(with = EventObject.Companion::class)
public sealed interface EventObject {
  public companion object : JsonContentPolymorphicSerializer<EventObject>(EventObject::class) {
    override fun selectDeserializer(element: JsonElement): DeserializationStrategy<EventObject> {
      val keys = (element as? JsonObject)?.keys ?: emptySet()
      return when {
        listOf("id", "customer").all { it in keys } -> Charge.serializer()
        else -> Customer.serializer()
      }
    }
  }
}
