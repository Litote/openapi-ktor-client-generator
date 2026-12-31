package additional.properties.api.model

import kotlin.OptIn
import kotlin.String
import kotlin.collections.Map
import kotlin.collections.Set
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.KeepGeneratedSerializer
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.serializer
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonTransformingSerializer
import kotlinx.serialization.json.jsonObject

@Serializable(with = Flags.AdditionalPropertiesSerializer::class)
@KeepGeneratedSerializer
@OptIn(ExperimentalSerializationApi::class)
public data class Flags(
  public val label: String? = null,
  public val additionalProperties: Map<String, AdditionalProperties> = emptyMap(),
) {
  @Serializable
  public enum class AdditionalProperties {
    @SerialName("on")
    ON,
    @SerialName("off")
    OFF,
    ;

    public fun serialName(): String = AdditionalProperties.serializer().descriptor.getElementName(this.ordinal)
  }

  public object AdditionalPropertiesSerializer : JsonTransformingSerializer<Flags>(Flags.generatedSerializer()) {
    private val knownNames: Set<String> = setOf("label")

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
