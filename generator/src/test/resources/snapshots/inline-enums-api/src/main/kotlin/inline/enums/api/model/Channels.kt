package `inline`.enums.api.model

import kotlin.String
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.serializer

@Serializable
public enum class Channels {
  @SerialName("e-mail")
  E_MAIL,
  @SerialName("sms")
  SMS,
  ;

  public fun serialName(): String = Channels.serializer().descriptor.getElementName(this.ordinal)
}
