@file:OptIn(ExperimentalSerializationApi::class)

package subtype.selection.api.model

import kotlin.Long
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
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.doubleOrNull

@Serializable(with = SetLabelsRequest.Companion::class)
public sealed interface SetLabelsRequest {
  @Serializable
  @JvmInline
  public value class LabelNames(
    public val `value`: List<String>,
  ) : SetLabelsRequest

  @Serializable
  @JvmInline
  public value class Labels(
    public val `value`: List<Label>,
  ) : SetLabelsRequest

  @Serializable
  @JvmInline
  public value class LabelIds(
    public val `value`: List<Long>,
  ) : SetLabelsRequest

  @Serializable
  @JvmInline
  public value class StringValue(
    public val `value`: String,
  ) : SetLabelsRequest

  public companion object : JsonContentPolymorphicSerializer<SetLabelsRequest>(SetLabelsRequest::class) {
    override fun selectDeserializer(element: JsonElement): DeserializationStrategy<SetLabelsRequest> = when {
      (element as? JsonArray)?.firstOrNull() is JsonObject -> Labels.serializer()
      ((element as? JsonArray)?.firstOrNull() as? JsonPrimitive)?.takeIf { !it.isString }?.doubleOrNull != null -> LabelIds.serializer()
      element is JsonArray -> LabelNames.serializer()
      element is JsonPrimitive && element.isString -> StringValue.serializer()
      else -> throw SerializationException("Unexpected kind of JSON value")
    }
  }
}
