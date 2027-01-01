package parameter.styles.api.model

import kotlin.String
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.serializer

@Serializable
public enum class JsonOrder {
  @SerialName("asc")
  ASC,
  @SerialName("desc")
  DESC,
  ;

  public fun serialName(): String = JsonOrder.serializer().descriptor.getElementName(this.ordinal)
}
