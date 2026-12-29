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

@Serializable(with = Rule.Companion::class)
public sealed interface Rule : Item {
  public companion object : JsonContentPolymorphicSerializer<Rule>(Rule::class) {
    override fun selectDeserializer(element: JsonElement): DeserializationStrategy<Rule> {
      val keys = (element as? JsonObject)?.keys ?: emptySet()
      return when {
        listOf("type", "pattern").all { it in keys } && (element.jsonObject["type"] as? JsonPrimitive)?.content == "name_pattern" -> NamePattern.serializer()
        listOf("type").all { it in keys } && (element.jsonObject["type"] as? JsonPrimitive)?.content == "creation" -> Creation.serializer()
        else -> Deletion.serializer()
      }
    }
  }
}
