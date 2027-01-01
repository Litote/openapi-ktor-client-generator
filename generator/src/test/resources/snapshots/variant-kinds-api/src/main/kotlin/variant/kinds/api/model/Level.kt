package variant.kinds.api.model

import kotlin.String
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.serializer

@Serializable
public enum class Level {
  @SerialName("low")
  LOW,
  @SerialName("high")
  HIGH,
  ;

  public fun serialName(): String = Level.serializer().descriptor.getElementName(this.ordinal)
}
