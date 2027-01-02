@file:OptIn(ExperimentalSerializationApi::class)

package explicit.`null`.api.model

import kotlin.OptIn
import kotlinx.serialization.DeserializationStrategy
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonContentPolymorphicSerializer
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject

@Serializable(with = PaymentUpdate.Companion::class)
public sealed interface PaymentUpdate {
  public companion object : JsonContentPolymorphicSerializer<PaymentUpdate>(PaymentUpdate::class) {
    override fun selectDeserializer(element: JsonElement): DeserializationStrategy<PaymentUpdate> {
      val keys = (element as? JsonObject)?.keys ?: emptySet()
      return when {
        listOf("card", "reason").all { it in keys } -> CardUpdate.serializer()
        else -> BankUpdate.serializer()
      }
    }
  }
}
