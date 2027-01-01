package subtype.selection.api.model

import kotlin.String
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.serializer

@Serializable
@SerialName("alert")
public data class AlertNote(
  public val kind: Kind,
  public val level: String,
) : Note {
  @Serializable
  public enum class Kind {
    @SerialName("alert")
    ALERT,
    ;

    public fun serialName(): String = Kind.serializer().descriptor.getElementName(this.ordinal)
  }
}
