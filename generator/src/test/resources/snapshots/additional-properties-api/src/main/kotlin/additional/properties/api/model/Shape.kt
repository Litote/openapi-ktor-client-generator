@file:OptIn(ExperimentalSerializationApi::class)

package additional.properties.api.model

import kotlin.OptIn
import kotlinx.serialization.DeserializationStrategy
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonContentPolymorphicSerializer
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject

@Serializable(with = Shape.Companion::class)
public sealed interface Shape {
  public companion object : JsonContentPolymorphicSerializer<Shape>(Shape::class) {
    override fun selectDeserializer(element: JsonElement): DeserializationStrategy<Shape> {
      val keys = (element as? JsonObject)?.keys ?: emptySet()
      return when {
        listOf("radius").all { it in keys } -> Circle.serializer()
        listOf("side").all { it in keys } -> Square.serializer()
        else -> AnyShape.serializer()
      }
    }
  }
}
