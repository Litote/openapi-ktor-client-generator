package additional.properties.api.model

import kotlin.OptIn
import kotlin.String
import kotlin.collections.Map
import kotlin.collections.Set
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.KeepGeneratedSerializer
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonTransformingSerializer
import kotlinx.serialization.json.jsonObject

@Serializable(with = Closed.AdditionalPropertiesSerializer::class)
@KeepGeneratedSerializer
@OptIn(ExperimentalSerializationApi::class)
@SerialName("closed")
public data class Closed(
  public val reason: String,
  public val additionalProperties: Map<String, JsonElement> = emptyMap(),
) : Event {
  public object AdditionalPropertiesSerializer : JsonTransformingSerializer<Closed>(Closed.generatedSerializer()) {
    private val knownNames: Set<String> = setOf("reason", "kind")

    override fun transformDeserialize(element: JsonElement): JsonElement {
      if (element !is JsonObject) return element
      val additional = element.filterKeys { it !in knownNames }
      return JsonObject(element - additional.keys - "kind" + ("additionalProperties" to JsonObject(additional)))
    }

    override fun transformSerialize(element: JsonElement): JsonElement {
      val content = element.jsonObject
      val declared = content - "additionalProperties"
      val additional = content["additionalProperties"]?.jsonObject.orEmpty()
      return JsonObject(declared + (additional - declared.keys))
    }
  }
}
