package `null`.enums.api.model

import kotlin.Long
import kotlin.String
import kotlinx.serialization.Serializable

@Serializable
public data class Player(
  public val context: Track? = null,
  public val item: PlayerItem? = null,
  public val label: String? = null,
  public val volume: Long? = null,
)
