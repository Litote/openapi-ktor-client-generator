@file:OptIn(ExperimentalSerializationApi::class)

package `inline`.variants.api.model

import kotlin.OptIn
import kotlinx.serialization.DeserializationStrategy
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonContentPolymorphicSerializer
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject

@Serializable(with = SetLabelsRequest.Companion::class)
public sealed interface SetLabelsRequest {
  public companion object : JsonContentPolymorphicSerializer<SetLabelsRequest>(SetLabelsRequest::class) {
    override fun selectDeserializer(element: JsonElement): DeserializationStrategy<SetLabelsRequest> {
      val keys = (element as? JsonObject)?.keys ?: emptySet()
      return when {
        listOf("name").all { it in keys } -> Label.serializer()
        else -> SetLabelsRequestLabelId.serializer()
      }
    }
  }
}
