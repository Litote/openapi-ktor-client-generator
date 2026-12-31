@file:OptIn(ExperimentalSerializationApi::class)

package any.of.api.model

import kotlin.OptIn
import kotlin.String
import kotlin.jvm.JvmInline
import kotlinx.serialization.DeserializationStrategy
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonContentPolymorphicSerializer
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonPrimitive

@Serializable(with = ChargeRefunds.Companion::class)
public sealed interface ChargeRefunds {
  @Serializable
  @JvmInline
  public value class StringValue(
    public val `value`: String,
  ) : ChargeRefunds

  public companion object : JsonContentPolymorphicSerializer<ChargeRefunds>(ChargeRefunds::class) {
    override fun selectDeserializer(element: JsonElement): DeserializationStrategy<ChargeRefunds> = when {
      element is JsonPrimitive && element.isString -> StringValue.serializer()
      else -> Refund.serializer()
    }
  }
}
