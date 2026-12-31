package nested.all.of.api.model

import kotlin.String
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.serializer

public interface Middle : Base {
  public val level: Level?

  public val origin: String

  @Serializable
  public enum class Level {
    @SerialName("low")
    LOW,
    @SerialName("high")
    HIGH,
    ;

    public fun serialName(): String = Level.serializer().descriptor.getElementName(this.ordinal)
  }
}
