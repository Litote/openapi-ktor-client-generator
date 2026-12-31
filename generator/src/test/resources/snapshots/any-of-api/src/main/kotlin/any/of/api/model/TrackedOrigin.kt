@file:OptIn(ExperimentalSerializationApi::class)

package any.of.api.model

import kotlin.OptIn
import kotlinx.serialization.DeserializationStrategy
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonContentPolymorphicSerializer
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject

@Serializable(with = TrackedOrigin.Companion::class)
public sealed interface TrackedOrigin {
  public companion object : JsonContentPolymorphicSerializer<TrackedOrigin>(TrackedOrigin::class) {
    override fun selectDeserializer(element: JsonElement): DeserializationStrategy<TrackedOrigin> {
      val keys = (element as? JsonObject)?.keys ?: emptySet()
      return when {
        listOf("last4").all { it in keys } -> Card.serializer()
        else -> Account.serializer()
      }
    }
  }
}
