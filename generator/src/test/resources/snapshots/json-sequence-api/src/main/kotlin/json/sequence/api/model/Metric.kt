package json.sequence.api.model

import kotlin.Double
import kotlin.String
import kotlinx.serialization.Serializable

@Serializable
public data class Metric(
  public val name: String,
  public val `value`: Double,
)
