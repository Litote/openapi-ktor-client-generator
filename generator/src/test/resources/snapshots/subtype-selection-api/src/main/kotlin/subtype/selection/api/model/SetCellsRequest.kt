@file:OptIn(ExperimentalSerializationApi::class)

package subtype.selection.api.model

import kotlin.Boolean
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
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.doubleOrNull

@Serializable(with = SetCellsRequest.Companion::class)
public sealed interface SetCellsRequest {
  @Serializable
  @JvmInline
  public value class Labels(
    public val `value`: List<Label>,
  ) : SetCellsRequest

  @Serializable
  @JvmInline
  public value class LabelNames(
    public val `value`: List<String>,
  ) : SetCellsRequest

  @Serializable
  @JvmInline
  public value class Flags(
    public val `value`: List<Boolean>,
  ) : SetCellsRequest

  @Serializable
  @JvmInline
  public value class Rows(
    public val `value`: List<List<String>>,
  ) : SetCellsRequest

  @Serializable
  @JvmInline
  public value class LabelIds(
    public val `value`: List<Long>,
  ) : SetCellsRequest

  public companion object : JsonContentPolymorphicSerializer<SetCellsRequest>(SetCellsRequest::class) {
    override fun selectDeserializer(element: JsonElement): DeserializationStrategy<SetCellsRequest> = when {
      ((element as? JsonArray)?.firstOrNull() as? JsonPrimitive)?.isString == true -> LabelNames.serializer()
      ((element as? JsonArray)?.firstOrNull() as? JsonPrimitive)?.takeIf { !it.isString }?.booleanOrNull != null -> Flags.serializer()
      (element as? JsonArray)?.firstOrNull() is JsonArray -> Rows.serializer()
      ((element as? JsonArray)?.firstOrNull() as? JsonPrimitive)?.takeIf { !it.isString }?.doubleOrNull != null -> LabelIds.serializer()
      element is JsonArray -> Labels.serializer()
      else -> throw SerializationException("Unexpected kind of JSON value")
    }
  }
}
