package rare.constructs.api.model

import kotlin.Long
import kotlin.String
import kotlin.collections.List
import kotlinx.serialization.Serializable

@Serializable
public data class Filter(
  public val name: String,
  public val sizes: List<Long>? = null,
)
