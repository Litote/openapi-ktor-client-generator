package variant.kinds.api.model

import kotlin.String
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.serializer

@Serializable
public enum class Order {
  @SerialName("first")
  FIRST,
  @SerialName("last")
  LAST,
  ;

  public fun serialName(): String = Order.serializer().descriptor.getElementName(this.ordinal)
}
