package invalid.names.api.model

import kotlin.Long
import kotlin.String
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
public data class Reactions(
  @SerialName("*")
  public val asterisk: String? = null,
  @SerialName("@id")
  public val commercialAtId: String? = null,
  public val heart: Long? = null,
  public val id: String? = null,
  @SerialName("-1")
  public val minus1: Long,
  @SerialName("+1")
  public val plus1: Long,
)
