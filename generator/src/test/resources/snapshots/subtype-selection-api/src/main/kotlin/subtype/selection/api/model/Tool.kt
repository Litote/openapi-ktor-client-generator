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

@Serializable(with = Tool.Companion::class)
public sealed interface Tool {
  public companion object : JsonContentPolymorphicSerializer<Tool>(Tool::class) {
    override fun selectDeserializer(element: JsonElement): DeserializationStrategy<Tool> {
      val discriminator = ((element as? JsonObject)?.get("type") as? JsonPrimitive)?.content
      return when (discriminator) {
        "search" -> SearchTool.serializer()
        "code" -> CodeTool.serializer()
        else -> throw SerializationException("Unknown value of type: " + discriminator)
      }
    }
  }
}
