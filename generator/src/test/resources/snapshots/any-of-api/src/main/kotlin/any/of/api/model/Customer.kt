package any.of.api.model

import kotlin.String
import kotlinx.serialization.Serializable

@Serializable
public data class Customer(
  public val email: String? = null,
  public val id: String,
) : ChargeCustomer,
    ChargeDetailsOwner,
    EventObject,
    GetPayloadResponseBody,
    SetPayloadRequestBody
