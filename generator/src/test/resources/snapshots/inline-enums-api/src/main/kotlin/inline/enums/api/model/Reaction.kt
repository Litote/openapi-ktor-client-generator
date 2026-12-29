package `inline`.enums.api.model

import kotlin.String
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.serializer

@Serializable
public enum class Reaction {
  @SerialName("+1")
  PLUS_1,
  @SerialName("-1")
  MINUS_1,
  @SerialName("heart")
  HEART,
  ;

  public fun serialName(): String = Reaction.serializer().descriptor.getElementName(this.ordinal)
}
