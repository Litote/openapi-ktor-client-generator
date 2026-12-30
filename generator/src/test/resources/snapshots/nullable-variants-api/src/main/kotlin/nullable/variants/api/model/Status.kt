package nullable.variants.api.model

import kotlin.String
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.serializer

@Serializable
public enum class Status {
  @SerialName("open")
  OPEN,
  @SerialName("in-progress")
  IN_PROGRESS,
  ;

  public fun serialName(): String = Status.serializer().descriptor.getElementName(this.ordinal)
}
