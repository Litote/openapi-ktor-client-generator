package shared.properties.api.model

import kotlin.Int
import kotlin.String
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.serializer

@Serializable
public data class Circle(
  public val kind: Kind,
  public val radius: Int,
) {
  @Serializable
  public enum class Kind {
    @SerialName("circle")
    CIRCLE,
    ;

    public fun serialName(): String = Kind.serializer().descriptor.getElementName(this.ordinal)
  }
}
