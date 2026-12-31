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
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive

@Serializable(with = ChargeCustomer.Companion::class)
public sealed interface ChargeCustomer {
  @Serializable
  @JvmInline
  public value class StringValue(
    public val `value`: String,
  ) : ChargeCustomer

  public companion object : JsonContentPolymorphicSerializer<ChargeCustomer>(ChargeCustomer::class) {
    override fun selectDeserializer(element: JsonElement): DeserializationStrategy<ChargeCustomer> {
      val keys = (element as? JsonObject)?.keys ?: emptySet()
      return when {
        element is JsonPrimitive && element.isString -> StringValue.serializer()
        listOf("id", "deleted").all { it in keys } -> DeletedCustomer.serializer()
        else -> Customer.serializer()
      }
    }
  }
}
