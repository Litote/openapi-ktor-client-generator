@file:OptIn(ExperimentalSerializationApi::class)

package shared.properties.api.model

import kotlin.OptIn
import kotlinx.serialization.DeserializationStrategy
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonContentPolymorphicSerializer
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject

@Serializable(with = HolderHistory.Companion::class)
public sealed interface HolderHistory {
  public companion object : JsonContentPolymorphicSerializer<HolderHistory>(HolderHistory::class) {
    override fun selectDeserializer(element: JsonElement): DeserializationStrategy<HolderHistory> {
      val keys = (element as? JsonObject)?.keys ?: emptySet()
      return when {
        listOf("lives", "at").all { it in keys } -> HolderHistoryCat.serializer()
        else -> HolderHistoryDog.serializer()
      }
    }
  }
}
