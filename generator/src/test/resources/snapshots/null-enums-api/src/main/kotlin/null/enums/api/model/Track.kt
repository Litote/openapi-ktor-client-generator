package `null`.enums.api.model

import kotlin.String
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.serializer

@Serializable
public data class Track(
  public val album: String? = null,
  public val type: Type? = null,
) : PlayerItem {
  @Serializable
  public enum class Type {
    @SerialName("track")
    TRACK,
    ;

    public fun serialName(): String = Type.serializer().descriptor.getElementName(this.ordinal)
  }
}
