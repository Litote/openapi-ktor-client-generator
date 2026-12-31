@file:OptIn(ExperimentalSerializationApi::class)

package any.of.api.model

import kotlin.OptIn
import kotlinx.serialization.DeserializationStrategy
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonContentPolymorphicSerializer
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject

@Serializable(with = ChargeDetailsOwner.Companion::class)
public sealed interface ChargeDetailsOwner {
  public companion object : JsonContentPolymorphicSerializer<ChargeDetailsOwner>(ChargeDetailsOwner::class) {
    override fun selectDeserializer(element: JsonElement): DeserializationStrategy<ChargeDetailsOwner> {
      val keys = (element as? JsonObject)?.keys ?: emptySet()
      return when {
        listOf("last4").all { it in keys } -> Card.serializer()
        else -> Customer.serializer()
      }
    }
  }
}
