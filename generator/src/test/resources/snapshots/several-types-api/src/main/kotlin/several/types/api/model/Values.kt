package several.types.api.model

import kotlin.collections.List
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement

@Serializable
public data class Values(
  public val anyItems: List<JsonElement>? = null,
  public val anyValue: JsonElement? = null,
  public val default: List<List<JsonElement>>? = null,
  public val items: JsonElement? = null,
  public val list: List<JsonElement>,
  public val nullableList: List<JsonElement>? = null,
  public val reference: List<JsonElement>? = null,
  public val tuple: List<JsonElement>? = null,
)
