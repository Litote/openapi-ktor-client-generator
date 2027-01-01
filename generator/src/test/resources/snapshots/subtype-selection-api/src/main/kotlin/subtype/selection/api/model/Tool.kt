@file:OptIn(ExperimentalSerializationApi::class)

package subtype.selection.api.model

import kotlin.OptIn
import kotlin.Pair
import kotlin.String
import kotlin.collections.Set
import kotlinx.serialization.DeserializationStrategy
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.Serializable
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.JsonContentPolymorphicSerializer
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull

@Serializable(with = Tool.Companion::class)
public sealed interface Tool {
  public companion object : JsonContentPolymorphicSerializer<Tool>(Tool::class) {
    override fun selectDeserializer(element: JsonElement): DeserializationStrategy<Tool> {
      val discriminator = ((element as? JsonObject)?.get("type") as? JsonPrimitive)?.contentOrNull
      if (discriminator == null) {
        val keys = (element as? JsonObject)?.keys ?: emptySet()
        val candidates = listOfNotNull<Pair<DeserializationStrategy<Tool>, Set<String>>>(
          (SearchTool.serializer() to setOf("type", "query")),
          (CodeTool.serializer() to setOf("type", "stream", "language")),
        )
        return candidates.maxByOrNull { candidate -> candidate.second.count { it in keys } }?.first ?: CodeTool.serializer()
      }
      return when (discriminator) {
        "search" -> SearchTool.serializer()
        "code" -> CodeTool.serializer()
        else -> throw SerializationException("Unknown value of type: " + discriminator)
      }
    }
  }
}
