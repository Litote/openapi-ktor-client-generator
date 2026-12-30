@file:OptIn(ExperimentalSerializationApi::class)

package `inline`.variants.api.model

import kotlin.OptIn
import kotlinx.serialization.DeserializationStrategy
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonContentPolymorphicSerializer
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject

@Serializable(with = DeleteLabelsRequest.Companion::class)
public sealed interface DeleteLabelsRequest {
  public companion object : JsonContentPolymorphicSerializer<DeleteLabelsRequest>(DeleteLabelsRequest::class) {
    override fun selectDeserializer(element: JsonElement): DeserializationStrategy<DeleteLabelsRequest> {
      val keys = (element as? JsonObject)?.keys ?: emptySet()
      return when {
        listOf("ids").all { it in keys } -> DeleteLabelsRequestIds.serializer()
        else -> DeleteLabelsRequestNames.serializer()
      }
    }
  }
}
