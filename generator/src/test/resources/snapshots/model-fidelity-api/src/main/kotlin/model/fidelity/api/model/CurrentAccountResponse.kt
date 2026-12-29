@file:OptIn(ExperimentalSerializationApi::class)

package model.fidelity.api.model

import kotlin.OptIn
import kotlinx.serialization.DeserializationStrategy
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonContentPolymorphicSerializer
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject

@Serializable(with = CurrentAccountResponse.Companion::class)
public sealed interface CurrentAccountResponse {
  public companion object : JsonContentPolymorphicSerializer<CurrentAccountResponse>(CurrentAccountResponse::class) {
    override fun selectDeserializer(element: JsonElement): DeserializationStrategy<CurrentAccountResponse> {
      val keys = (element as? JsonObject)?.keys ?: emptySet()
      return when {
        listOf("id", "name").all { it in keys } -> Account.serializer()
        else -> Guest.serializer()
      }
    }
  }
}
