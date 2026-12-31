@file:OptIn(ExperimentalSerializationApi::class)

package variant.kinds.api.model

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
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.doubleOrNull

@Serializable(with = Setting.Companion::class)
public sealed interface Setting {
  public companion object : JsonContentPolymorphicSerializer<Setting>(Setting::class) {
    override fun selectDeserializer(element: JsonElement): DeserializationStrategy<Setting> {
      val keys = (element as? JsonObject)?.keys ?: emptySet()
      return when {
        listOf("value").all { it in keys } && element.hasKind("value") { it is JsonPrimitive && it.isString } -> TextSetting.serializer()
        listOf("value").all { it in keys } && element.hasKind("value") { it is JsonPrimitive && !it.isString && it.doubleOrNull != null } -> NumberSetting.serializer()
        listOf("value").all { it in keys } && element.hasKind("value") { it is JsonPrimitive && !it.isString && it.booleanOrNull != null } -> FlagSetting.serializer()
        listOf("value").all { it in keys } && element.hasKind("value") { it is JsonObject } -> GroupSetting.serializer()
        else -> ListSetting.serializer()
      }
    }

    private fun JsonElement.hasKind(name: String, isExpected: (JsonElement) -> Boolean): Boolean {
      val value = (this as? JsonObject)?.get(name)
      return value == null || value is JsonNull || isExpected(value)
    }
  }
}
