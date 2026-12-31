package any.of.api.model

import kotlin.String
import kotlinx.serialization.Serializable

@Serializable
public data class Card(
  public val last4: String,
) : Method,
    ChargeSource,
    ChargeParties,
    ChargeDetailsOwner,
    OptionalMethodValue,
    TrackedOrigin,
    PaymentRequestBody,
    PaymentResponseBody
