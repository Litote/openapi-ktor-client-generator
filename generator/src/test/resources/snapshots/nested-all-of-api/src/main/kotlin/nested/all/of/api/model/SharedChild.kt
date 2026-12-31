package nested.all.of.api.model

import kotlin.String
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.serializer

@Serializable
public data class SharedChild(
  public val comment: String? = null,
  public val detail: String,
  public val id: String,
  public val owner: String,
  public val status: Status? = null,
) {
  @Serializable
  public enum class Status {
    @SerialName("on")
    ON,
    @SerialName("off")
    OFF,
    ;

    public fun serialName(): String = Status.serializer().descriptor.getElementName(this.ordinal)
  }
}
