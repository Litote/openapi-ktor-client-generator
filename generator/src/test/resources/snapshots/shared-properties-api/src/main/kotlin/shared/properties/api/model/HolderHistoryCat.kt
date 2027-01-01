package shared.properties.api.model

import kotlin.Int
import kotlin.String
import kotlinx.serialization.Serializable

@Serializable
public data class HolderHistoryCat(
  public val at: String,
  public val lives: Int,
) : HolderHistory
