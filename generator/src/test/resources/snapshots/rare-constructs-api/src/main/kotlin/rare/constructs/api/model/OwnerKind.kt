package rare.constructs.api.model

import kotlin.String
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.serializer

@Serializable
public enum class OwnerKind {
  @SerialName("person")
  PERSON,
  @SerialName("company")
  COMPANY,
  ;

  public fun serialName(): String = OwnerKind.serializer().descriptor.getElementName(this.ordinal)
}
