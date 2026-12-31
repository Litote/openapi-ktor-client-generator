@file:OptIn(ExperimentalSerializationApi::class)

package nested.one.of.api.model

import kotlin.OptIn
import kotlinx.serialization.DeserializationStrategy
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonContentPolymorphicSerializer
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject

@Serializable(with = Owner.Companion::class)
public sealed interface Owner {
  public companion object : JsonContentPolymorphicSerializer<Owner>(Owner::class) {
    override fun selectDeserializer(element: JsonElement): DeserializationStrategy<Owner> {
      val keys = (element as? JsonObject)?.keys ?: emptySet()
      return when {
        listOf("login").all { it in keys } -> User.serializer()
        else -> Team.serializer()
      }
    }
  }
}
