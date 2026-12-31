@file:OptIn(ExperimentalSerializationApi::class)

package any.of.api.model

import kotlin.OptIn
import kotlinx.serialization.DeserializationStrategy
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonContentPolymorphicSerializer
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject

@Serializable(with = OptionalMethodValue.Companion::class)
public sealed interface OptionalMethodValue {
  public companion object : JsonContentPolymorphicSerializer<OptionalMethodValue>(OptionalMethodValue::class) {
    override fun selectDeserializer(element: JsonElement): DeserializationStrategy<OptionalMethodValue> {
      val keys = (element as? JsonObject)?.keys ?: emptySet()
      return when {
        listOf("last4").all { it in keys } -> Card.serializer()
        else -> Account.serializer()
      }
    }
  }
}
