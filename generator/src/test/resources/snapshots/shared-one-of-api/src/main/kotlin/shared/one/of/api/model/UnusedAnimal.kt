@file:OptIn(ExperimentalSerializationApi::class)

package shared.one.of.api.model

import kotlin.OptIn
import kotlinx.serialization.DeserializationStrategy
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonContentPolymorphicSerializer
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject

@Serializable(with = UnusedAnimal.Companion::class)
public sealed interface UnusedAnimal {
  public companion object : JsonContentPolymorphicSerializer<UnusedAnimal>(UnusedAnimal::class) {
    override fun selectDeserializer(element: JsonElement): DeserializationStrategy<UnusedAnimal> {
      val keys = (element as? JsonObject)?.keys ?: emptySet()
      return when {
        listOf("lives").all { it in keys } -> Cat.serializer()
        else -> Dog.serializer()
      }
    }
  }
}
