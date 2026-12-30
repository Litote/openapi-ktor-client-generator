@file:OptIn(ExperimentalSerializationApi::class)

package invalid.names.api.model

import kotlin.OptIn
import kotlinx.serialization.DeserializationStrategy
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonContentPolymorphicSerializer
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject

@Serializable(with = AlertsAnyResponse.Companion::class)
public sealed interface AlertsAnyResponse {
  public companion object : JsonContentPolymorphicSerializer<AlertsAnyResponse>(AlertsAnyResponse::class) {
    override fun selectDeserializer(element: JsonElement): DeserializationStrategy<AlertsAnyResponse> {
      val keys = (element as? JsonObject)?.keys ?: emptySet()
      return when {
        listOf("label", "size").all { it in keys } -> Plain.serializer()
        else -> BillingAlert_2.serializer()
      }
    }
  }
}
