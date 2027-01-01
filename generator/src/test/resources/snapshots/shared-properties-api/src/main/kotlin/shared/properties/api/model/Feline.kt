@file:OptIn(ExperimentalSerializationApi::class)

package shared.properties.api.model

import kotlin.OptIn
import kotlinx.serialization.DeserializationStrategy
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonContentPolymorphicSerializer
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject

@Serializable(with = Feline.Companion::class)
public sealed interface Feline : Animal {
  public companion object : JsonContentPolymorphicSerializer<Feline>(Feline::class) {
    override fun selectDeserializer(element: JsonElement): DeserializationStrategy<Feline> {
      val keys = (element as? JsonObject)?.keys ?: emptySet()
      return when {
        listOf("lives", "claws", "name").all { it in keys } -> FelineCat.serializer()
        else -> Lion.serializer()
      }
    }
  }
}
