package variant.kinds.api.model

import kotlin.collections.List
import kotlinx.serialization.Serializable

@Serializable
public data class DescribedLabels(
  public val labels: List<Label>? = null,
) : Labels
