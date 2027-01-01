package variant.kinds.api.model

import kotlin.String
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.serializer

@Serializable
public data class Levels(
  public val level: Level,
  public val mode: Mode? = null,
) {
  @Serializable
  public enum class Mode {
    @SerialName("auto")
    AUTO,
    @SerialName("manual")
    MANUAL,
    ;

    public fun serialName(): String = Mode.serializer().descriptor.getElementName(this.ordinal)
  }
}
