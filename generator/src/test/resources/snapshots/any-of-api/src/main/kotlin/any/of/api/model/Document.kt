@file:OptIn(ExperimentalSerializationApi::class)

package any.of.api.model

import kotlin.OptIn
import kotlinx.serialization.DeserializationStrategy
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonContentPolymorphicSerializer
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject

@Serializable(with = Document.Companion::class)
public sealed interface Document {
  public companion object : JsonContentPolymorphicSerializer<Document>(Document::class) {
    override fun selectDeserializer(element: JsonElement): DeserializationStrategy<Document> {
      val keys = (element as? JsonObject)?.keys ?: emptySet()
      return when {
        listOf("id", "total").all { it in keys } -> Order.serializer()
        else -> Invoice.serializer()
      }
    }
  }
}
