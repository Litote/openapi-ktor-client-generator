package `inline`.enums.api.model

import kotlin.String
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.serializer

@Serializable
public enum class Color {
  @SerialName("dark-red")
  DARK_RED,
  @SerialName("blue")
  BLUE,
  ;

  public fun serialName(): String = Color.serializer().descriptor.getElementName(this.ordinal)
}
