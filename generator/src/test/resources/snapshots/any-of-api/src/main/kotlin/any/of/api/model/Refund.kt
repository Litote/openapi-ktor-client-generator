package any.of.api.model

import kotlin.String
import kotlinx.serialization.Serializable

@Serializable
public data class Refund(
  public val reason: String,
) : ChargeRefunds
