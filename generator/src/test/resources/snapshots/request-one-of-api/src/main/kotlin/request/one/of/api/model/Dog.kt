package request.one.of.api.model

import kotlin.String
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.serializer

@Serializable
@SerialName("dog")
public data class Dog(
  public val bark: String,
  public val petType: PetType,
) : Pet {
  @Serializable
  public enum class PetType {
    @SerialName("dog")
    DOG,
    ;

    public fun serialName(): String = PetType.serializer().descriptor.getElementName(this.ordinal)
  }
}
