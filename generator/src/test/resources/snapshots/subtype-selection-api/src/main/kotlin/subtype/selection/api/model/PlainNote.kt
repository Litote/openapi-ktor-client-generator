package subtype.selection.api.model

import kotlin.String
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.serializer

@Serializable
@SerialName("note")
public data class PlainNote(
  public val kind: Kind? = null,
  public val text: String,
) : Note {
  @Serializable
  public enum class Kind {
    @SerialName("note")
    NOTE,
    ;

    public fun serialName(): String = Kind.serializer().descriptor.getElementName(this.ordinal)
  }
}
