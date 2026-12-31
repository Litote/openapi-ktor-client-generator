package any.of.api.model

import kotlin.String
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.serializer

@Serializable
@SerialName("cat")
public data class Cat(
  public val kind: Kind,
  public val name: String? = null,
) : Animal {
  @Serializable
  public enum class Kind {
    @SerialName("cat")
    CAT,
    ;

    public fun serialName(): String = Kind.serializer().descriptor.getElementName(this.ordinal)
  }
}
