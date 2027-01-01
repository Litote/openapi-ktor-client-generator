@file:OptIn(ExperimentalSerializationApi::class)

package shared.properties.api.model

import kotlin.OptIn
import kotlinx.serialization.DeserializationStrategy
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonContentPolymorphicSerializer
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject

@Serializable(with = HolderPayment.Companion::class)
public sealed interface HolderPayment {
  public companion object : JsonContentPolymorphicSerializer<HolderPayment>(HolderPayment::class) {
    override fun selectDeserializer(element: JsonElement): DeserializationStrategy<HolderPayment> {
      val keys = (element as? JsonObject)?.keys ?: emptySet()
      return when {
        listOf("number", "amount").all { it in keys } -> HolderPaymentCard.serializer()
        else -> HolderPaymentIban.serializer()
      }
    }
  }
}
