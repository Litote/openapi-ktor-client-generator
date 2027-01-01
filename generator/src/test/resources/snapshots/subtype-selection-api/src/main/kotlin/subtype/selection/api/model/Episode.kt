package subtype.selection.api.model

import kotlin.String
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.serializer

@Serializable
@SerialName("episode")
public data class Episode(
  public val name: String? = null,
  public val show: String,
  public val type: Type? = null,
) : Playable {
  @Serializable
  public enum class Type {
    @SerialName("episode")
    EPISODE,
    ;

    public fun serialName(): String = Type.serializer().descriptor.getElementName(this.ordinal)
  }
}
