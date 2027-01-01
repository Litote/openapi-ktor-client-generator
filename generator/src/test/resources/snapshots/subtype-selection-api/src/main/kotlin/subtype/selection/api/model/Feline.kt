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

@Serializable(with = Feline.Companion::class)
public sealed interface Feline : Animal {
  public companion object : JsonContentPolymorphicSerializer<Feline>(Feline::class) {
    override fun selectDeserializer(element: JsonElement): DeserializationStrategy<Feline> {
      val discriminator = ((element as? JsonObject)?.get("species") as? JsonPrimitive)?.content
      return when (discriminator) {
        "cat" -> Cat.serializer()
        "lion" -> Lion.serializer()
        else -> throw SerializationException("Unknown value of species: " + discriminator)
      }
    }
  }
}
