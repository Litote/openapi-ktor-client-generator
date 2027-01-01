@file:OptIn(ExperimentalSerializationApi::class)

package shared.properties.api.model

import kotlin.OptIn
import kotlinx.serialization.DeserializationStrategy
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.Serializable
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.JsonContentPolymorphicSerializer
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive

@Serializable(with = Shape.Companion::class)
public sealed interface Shape {
  public companion object : JsonContentPolymorphicSerializer<Shape>(Shape::class) {
    override fun selectDeserializer(element: JsonElement): DeserializationStrategy<Shape> {
      val discriminator = ((element as? JsonObject)?.get("kind") as? JsonPrimitive)?.content
      return when (discriminator) {
        "circle" -> ShapeCircle.serializer()
        "square" -> ShapeSquare.serializer()
        else -> throw SerializationException("Unknown value of kind: " + discriminator)
      }
    }
  }
}
