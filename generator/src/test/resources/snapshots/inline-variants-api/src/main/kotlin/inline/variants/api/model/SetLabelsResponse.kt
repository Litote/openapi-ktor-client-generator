@file:OptIn(ExperimentalSerializationApi::class)

package `inline`.variants.api.model

import kotlin.OptIn
import kotlin.collections.List
import kotlin.jvm.JvmInline
import kotlinx.serialization.DeserializationStrategy
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonContentPolymorphicSerializer
import kotlinx.serialization.json.JsonElement

@Serializable(with = SetLabelsResponse.Companion::class)
public sealed interface SetLabelsResponse {
  @Serializable
  @JvmInline
  public value class ArrayValue(
    public val `value`: List<Label>,
  ) : SetLabelsResponse

  public companion object : JsonContentPolymorphicSerializer<SetLabelsResponse>(SetLabelsResponse::class) {
    override fun selectDeserializer(element: JsonElement): DeserializationStrategy<SetLabelsResponse> = when {
      element is JsonArray -> ArrayValue.serializer()
      else -> Label.serializer()
    }
  }
}
