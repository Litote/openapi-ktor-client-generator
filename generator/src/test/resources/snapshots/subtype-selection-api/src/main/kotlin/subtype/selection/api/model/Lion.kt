package subtype.selection.api.model

import kotlin.Boolean
import kotlin.String
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.serializer

@Serializable
@SerialName("lion")
public data class Lion(
  public val mane: Boolean,
  public val species: Species,
) : Feline {
  @Serializable
  public enum class Species {
    @SerialName("lion")
    LION,
    ;

    public fun serialName(): String = Species.serializer().descriptor.getElementName(this.ordinal)
  }
}
