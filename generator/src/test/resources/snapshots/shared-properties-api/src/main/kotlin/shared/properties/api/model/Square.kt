package shared.properties.api.model

import kotlin.Int
import kotlin.String
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.serializer

@Serializable
public data class Square(
  public val kind: Kind,
  public val side: Int,
) {
  @Serializable
  public enum class Kind {
    @SerialName("square")
    SQUARE,
    ;

    public fun serialName(): String = Kind.serializer().descriptor.getElementName(this.ordinal)
  }
}
