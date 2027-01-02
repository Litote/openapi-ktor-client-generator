package rare.constructs.api.model

import kotlin.Double
import kotlin.String
import kotlin.collections.List
import kotlinx.serialization.Serializable

@Serializable
public data class Values(
  public val amount: Double,
  public val code: String,
  public val level: BaseLevel,
  public val tags: List<String>,
)
