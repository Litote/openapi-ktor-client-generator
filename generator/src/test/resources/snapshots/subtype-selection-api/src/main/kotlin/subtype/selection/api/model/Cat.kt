package subtype.selection.api.model

import kotlin.Long
import kotlin.String
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.serializer

@Serializable
@SerialName("cat")
public data class Cat(
  public val lives: Long,
  public val species: Species,
) : Feline {
  @Serializable
  public enum class Species {
    @SerialName("cat")
    CAT,
    ;

    public fun serialName(): String = Species.serializer().descriptor.getElementName(this.ordinal)
  }
}
