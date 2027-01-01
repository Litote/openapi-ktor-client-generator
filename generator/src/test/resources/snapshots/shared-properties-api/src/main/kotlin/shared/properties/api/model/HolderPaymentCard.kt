package shared.properties.api.model

import kotlin.Int
import kotlin.String
import kotlinx.serialization.Serializable

@Serializable
public data class HolderPaymentCard(
  public val amount: Int,
  public val number: String,
) : HolderPayment
