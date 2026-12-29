@file:OptIn(ExperimentalSerializationApi::class)

package one.of.values.api.model

import kotlin.OptIn
import kotlin.collections.List
import kotlin.jvm.JvmInline
import kotlinx.serialization.DeserializationStrategy
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonContentPolymorphicSerializer
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject

@Serializable(with = `Get-contentResponse`.Companion::class)
public sealed interface `Get-contentResponse` {
  @Serializable
  @JvmInline
  public value class ContentDirectory(
    public val `value`: List<`content-file`>,
  ) : `Get-contentResponse`

  public companion object : JsonContentPolymorphicSerializer<`Get-contentResponse`>(`Get-contentResponse`::class) {
    override fun selectDeserializer(element: JsonElement): DeserializationStrategy<`Get-contentResponse`> {
      val keys = (element as? JsonObject)?.keys ?: emptySet()
      return when {
        element is JsonArray -> ContentDirectory.serializer()
        listOf("name", "size").all { it in keys } -> `content-file`.serializer()
        else -> `content-link`.serializer()
      }
    }
  }
}
