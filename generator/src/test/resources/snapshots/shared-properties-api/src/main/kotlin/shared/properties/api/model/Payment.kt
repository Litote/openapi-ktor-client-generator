@file:OptIn(ExperimentalSerializationApi::class)

package shared.properties.api.model

import kotlin.OptIn
import kotlinx.serialization.DeserializationStrategy
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonContentPolymorphicSerializer
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject

@Serializable(with = Payment.Companion::class)
public sealed interface Payment {
  public companion object : JsonContentPolymorphicSerializer<Payment>(Payment::class) {
    override fun selectDeserializer(element: JsonElement): DeserializationStrategy<Payment> {
      val keys = (element as? JsonObject)?.keys ?: emptySet()
      return when {
        listOf("number", "amount").all { it in keys } -> PaymentCard.serializer()
        else -> PaymentIban.serializer()
      }
    }
  }
}
