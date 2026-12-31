package any.of.api.model

import kotlin.String
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.serializer

@Serializable
@SerialName("dog")
public data class Dog(
  public val kind: Kind,
  public val name: String? = null,
) : Animal {
  @Serializable
  public enum class Kind {
    @SerialName("dog")
    DOG,
    ;

    public fun serialName(): String = Kind.serializer().descriptor.getElementName(this.ordinal)
  }
}
