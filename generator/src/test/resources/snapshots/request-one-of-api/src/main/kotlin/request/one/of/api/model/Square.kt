package request.one.of.api.model

import kotlin.Long
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
@SerialName("Square")
public data class Square(
  public val side: Long,
) : Shape
