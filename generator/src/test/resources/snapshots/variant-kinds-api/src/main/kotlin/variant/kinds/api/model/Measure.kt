@file:OptIn(ExperimentalSerializationApi::class)

package variant.kinds.api.model

import kotlin.Float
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
import kotlinx.serialization.json.longOrNull

@Serializable(with = Measure.Companion::class)
public sealed interface Measure {
  @Serializable
  @JvmInline
  public value class StringValue(
    public val `value`: String,
  ) : Measure

  @Serializable
  @JvmInline
  public value class NumberValue(
    public val `value`: Long,
  ) : Measure

  @Serializable
  @JvmInline
  public value class NumberValue2(
    public val `value`: Float,
  ) : Measure

  public companion object : JsonContentPolymorphicSerializer<Measure>(Measure::class) {
    override fun selectDeserializer(element: JsonElement): DeserializationStrategy<Measure> = when {
      element is JsonPrimitive && element.isString -> StringValue.serializer()
      element is JsonPrimitive && !element.isString && element.longOrNull != null -> NumberValue.serializer()
      element is JsonPrimitive && !element.isString && element.doubleOrNull != null -> NumberValue2.serializer()
      else -> throw SerializationException("Unexpected kind of JSON value")
    }
  }
}
