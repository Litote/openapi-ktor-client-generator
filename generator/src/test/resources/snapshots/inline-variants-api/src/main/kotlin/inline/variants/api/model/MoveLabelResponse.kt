@file:OptIn(ExperimentalSerializationApi::class)

package `inline`.variants.api.model

import kotlin.Double
import kotlin.OptIn
import kotlin.String
import kotlin.jvm.JvmInline
import kotlinx.serialization.DeserializationStrategy
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonContentPolymorphicSerializer
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.doubleOrNull

@Serializable(with = MoveLabelResponse.Companion::class)
public sealed interface MoveLabelResponse {
  @Serializable
  @JvmInline
  public value class MoveResultResponseNumberValue(
    public val `value`: Double,
  ) : MoveLabelResponse

  @Serializable
  @JvmInline
  public value class MoveResultResponseStringValue(
    public val `value`: String,
  ) : MoveLabelResponse

  public companion object : JsonContentPolymorphicSerializer<MoveLabelResponse>(MoveLabelResponse::class) {
    override fun selectDeserializer(element: JsonElement): DeserializationStrategy<MoveLabelResponse> = when {
      element is JsonPrimitive && !element.isString && element.doubleOrNull != null -> MoveResultResponseNumberValue.serializer()
      element is JsonPrimitive && element.isString -> MoveResultResponseStringValue.serializer()
      else -> MoveResultResponsePosition.serializer()
    }
  }
}
