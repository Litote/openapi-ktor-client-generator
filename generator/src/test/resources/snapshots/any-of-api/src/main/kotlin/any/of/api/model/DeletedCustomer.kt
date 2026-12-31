package any.of.api.model

import kotlin.Boolean
import kotlin.String
import kotlinx.serialization.Serializable

@Serializable
public data class DeletedCustomer(
  public val deleted: Boolean,
  public val id: String,
) : ChargeCustomer
