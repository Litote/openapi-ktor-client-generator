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

@Serializable(with = Child.AdditionalPropertiesSerializer::class)
@KeepGeneratedSerializer
@OptIn(ExperimentalSerializationApi::class)
public data class Child(
  override val id: String,
  public val level: String? = null,
  public val additionalProperties: Map<String, String> = emptyMap(),
) : Base {
  public object AdditionalPropertiesSerializer : JsonTransformingSerializer<Child>(Child.generatedSerializer()) {
    private val knownNames: Set<String> = setOf("id", "level")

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
