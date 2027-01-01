@file:OptIn(ExperimentalSerializationApi::class)

package variant.kinds.api.model

import kotlin.Boolean
import kotlin.Double
import kotlin.Int
import kotlin.OptIn
import kotlin.jvm.JvmInline
import kotlinx.serialization.DeserializationStrategy
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.Serializable
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.JsonContentPolymorphicSerializer
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.doubleOrNull
import kotlinx.serialization.json.intOrNull

@Serializable(with = Ratio.Companion::class)
public sealed interface Ratio {
  @Serializable
  @JvmInline
  public value class NumberValue(
    public val `value`: Double,
  ) : Ratio

  @Serializable
  @JvmInline
  public value class NumberValue2(
    public val `value`: Int,
  ) : Ratio

  @Serializable
  @JvmInline
  public value class BooleanValue(
    public val `value`: Boolean,
  ) : Ratio

  public companion object : JsonContentPolymorphicSerializer<Ratio>(Ratio::class) {
    override fun selectDeserializer(element: JsonElement): DeserializationStrategy<Ratio> = when {
      element is JsonPrimitive && !element.isString && element.intOrNull != null -> NumberValue2.serializer()
      element is JsonPrimitive && !element.isString && element.doubleOrNull != null -> NumberValue.serializer()
      element is JsonPrimitive && !element.isString && element.booleanOrNull != null -> BooleanValue.serializer()
      else -> throw SerializationException("Unexpected kind of JSON value")
    }
  }
}
