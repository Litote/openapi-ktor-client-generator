package union.properties.api.model

import kotlinx.serialization.Serializable

@Serializable
public data class Holder(
  public val asset: Asset? = null,
  public val hits: Hits? = null,
)
