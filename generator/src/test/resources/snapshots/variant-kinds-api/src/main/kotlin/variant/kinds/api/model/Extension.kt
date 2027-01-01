@file:OptIn(ExperimentalSerializationApi::class)

package variant.kinds.api.model

import kotlin.Long
import kotlin.OptIn
import kotlin.String
import kotlin.jvm.JvmInline
import kotlinx.serialization.DeserializationStrategy
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.Serializable
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.JsonContentPolymorphicSerializer
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.doubleOrNull

@Serializable(with = Extension.Companion::class)
public sealed interface Extension {
  @Serializable
  @JvmInline
  public value class StringValue(
    public val `value`: ExtensionStringValue,
  ) : Extension

  @Serializable
  @JvmInline
  public value class StringValue2(
    public val `value`: String,
  ) : Extension

  @Serializable
  @JvmInline
  public value class NumberValue(
    public val `value`: Long,
  ) : Extension

  public companion object : JsonContentPolymorphicSerializer<Extension>(Extension::class) {
    override fun selectDeserializer(element: JsonElement): DeserializationStrategy<Extension> = when {
      element is JsonPrimitive && element.isString && element.content in setOf("none") -> StringValue.serializer()
      element is JsonPrimitive && element.isString -> StringValue2.serializer()
      element is JsonPrimitive && !element.isString && element.doubleOrNull != null -> NumberValue.serializer()
      else -> throw SerializationException("Unexpected kind of JSON value")
    }
  }
}
