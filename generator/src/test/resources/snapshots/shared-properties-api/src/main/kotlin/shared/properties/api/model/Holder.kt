package shared.properties.api.model

import kotlin.collections.List
import kotlinx.serialization.Serializable

@Serializable
public data class Holder(
  public val complete: HolderComplete? = null,
  public val history: List<HolderHistory>? = null,
  public val payment: HolderPayment? = null,
)
