@file:OptIn(ExperimentalSerializationApi::class)

package any.of.api.model

import kotlin.OptIn
import kotlin.collections.List
import kotlin.jvm.JvmInline
import kotlinx.serialization.DeserializationStrategy
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonContentPolymorphicSerializer
import kotlinx.serialization.json.JsonElement

@Serializable(with = SetPayloadRequestBody.Companion::class)
public sealed interface SetPayloadRequestBody {
  @Serializable
  @JvmInline
  public value class ArrayValue(
    public val `value`: List<Customer>,
  ) : SetPayloadRequestBody

  public companion object : JsonContentPolymorphicSerializer<SetPayloadRequestBody>(SetPayloadRequestBody::class) {
    override fun selectDeserializer(element: JsonElement): DeserializationStrategy<SetPayloadRequestBody> = when {
      element is JsonArray -> ArrayValue.serializer()
      else -> Customer.serializer()
    }
  }
}
