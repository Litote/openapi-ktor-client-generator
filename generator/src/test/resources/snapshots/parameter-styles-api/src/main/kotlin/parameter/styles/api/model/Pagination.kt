package parameter.styles.api.model

import kotlin.Long
import kotlinx.serialization.Serializable

@Serializable
public data class Pagination(
  public val limit: Long? = null,
  public val offset: Long? = null,
)
