@file:OptIn(ExperimentalSerializationApi::class)

package request.one.of.api.model

import kotlin.OptIn
import kotlinx.serialization.DeserializationStrategy
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.Serializable
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.JsonContentPolymorphicSerializer
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive

@Serializable(with = Pet.Companion::class)
public sealed interface Pet {
  public companion object : JsonContentPolymorphicSerializer<Pet>(Pet::class) {
    override fun selectDeserializer(element: JsonElement): DeserializationStrategy<Pet> {
      val discriminator = ((element as? JsonObject)?.get("petType") as? JsonPrimitive)?.content
      return when (discriminator) {
        "cat" -> Cat.serializer()
        "dog" -> Dog.serializer()
        else -> throw SerializationException("Unknown value of petType: " + discriminator)
      }
    }
  }
}
