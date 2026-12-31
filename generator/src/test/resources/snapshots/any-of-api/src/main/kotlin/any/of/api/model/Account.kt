package any.of.api.model

import kotlin.String
import kotlinx.serialization.Serializable

@Serializable
public data class Account(
  public val iban: String,
) : Method,
    ChargeSource,
    ChargeParties,
    OptionalMethodValue,
    TrackedOrigin,
    PaymentRequestBody,
    PaymentResponseBody
