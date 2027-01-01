@file:OptIn(ExperimentalSerializationApi::class)

package shared.properties.api.model

import kotlin.OptIn
import kotlinx.serialization.DeserializationStrategy
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonContentPolymorphicSerializer
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject

@Serializable(with = Animal.Companion::class)
public sealed interface Animal {
  public companion object : JsonContentPolymorphicSerializer<Animal>(Animal::class) {
    override fun selectDeserializer(element: JsonElement): DeserializationStrategy<Animal> {
      val keys = (element as? JsonObject)?.keys ?: emptySet()
      return when {
        listOf("lives", "claws", "name").all { it in keys } -> FelineCat.serializer()
        listOf("mane", "claws", "name").all { it in keys } -> Lion.serializer()
        else -> AnimalDog.serializer()
      }
    }
  }
}
