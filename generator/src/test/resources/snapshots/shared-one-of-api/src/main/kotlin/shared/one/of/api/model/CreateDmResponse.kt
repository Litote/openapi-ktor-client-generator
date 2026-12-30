@file:OptIn(ExperimentalSerializationApi::class)

package shared.one.of.api.model

import kotlin.OptIn
import kotlinx.serialization.DeserializationStrategy
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonContentPolymorphicSerializer
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject

@Serializable(with = CreateDmResponse.Companion::class)
public sealed interface CreateDmResponse {
  public companion object : JsonContentPolymorphicSerializer<CreateDmResponse>(CreateDmResponse::class) {
    override fun selectDeserializer(element: JsonElement): DeserializationStrategy<CreateDmResponse> {
      val keys = (element as? JsonObject)?.keys ?: emptySet()
      return when {
        listOf("id", "recipient").all { it in keys } -> DmChannel.serializer()
        else -> GroupChannel.serializer()
      }
    }
  }
}
