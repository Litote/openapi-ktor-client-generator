package request.one.of.api.model

import kotlin.Long
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
@SerialName("Circle")
public data class Circle(
  public val radius: Long,
) : Shape
