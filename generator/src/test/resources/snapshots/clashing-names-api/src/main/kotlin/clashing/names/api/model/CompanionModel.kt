package clashing.names.api.model

import kotlin.String
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.serializer

@Serializable
public data class CompanionModel(
  public val friend: CompanionModel? = null,
  public val kind: Kind,
) {
  @Serializable
  public enum class Kind {
    @SerialName("dog")
    DOG,
    @SerialName("cat")
    CAT,
    ;

    public fun serialName(): String = Kind.serializer().descriptor.getElementName(this.ordinal)
  }
}
