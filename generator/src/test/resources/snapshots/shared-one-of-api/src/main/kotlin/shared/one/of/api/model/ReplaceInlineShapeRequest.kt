@file:OptIn(ExperimentalSerializationApi::class)

package shared.one.of.api.model

import kotlin.OptIn
import kotlinx.serialization.DeserializationStrategy
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonContentPolymorphicSerializer
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject

@Serializable(with = ReplaceInlineShapeRequest.Companion::class)
public sealed interface ReplaceInlineShapeRequest {
  public companion object : JsonContentPolymorphicSerializer<ReplaceInlineShapeRequest>(ReplaceInlineShapeRequest::class) {
    override fun selectDeserializer(element: JsonElement): DeserializationStrategy<ReplaceInlineShapeRequest> {
      val keys = (element as? JsonObject)?.keys ?: emptySet()
      return when {
        listOf("radius").all { it in keys } -> Circle.serializer()
        else -> Square.serializer()
      }
    }
  }
}
