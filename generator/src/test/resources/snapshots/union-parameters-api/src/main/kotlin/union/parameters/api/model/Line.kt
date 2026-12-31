package union.parameters.api.model

import kotlin.Long
import kotlin.String
import kotlinx.serialization.Serializable

@Serializable
public data class Line(
  public val quantity: Long? = null,
  public val sku: String,
)
