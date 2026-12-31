package `inline`.items.api.model

import kotlin.Int
import kotlin.collections.List
import kotlinx.serialization.Serializable

public interface Base {
  public val points: List<Points>

  @Serializable
  public data class Points(
    public val x: Int,
  )
}
