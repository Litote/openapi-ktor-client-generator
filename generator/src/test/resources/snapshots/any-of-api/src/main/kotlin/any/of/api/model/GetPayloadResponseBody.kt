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

@Serializable(with = GetPayloadResponseBody.Companion::class)
public sealed interface GetPayloadResponseBody {
  @Serializable
  @JvmInline
  public value class ArrayValue(
    public val `value`: List<Customer>,
  ) : GetPayloadResponseBody

  public companion object : JsonContentPolymorphicSerializer<GetPayloadResponseBody>(GetPayloadResponseBody::class) {
    override fun selectDeserializer(element: JsonElement): DeserializationStrategy<GetPayloadResponseBody> = when {
      element is JsonArray -> ArrayValue.serializer()
      else -> Customer.serializer()
    }
  }
}
