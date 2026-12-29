package shared.one.of.api.model

import kotlin.Long
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
@SerialName("ball")
public data class Ball(
  public val volume: Long,
) : RoundShape
