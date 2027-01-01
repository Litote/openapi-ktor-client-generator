package shared.properties.api.model

import kotlin.Int
import kotlin.String
import kotlinx.serialization.Serializable

@Serializable
public data class PaymentIban(
  public val amount: Int,
  public val iban: String,
  public val label: String? = null,
) : Payment
