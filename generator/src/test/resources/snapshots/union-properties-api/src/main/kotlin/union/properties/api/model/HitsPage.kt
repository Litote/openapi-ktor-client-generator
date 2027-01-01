package union.properties.api.model

import kotlin.Int
import kotlinx.serialization.Serializable

@Serializable
public data class HitsPage(
  public val page: Int,
  public val total: Int,
) : Hits
