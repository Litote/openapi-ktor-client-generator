package shared.one.of.api.model

import kotlin.Long
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
@SerialName("square")
public data class Square(
  public val side: Long,
) : Shape,
    ReplaceInlineShapeRequest,
    GetInlineShapeResponse,
    ReplaceInlineShapeResponse
