@file:OptIn(ExperimentalSerializationApi::class)

package several.types.api.model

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

@Serializable(with = IssueMilestone.Companion::class)
public sealed interface IssueMilestone {
  @Serializable
  @JvmInline
  public value class StringValue(
    public val `value`: String,
  ) : IssueMilestone

  @Serializable
  @JvmInline
  public value class NumberValue(
    public val `value`: Long,
  ) : IssueMilestone

  public companion object : JsonContentPolymorphicSerializer<IssueMilestone>(IssueMilestone::class) {
    override fun selectDeserializer(element: JsonElement): DeserializationStrategy<IssueMilestone> = when {
      element is JsonPrimitive && element.isString -> StringValue.serializer()
      element is JsonPrimitive && !element.isString && element.doubleOrNull != null -> NumberValue.serializer()
      else -> throw SerializationException("Unexpected kind of JSON value")
    }
  }
}
