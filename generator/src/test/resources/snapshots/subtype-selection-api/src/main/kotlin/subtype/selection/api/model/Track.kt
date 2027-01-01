package subtype.selection.api.model

import kotlin.String
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.serializer

@Serializable
@SerialName("track")
public data class Track(
  public val album: String,
  public val name: String? = null,
  public val type: Type? = null,
) : Playable {
  @Serializable
  public enum class Type {
    @SerialName("track")
    TRACK,
    ;

    public fun serialName(): String = Type.serializer().descriptor.getElementName(this.ordinal)
  }
}
