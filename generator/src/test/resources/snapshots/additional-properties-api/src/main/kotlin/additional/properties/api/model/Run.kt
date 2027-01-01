package additional.properties.api.model

import kotlin.OptIn
import kotlin.String
import kotlin.collections.Map
import kotlin.collections.Set
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.KeepGeneratedSerializer
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonTransformingSerializer
import kotlinx.serialization.json.jsonObject

@Serializable(with = Run.AdditionalPropertiesSerializer::class)
@KeepGeneratedSerializer
@OptIn(ExperimentalSerializationApi::class)
public data class Run(
  public val name: String? = null,
  public val status: String? = null,
  public val additionalProperties: Map<String, JsonElement> = emptyMap(),
) {
  public object AdditionalPropertiesSerializer : JsonTransformingSerializer<Run>(Run.generatedSerializer()) {
    private val knownNames: Set<String> = setOf("name", "status")

    override fun transformDeserialize(element: JsonElement): JsonElement {
      if (element !is JsonObject) return element
      val additional = element.filterKeys { it !in knownNames }
      return JsonObject(element - additional.keys + ("additionalProperties" to JsonObject(additional)))
    }

    override fun transformSerialize(element: JsonElement): JsonElement {
      val content = element.jsonObject
      val declared = content - "additionalProperties"
      val additional = content["additionalProperties"]?.jsonObject.orEmpty()
      return JsonObject(declared + (additional - declared.keys))
    }
  }
}
