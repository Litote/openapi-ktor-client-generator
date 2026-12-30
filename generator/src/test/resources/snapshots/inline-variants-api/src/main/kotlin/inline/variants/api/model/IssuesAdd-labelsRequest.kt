@file:OptIn(ExperimentalSerializationApi::class)

package `inline`.variants.api.model

import kotlin.OptIn
import kotlin.String
import kotlin.collections.List
import kotlin.jvm.JvmInline
import kotlinx.serialization.DeserializationStrategy
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonContentPolymorphicSerializer
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonPrimitive

@Serializable(with = `IssuesAdd-labelsRequest`.Companion::class)
public sealed interface `IssuesAdd-labelsRequest` {
  @Serializable
  @JvmInline
  public value class ArrayValue(
    public val `value`: List<String>,
  ) : `IssuesAdd-labelsRequest`

  @Serializable
  @JvmInline
  public value class StringValue(
    public val `value`: String,
  ) : `IssuesAdd-labelsRequest`

  public companion object : JsonContentPolymorphicSerializer<`IssuesAdd-labelsRequest`>(`IssuesAdd-labelsRequest`::class) {
    override fun selectDeserializer(element: JsonElement): DeserializationStrategy<`IssuesAdd-labelsRequest`> = when {
      element is JsonArray -> ArrayValue.serializer()
      element is JsonPrimitive && element.isString -> StringValue.serializer()
      else -> IssuesAddLabelsRequestLabels.serializer()
    }
  }
}
