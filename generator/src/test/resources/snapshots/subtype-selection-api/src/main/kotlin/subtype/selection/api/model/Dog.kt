package subtype.selection.api.model

import kotlin.String
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.serializer

@Serializable
@SerialName("dog")
public data class Dog(
  public val breed: String,
  public val species: Species,
) : Animal {
  @Serializable
  public enum class Species {
    @SerialName("dog")
    DOG,
    ;

    public fun serialName(): String = Species.serializer().descriptor.getElementName(this.ordinal)
  }
}
