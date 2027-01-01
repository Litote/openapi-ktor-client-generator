package parameter.styles.api.model

import kotlin.Long
import kotlin.String
import kotlinx.serialization.Serializable

@Serializable
public data class JsonFilter(
  public val limit: Long? = null,
  public val name: String,
)
