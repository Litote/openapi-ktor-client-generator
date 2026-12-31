@file:OptIn(ExperimentalSerializationApi::class)

package any.of.api.model

import kotlin.Boolean
import kotlin.OptIn
import kotlin.String
import kotlinx.serialization.DeserializationStrategy
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonContentPolymorphicSerializer
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.doubleOrNull

@Serializable(with = ChargeSame.Companion::class)
public sealed interface ChargeSame {
  public companion object : JsonContentPolymorphicSerializer<ChargeSame>(ChargeSame::class) {
    override fun selectDeserializer(element: JsonElement): DeserializationStrategy<ChargeSame> {
      val keys = (element as? JsonObject)?.keys ?: emptySet()
      return when {
        listOf("at").any { it in keys } && element.hasKind("at") { it is JsonPrimitive && !it.isString && it.doubleOrNull != null } -> ChargeSameObject.serializer()
        else -> ChargeSameObject_2.serializer()
      }
    }

    private fun JsonElement.hasKind(name: String, isExpected: (JsonElement) -> Boolean): Boolean {
      val value = (this as? JsonObject)?.get(name)
      return value == null || value is JsonNull || isExpected(value)
    }
  }
}
