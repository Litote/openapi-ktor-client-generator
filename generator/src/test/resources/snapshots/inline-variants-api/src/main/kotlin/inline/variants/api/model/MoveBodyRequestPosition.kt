package `inline`.variants.api.model

import kotlin.Long
import kotlinx.serialization.Serializable

@Serializable
public data class MoveBodyRequestPosition(
  public val position: Long,
) : MoveLabelRequest
