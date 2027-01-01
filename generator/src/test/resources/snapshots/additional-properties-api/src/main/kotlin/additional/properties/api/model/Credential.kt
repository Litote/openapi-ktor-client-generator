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

@Serializable
public data class Credential(
  public val response: Response,
) {
  @Serializable(with = Response.AdditionalPropertiesSerializer::class)
  @KeepGeneratedSerializer
  @OptIn(ExperimentalSerializationApi::class)
  public data class Response(
    public val id: String,
    public val response: Response,
    public val additionalProperties: Map<String, JsonElement> = emptyMap(),
  ) {
    @Serializable(with = Response.AdditionalPropertiesSerializer::class)
    @KeepGeneratedSerializer
    @OptIn(ExperimentalSerializationApi::class)
    public data class Response(
      public val handle: String,
      public val additionalProperties: Map<String, String> = emptyMap(),
    ) {
      public object AdditionalPropertiesSerializer : JsonTransformingSerializer<Response>(Response.generatedSerializer()) {
        private val knownNames: Set<String> = setOf("handle")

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

    public object AdditionalPropertiesSerializer : JsonTransformingSerializer<Credential.Response>(Credential.Response.generatedSerializer()) {
      private val knownNames: Set<String> = setOf("id", "response")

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
