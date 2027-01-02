package rare.constructs.api.model

import kotlin.String
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.serializer

@Serializable
public data class Owner(
  public val address: Address,
  public val kind: Kind? = null,
  public val name: String,
) {
  @Serializable
  public data class Address(
    public val city: String,
    public val previous: OwnerAddress? = null,
  )

  @Serializable
  public enum class Kind {
    @SerialName("person")
    PERSON,
    @SerialName("company")
    COMPANY,
    ;

    public fun serialName(): String = Kind.serializer().descriptor.getElementName(this.ordinal)
  }
}
