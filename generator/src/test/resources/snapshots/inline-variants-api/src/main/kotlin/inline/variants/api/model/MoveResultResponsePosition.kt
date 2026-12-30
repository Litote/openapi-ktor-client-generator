package `inline`.variants.api.model

import kotlin.Long
import kotlinx.serialization.Serializable

@Serializable
public data class MoveResultResponsePosition(
  public val position: Long,
) : MoveLabelResponse
