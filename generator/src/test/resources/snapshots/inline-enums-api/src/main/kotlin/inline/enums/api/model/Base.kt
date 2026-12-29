package `inline`.enums.api.model

import kotlin.String
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.serializer

public interface Base {
  public val kind: Kind

  public val label: String

  public val origin: Origin?

  public val precision: Precision?

  @Serializable
  public enum class Kind {
    @SerialName("order")
    ORDER,
    @SerialName("invoice")
    INVOICE,
    ;

    public fun serialName(): String = Kind.serializer().descriptor.getElementName(this.ordinal)
  }

  @Serializable
  public data class Origin(
    public val country: String? = null,
  )

  @Serializable
  public enum class Precision {
    @SerialName("1d")
    `1D`,
    @SerialName("month")
    MONTH,
    ;

    public fun serialName(): String = Precision.serializer().descriptor.getElementName(this.ordinal)
  }
}
