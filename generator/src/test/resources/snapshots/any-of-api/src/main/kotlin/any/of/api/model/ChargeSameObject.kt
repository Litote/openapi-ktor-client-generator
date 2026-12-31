package any.of.api.model

import kotlin.Int
import kotlinx.serialization.Serializable

@Serializable
public data class ChargeSameObject(
  public val at: Int? = null,
) : ChargeSame
