package parameter.styles.api.model

import kotlin.String
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.serializer

@Serializable
public enum class Level {
  @SerialName("low-level")
  LOW_LEVEL,
  @SerialName("high-level")
  HIGH_LEVEL,
  ;

  public fun serialName(): String = Level.serializer().descriptor.getElementName(this.ordinal)
}
