@file:OptIn(ExperimentalSerializationApi::class)

package one.of.values.api.model

import kotlin.Boolean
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
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.doubleOrNull

@Serializable(with = Scalar.Companion::class)
public sealed interface Scalar {
  @Serializable
  @JvmInline
  public value class Text(
    public val `value`: String,
  ) : Scalar

  @Serializable
  @JvmInline
  public value class Count(
    public val `value`: Long,
  ) : Scalar

  @Serializable
  @JvmInline
  public value class Flag(
    public val `value`: Boolean,
  ) : Scalar

  public companion object : JsonContentPolymorphicSerializer<Scalar>(Scalar::class) {
    override fun selectDeserializer(element: JsonElement): DeserializationStrategy<Scalar> = when {
      element is JsonPrimitive && element.isString -> Text.serializer()
      element is JsonPrimitive && !element.isString && element.doubleOrNull != null -> Count.serializer()
      element is JsonPrimitive && !element.isString && element.booleanOrNull != null -> Flag.serializer()
      else -> throw SerializationException("Unexpected kind of JSON value")
    }
  }
}
