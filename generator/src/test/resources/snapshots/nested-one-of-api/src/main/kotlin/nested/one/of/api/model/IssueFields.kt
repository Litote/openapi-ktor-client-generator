@file:OptIn(ExperimentalSerializationApi::class)

package nested.one.of.api.model

import kotlin.Boolean
import kotlin.OptIn
import kotlin.String
import kotlin.collections.List
import kotlin.jvm.JvmInline
import kotlinx.serialization.DeserializationStrategy
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.Serializable
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonContentPolymorphicSerializer
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull

@Serializable(with = IssueFields.Companion::class)
public sealed interface IssueFields {
  @Serializable
  @JvmInline
  public value class StringValue(
    public val `value`: String,
  ) : IssueFields

  @Serializable
  @JvmInline
  public value class BooleanValue(
    public val `value`: Boolean,
  ) : IssueFields

  @Serializable
  @JvmInline
  public value class ArrayValue(
    public val `value`: List<String>,
  ) : IssueFields

  public companion object : JsonContentPolymorphicSerializer<IssueFields>(IssueFields::class) {
    override fun selectDeserializer(element: JsonElement): DeserializationStrategy<IssueFields> = when {
      element is JsonPrimitive && element.isString -> StringValue.serializer()
      element is JsonPrimitive && !element.isString && element.booleanOrNull != null -> BooleanValue.serializer()
      element is JsonArray -> ArrayValue.serializer()
      else -> throw SerializationException("Unexpected kind of JSON value")
    }
  }
}
