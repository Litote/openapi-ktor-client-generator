package parameter.styles.api.model

import kotlin.Long
import kotlinx.serialization.Serializable

@Serializable
public data class Range(
  public val from: Long? = null,
  public val to: Long? = null,
)
