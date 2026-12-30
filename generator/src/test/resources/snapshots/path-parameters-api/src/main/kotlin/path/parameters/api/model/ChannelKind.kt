package path.parameters.api.model

import kotlin.String
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.serializer

@Serializable
public enum class ChannelKind {
  @SerialName("general")
  GENERAL,
  @SerialName("private/team")
  PRIVATE_TEAM,
  ;

  public fun serialName(): String = ChannelKind.serializer().descriptor.getElementName(this.ordinal)
}
