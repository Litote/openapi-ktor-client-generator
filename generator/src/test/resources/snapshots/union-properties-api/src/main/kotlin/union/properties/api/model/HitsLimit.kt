package union.properties.api.model

import kotlin.Int
import kotlinx.serialization.Serializable

@Serializable
public data class HitsLimit(
  public val limit: Int,
  public val total: Int,
) : Hits
