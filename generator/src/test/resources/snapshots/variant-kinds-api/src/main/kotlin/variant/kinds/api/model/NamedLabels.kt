package variant.kinds.api.model

import kotlin.String
import kotlin.collections.List
import kotlinx.serialization.Serializable

@Serializable
public data class NamedLabels(
  public val labels: List<String>? = null,
) : Labels
