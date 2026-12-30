package invalid.names.api.model

import kotlin.String
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.serializer

@Serializable
public enum class BillingAlertKind {
  @SerialName("a")
  A,
  @SerialName("b")
  B,
  ;

  public fun serialName(): String = BillingAlertKind.serializer().descriptor.getElementName(this.ordinal)
}
