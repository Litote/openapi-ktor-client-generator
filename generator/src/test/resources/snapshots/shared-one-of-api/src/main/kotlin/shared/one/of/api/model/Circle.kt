package shared.one.of.api.model

import kotlin.Long
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
@SerialName("circle")
public data class Circle(
  public val radius: Long,
) : Shape,
    RoundShape,
    ReplaceInlineShapeRequest,
    GetInlineShapeResponse,
    ReplaceInlineShapeResponse
