package ignored.elements.api.model

import kotlin.Long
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

@Serializable(with = Settings.AdditionalPropertiesSerializer::class)
@KeepGeneratedSerializer
@OptIn(ExperimentalSerializationApi::class)
public data class Settings(
  public val name: String? = null,
  public val nested: Nested? = null,
  public val additionalProperties: Map<String, JsonElement> = emptyMap(),
) {
  @Serializable(with = Nested.AdditionalPropertiesSerializer::class)
  @KeepGeneratedSerializer
  @OptIn(ExperimentalSerializationApi::class)
  public data class Nested(
    public val size: Long? = null,
    public val additionalProperties: Map<String, String> = emptyMap(),
  ) {
    public object AdditionalPropertiesSerializer : JsonTransformingSerializer<Nested>(Nested.generatedSerializer()) {
      private val knownNames: Set<String> = setOf("size")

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

  public object AdditionalPropertiesSerializer : JsonTransformingSerializer<Settings>(Settings.generatedSerializer()) {
    private val knownNames: Set<String> = setOf("name", "nested")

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
