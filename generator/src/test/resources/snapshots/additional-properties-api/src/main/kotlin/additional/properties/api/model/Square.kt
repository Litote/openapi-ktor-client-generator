package additional.properties.api.model

import kotlin.Int
import kotlinx.serialization.Serializable

@Serializable
public data class Square(
  public val side: Int,
) : Shape
