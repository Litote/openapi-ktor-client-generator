@file:OptIn(ExperimentalSerializationApi::class)

package nested.one.of.api.model

import kotlin.Int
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

@Serializable(with = GetInlineResponseBodyValue.Companion::class)
public sealed interface GetInlineResponseBodyValue {
  @Serializable
  @JvmInline
  public value class StringValue(
    public val `value`: String,
  ) : GetInlineResponseBodyValue

  @Serializable
  @JvmInline
  public value class NumberValue(
    public val `value`: Int,
  ) : GetInlineResponseBodyValue

  public companion object : JsonContentPolymorphicSerializer<GetInlineResponseBodyValue>(GetInlineResponseBodyValue::class) {
    override fun selectDeserializer(element: JsonElement): DeserializationStrategy<GetInlineResponseBodyValue> = when {
      element is JsonPrimitive && element.isString -> StringValue.serializer()
      element is JsonPrimitive && !element.isString && element.doubleOrNull != null -> NumberValue.serializer()
      else -> throw SerializationException("Unexpected kind of JSON value")
    }
  }
}
