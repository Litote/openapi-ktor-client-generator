package additional.properties.api.model

import kotlin.Int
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

@Serializable
public data class Integration(
  public val id: Int,
  public val permissions: Permissions,
) {
  @Serializable(with = Permissions.AdditionalPropertiesSerializer::class)
  @KeepGeneratedSerializer
  @OptIn(ExperimentalSerializationApi::class)
  public data class Permissions(
    public val checks: String? = null,
    public val issues: String? = null,
    public val additionalProperties: Map<String, String> = emptyMap(),
  ) {
    public object AdditionalPropertiesSerializer : JsonTransformingSerializer<Permissions>(Permissions.generatedSerializer()) {
      private val knownNames: Set<String> = setOf("issues", "checks", "old_scope")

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
}
