package shared.properties.api.model

import kotlin.Int
import kotlin.String
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.serializer

@Serializable
@SerialName("square")
public data class ShapeSquare(
  public val color: String,
  public val kind: Kind,
  public val side: Int,
) : Shape {
  @Serializable
  public enum class Kind {
    @SerialName("square")
    SQUARE,
    ;

    public fun serialName(): String = Kind.serializer().descriptor.getElementName(this.ordinal)
  }
}
