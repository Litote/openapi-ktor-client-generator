package one.of.values.api.model

import kotlin.String
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.serializer

@Serializable
public enum class ChoiceMode {
  @SerialName("none")
  NONE,
  @SerialName("auto")
  AUTO,
  ;

  public fun serialName(): String = ChoiceMode.serializer().descriptor.getElementName(this.ordinal)
}
