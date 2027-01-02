package rare.constructs.api.model

import kotlin.String
import kotlinx.serialization.Serializable

@Serializable
public data class OwnerAddress(
  public val city: String,
  public val previous: OwnerAddress? = null,
)
