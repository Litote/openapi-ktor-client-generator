package union.properties.api.model

import kotlin.String
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement

@Serializable
public data class Report(
  public val id: String,
  public val kind: String,
  public val `value`: JsonElement,
)
