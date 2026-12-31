@file:OptIn(ExperimentalSerializationApi::class)

package any.of.api.model

import kotlin.OptIn
import kotlinx.serialization.DeserializationStrategy
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonContentPolymorphicSerializer
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject

@Serializable(with = PaymentResponseBody.Companion::class)
public sealed interface PaymentResponseBody {
  public companion object : JsonContentPolymorphicSerializer<PaymentResponseBody>(PaymentResponseBody::class) {
    override fun selectDeserializer(element: JsonElement): DeserializationStrategy<PaymentResponseBody> {
      val keys = (element as? JsonObject)?.keys ?: emptySet()
      return when {
        listOf("last4").all { it in keys } -> Card.serializer()
        else -> Account.serializer()
      }
    }
  }
}
