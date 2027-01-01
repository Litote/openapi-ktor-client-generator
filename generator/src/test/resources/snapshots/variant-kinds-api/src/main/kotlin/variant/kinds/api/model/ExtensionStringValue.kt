package variant.kinds.api.model

import kotlin.String
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.serializer

@Serializable
public enum class ExtensionStringValue {
  @SerialName("none")
  NONE,
  ;

  public fun serialName(): String = ExtensionStringValue.serializer().descriptor.getElementName(this.ordinal)
}
