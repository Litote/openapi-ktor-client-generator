package invalid.names.api.model

import kotlin.String
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.serializer

@Serializable
public data class SharedAlert(
  @SerialName("link#url")
  public val linkUrl: String,
  @SerialName("state (old)")
  public val stateOld: StateOld? = null,
) {
  @Serializable
  public enum class StateOld {
    @SerialName("on#1")
    ON1,
    @SerialName("off 2")
    OFF2,
    ;

    public fun serialName(): String = StateOld.serializer().descriptor.getElementName(this.ordinal)
  }
}
