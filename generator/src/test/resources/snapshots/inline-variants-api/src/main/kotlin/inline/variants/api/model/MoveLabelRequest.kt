@file:OptIn(ExperimentalSerializationApi::class)

package `inline`.variants.api.model

import kotlin.Boolean
import kotlin.OptIn
import kotlin.jvm.JvmInline
import kotlinx.serialization.DeserializationStrategy
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonContentPolymorphicSerializer
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull

@Serializable(with = MoveLabelRequest.Companion::class)
public sealed interface MoveLabelRequest {
  @Serializable
  @JvmInline
  public value class MoveBodyRequestBooleanValue(
    public val `value`: Boolean,
  ) : MoveLabelRequest

  public companion object : JsonContentPolymorphicSerializer<MoveLabelRequest>(MoveLabelRequest::class) {
    override fun selectDeserializer(element: JsonElement): DeserializationStrategy<MoveLabelRequest> = when {
      element is JsonPrimitive && !element.isString && element.booleanOrNull != null -> MoveBodyRequestBooleanValue.serializer()
      else -> MoveBodyRequestPosition.serializer()
    }
  }
}
