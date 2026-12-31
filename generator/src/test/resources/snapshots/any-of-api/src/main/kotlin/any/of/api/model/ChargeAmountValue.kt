package any.of.api.model

import kotlin.Int
import kotlinx.serialization.Serializable

@Serializable
public data class ChargeAmountValue(
  public val `value`: Int,
) : ChargeAmount
