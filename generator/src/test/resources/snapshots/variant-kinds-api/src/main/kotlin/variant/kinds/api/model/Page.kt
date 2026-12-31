@file:OptIn(ExperimentalSerializationApi::class)

package variant.kinds.api.model

import kotlin.Boolean
import kotlin.OptIn
import kotlin.Pair
import kotlin.String
import kotlin.collections.Set
import kotlinx.serialization.DeserializationStrategy
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonContentPolymorphicSerializer
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.doubleOrNull

@Serializable(with = Page.Companion::class)
public sealed interface Page {
  public companion object : JsonContentPolymorphicSerializer<Page>(Page::class) {
    override fun selectDeserializer(element: JsonElement): DeserializationStrategy<Page> {
      val keys = (element as? JsonObject)?.keys ?: emptySet()
      val candidates = listOfNotNull<Pair<DeserializationStrategy<Page>, Set<String>>>(
        (SmallPage.serializer() to setOf("id", "next")).takeIf { listOf("id").all { it in keys } && element.hasKind("next") { it is JsonPrimitive && !it.isString && it.doubleOrNull != null } },
        (LargePage.serializer() to setOf("id", "next", "total")).takeIf { listOf("id").all { it in keys } && element.hasKind("next") { it is JsonPrimitive && it.isString } },
      )
      return candidates.maxByOrNull { candidate -> candidate.second.count { it in keys } }?.first ?: LargePage.serializer()
    }

    private fun JsonElement.hasKind(name: String, isExpected: (JsonElement) -> Boolean): Boolean {
      val value = (this as? JsonObject)?.get(name)
      return value == null || value is JsonNull || isExpected(value)
    }
  }
}
