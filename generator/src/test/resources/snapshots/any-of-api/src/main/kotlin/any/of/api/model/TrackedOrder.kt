package any.of.api.model

import kotlin.String
import kotlinx.serialization.Serializable

@Serializable
public data class TrackedOrder(
  public val note: String? = null,
  public val origin: TrackedOrigin,
) : Tracked
