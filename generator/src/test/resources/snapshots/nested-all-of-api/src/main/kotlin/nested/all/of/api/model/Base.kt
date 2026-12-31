package nested.all.of.api.model

import kotlin.String
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.serializer

public interface Base {
  public val comment: String?

  public val id: String

  public val status: Status?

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
