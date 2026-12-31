@file:OptIn(ExperimentalSerializationApi::class)

package any.of.api.model

import kotlin.OptIn
import kotlinx.serialization.DeserializationStrategy
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonContentPolymorphicSerializer
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.jsonObject

@Serializable(with = Change.Companion::class)
public sealed interface Change {
  public companion object : JsonContentPolymorphicSerializer<Change>(Change::class) {
    override fun selectDeserializer(element: JsonElement): DeserializationStrategy<Change> {
      val keys = (element as? JsonObject)?.keys ?: emptySet()
      return when {
        listOf("type").all { it in keys } && (element.jsonObject["type"] as? JsonPrimitive)?.content == "created" -> Created.serializer()
        else -> Removed.serializer()
      }
    }
  }
}
