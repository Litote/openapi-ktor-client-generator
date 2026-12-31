package `inline`.items.api.model

import kotlin.collections.List
import kotlinx.serialization.Serializable

@Serializable
public data class Drawing(
  public val other: Other? = null,
  public val shapes: List<Shape>,
)
