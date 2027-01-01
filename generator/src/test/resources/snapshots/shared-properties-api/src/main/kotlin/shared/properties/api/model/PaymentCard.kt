package shared.properties.api.model

import kotlin.Int
import kotlin.String
import kotlinx.serialization.Serializable

@Serializable
public data class PaymentCard(
  public val amount: Int,
  public val label: String? = null,
  public val number: String,
) : Payment
