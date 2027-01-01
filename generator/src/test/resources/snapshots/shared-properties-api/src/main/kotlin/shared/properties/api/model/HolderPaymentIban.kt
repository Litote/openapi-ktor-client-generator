package shared.properties.api.model

import kotlin.Int
import kotlin.String
import kotlinx.serialization.Serializable

@Serializable
public data class HolderPaymentIban(
  public val amount: Int,
  public val iban: String,
) : HolderPayment
