package subtype.selection.api.model

import kotlin.String
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.serializer

@Serializable
@SerialName("advert")
public data class Advert(
  public val brand: String,
  public val type: Type,
) : Playable {
  @Serializable
  public enum class Type {
    @SerialName("advert")
    ADVERT,
    ;

    public fun serialName(): String = Type.serializer().descriptor.getElementName(this.ordinal)
  }
}
