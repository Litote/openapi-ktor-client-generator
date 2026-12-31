package `inline`.items.api.model

import kotlin.String
import kotlin.collections.List
import kotlinx.serialization.Serializable

@Serializable
public data class RowList(
  public val cells: List<String>,
  public val children: List<RowList>? = null,
)
