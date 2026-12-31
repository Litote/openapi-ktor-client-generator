@file:OptIn(ExperimentalSerializationApi::class)

package nested.all.of.api.model

import kotlin.OptIn
import kotlinx.serialization.DeserializationStrategy
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonContentPolymorphicSerializer
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject

@Serializable(with = Pair.Companion::class)
public sealed interface Pair {
  public companion object : JsonContentPolymorphicSerializer<Pair>(Pair::class) {
    override fun selectDeserializer(element: JsonElement): DeserializationStrategy<Pair> {
      val keys = (element as? JsonObject)?.keys ?: emptySet()
      return when {
        listOf("id", "origin", "comment", "status", "size").all { it in keys } -> Strict.serializer()
        else -> Child.serializer()
      }
    }
  }
}
