package `inline`.items.api.model

import kotlin.String
import kotlin.collections.List
import kotlinx.serialization.Serializable

@Serializable
public data class Shape(
  public val name: String,
  override val points: List<Base.Points>,
) : Base
