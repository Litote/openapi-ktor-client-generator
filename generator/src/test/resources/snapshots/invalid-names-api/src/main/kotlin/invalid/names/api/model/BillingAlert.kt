package invalid.names.api.model

import kotlin.String
import kotlinx.serialization.Serializable

@Serializable
public data class BillingAlert(
  public val name: String? = null,
)
