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

@Serializable(with = Item.Companion::class)
public sealed interface Item {
  public companion object : JsonContentPolymorphicSerializer<Item>(Item::class) {
    override fun selectDeserializer(element: JsonElement): DeserializationStrategy<Item> {
      val keys = (element as? JsonObject)?.keys ?: emptySet()
      return when {
        listOf("type", "pattern").all { it in keys } && (element.jsonObject["type"] as? JsonPrimitive)?.content == "name_pattern" -> NamePattern.serializer()
        listOf("type").all { it in keys } && (element.jsonObject["type"] as? JsonPrimitive)?.content == "creation" -> Creation.serializer()
        listOf("type").all { it in keys } && (element.jsonObject["type"] as? JsonPrimitive)?.content == "deletion" -> Deletion.serializer()
        else -> Note.serializer()
      }
    }
  }
}
