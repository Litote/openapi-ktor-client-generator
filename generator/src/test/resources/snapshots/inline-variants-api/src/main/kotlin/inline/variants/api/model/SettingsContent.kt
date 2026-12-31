@file:OptIn(ExperimentalSerializationApi::class)

package `inline`.variants.api.model

import kotlin.OptIn
import kotlin.String
import kotlin.jvm.JvmInline
import kotlinx.serialization.DeserializationStrategy
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonContentPolymorphicSerializer
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonPrimitive

@Serializable(with = SettingsContent.Companion::class)
public sealed interface SettingsContent {
  @Serializable
  @JvmInline
  public value class StringValue(
    public val `value`: String,
  ) : SettingsContent

  public companion object : JsonContentPolymorphicSerializer<SettingsContent>(SettingsContent::class) {
    override fun selectDeserializer(element: JsonElement): DeserializationStrategy<SettingsContent> = when {
      element is JsonPrimitive && element.isString -> StringValue.serializer()
      else -> Label.serializer()
    }
  }
}
