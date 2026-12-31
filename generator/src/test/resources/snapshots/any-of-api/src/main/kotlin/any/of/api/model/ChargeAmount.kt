@file:OptIn(ExperimentalSerializationApi::class)

package any.of.api.model

import kotlin.Int
import kotlin.OptIn
import kotlin.jvm.JvmInline
import kotlinx.serialization.DeserializationStrategy
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonContentPolymorphicSerializer
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.doubleOrNull

@Serializable(with = ChargeAmount.Companion::class)
public sealed interface ChargeAmount {
  @Serializable
  @JvmInline
  public value class NumberValue(
    public val `value`: Int,
  ) : ChargeAmount

  public companion object : JsonContentPolymorphicSerializer<ChargeAmount>(ChargeAmount::class) {
    override fun selectDeserializer(element: JsonElement): DeserializationStrategy<ChargeAmount> = when {
      element is JsonPrimitive && !element.isString && element.doubleOrNull != null -> NumberValue.serializer()
      else -> ChargeAmountValue.serializer()
    }
  }
}
