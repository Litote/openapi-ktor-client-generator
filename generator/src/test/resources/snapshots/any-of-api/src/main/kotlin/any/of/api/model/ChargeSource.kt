@file:OptIn(ExperimentalSerializationApi::class)

package any.of.api.model

import kotlin.OptIn
import kotlinx.serialization.DeserializationStrategy
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonContentPolymorphicSerializer
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject

@Serializable(with = ChargeSource.Companion::class)
public sealed interface ChargeSource {
  public companion object : JsonContentPolymorphicSerializer<ChargeSource>(ChargeSource::class) {
    override fun selectDeserializer(element: JsonElement): DeserializationStrategy<ChargeSource> {
      val keys = (element as? JsonObject)?.keys ?: emptySet()
      return when {
        listOf("last4").all { it in keys } -> Card.serializer()
        else -> Account.serializer()
      }
    }
  }
}
