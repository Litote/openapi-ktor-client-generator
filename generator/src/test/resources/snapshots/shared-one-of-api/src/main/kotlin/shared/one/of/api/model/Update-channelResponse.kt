@file:OptIn(ExperimentalSerializationApi::class)

package shared.one.of.api.model

import kotlin.OptIn
import kotlinx.serialization.DeserializationStrategy
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonContentPolymorphicSerializer
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject

@Serializable(with = `Update-channelResponse`.Companion::class)
public sealed interface `Update-channelResponse` {
  public companion object : JsonContentPolymorphicSerializer<`Update-channelResponse`>(`Update-channelResponse`::class) {
    override fun selectDeserializer(element: JsonElement): DeserializationStrategy<`Update-channelResponse`> {
      val keys = (element as? JsonObject)?.keys ?: emptySet()
      return when {
        listOf("id", "guild").all { it in keys } -> GuildChannel.serializer()
        listOf("id", "recipient").all { it in keys } -> DmChannel.serializer()
        else -> ThreadChannel.serializer()
      }
    }
  }
}
