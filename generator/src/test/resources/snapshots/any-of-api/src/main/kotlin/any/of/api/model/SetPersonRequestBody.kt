@file:OptIn(ExperimentalSerializationApi::class)

package any.of.api.model

import kotlin.OptIn
import kotlin.Pair
import kotlin.String
import kotlin.collections.Set
import kotlinx.serialization.DeserializationStrategy
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonContentPolymorphicSerializer
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject

@Serializable(with = SetPersonRequestBody.Companion::class)
public sealed interface SetPersonRequestBody {
  public companion object : JsonContentPolymorphicSerializer<SetPersonRequestBody>(SetPersonRequestBody::class) {
    override fun selectDeserializer(element: JsonElement): DeserializationStrategy<SetPersonRequestBody> {
      val keys = (element as? JsonObject)?.keys ?: emptySet()
      val candidates = listOfNotNull<Pair<DeserializationStrategy<SetPersonRequestBody>, Set<String>>>(
        (Profile.serializer() to setOf("name", "age")).takeIf { listOf("name").all { it in keys } },
        (Contact.serializer() to setOf("name", "phone")).takeIf { listOf("name").all { it in keys } },
      )
      return candidates.maxByOrNull { candidate -> candidate.second.count { it in keys } }?.first ?: Contact.serializer()
    }
  }
}
