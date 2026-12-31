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

@Serializable(with = ChargeNested.Companion::class)
public sealed interface ChargeNested {
  @Serializable
  @JvmInline
  public value class StringValue(
    public val `value`: String,
  ) : ChargeNested

  public companion object : JsonContentPolymorphicSerializer<ChargeNested>(ChargeNested::class) {
    override fun selectDeserializer(element: JsonElement): DeserializationStrategy<ChargeNested> {
      val keys = (element as? JsonObject)?.keys ?: emptySet()
      return when {
        element is JsonPrimitive && element.isString -> StringValue.serializer()
        listOf("last4").all { it in keys } -> Card.serializer()
        else -> Account.serializer()
      }
    }
  }
}
