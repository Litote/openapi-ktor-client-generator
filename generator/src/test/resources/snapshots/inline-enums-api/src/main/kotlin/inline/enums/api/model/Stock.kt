package `inline`.enums.api.model

import kotlin.Int
import kotlinx.serialization.Serializable

@Serializable
public data class Stock(
  public val count: Int,
)
