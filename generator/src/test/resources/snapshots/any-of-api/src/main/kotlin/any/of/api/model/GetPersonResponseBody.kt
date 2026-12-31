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

@Serializable(with = GetPersonResponseBody.Companion::class)
public sealed interface GetPersonResponseBody {
  public companion object : JsonContentPolymorphicSerializer<GetPersonResponseBody>(GetPersonResponseBody::class) {
    override fun selectDeserializer(element: JsonElement): DeserializationStrategy<GetPersonResponseBody> {
      val keys = (element as? JsonObject)?.keys ?: emptySet()
      val candidates = listOfNotNull<Pair<DeserializationStrategy<GetPersonResponseBody>, Set<String>>>(
        (Profile.serializer() to setOf("name", "age")).takeIf { listOf("name").all { it in keys } },
        (Contact.serializer() to setOf("name", "phone")).takeIf { listOf("name").all { it in keys } },
      )
      return candidates.maxByOrNull { candidate -> candidate.second.count { it in keys } }?.first ?: Contact.serializer()
    }
  }
}
