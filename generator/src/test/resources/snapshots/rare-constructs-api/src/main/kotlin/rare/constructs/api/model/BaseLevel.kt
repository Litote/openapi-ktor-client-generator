package rare.constructs.api.model

import kotlin.String
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.serializer

@Serializable
public enum class BaseLevel {
  @SerialName("low")
  LOW,
  @SerialName("high")
  HIGH,
  ;

  public fun serialName(): String = BaseLevel.serializer().descriptor.getElementName(this.ordinal)
}
