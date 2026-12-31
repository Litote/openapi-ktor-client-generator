package shared.one.of.api.model

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement

@Serializable
public data class Owner(
  public val animal: JsonElement,
)
