package invalid.names.api.model

import kotlin.String
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.serializer

@Serializable
public enum class `alert-level` {
  @SerialName("low")
  LOW,
  @SerialName("high")
  HIGH,
  ;

  public fun serialName(): String = `alert-level`.serializer().descriptor.getElementName(this.ordinal)
}
