package invalid.names.api.model

import kotlin.String
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
public data class BillingAlert_2(
  @SerialName("_links")
  public val links: Links? = null,
  public val id: String,
  public val kind: BillingAlertKind? = null,
  public val level: `alert-level`? = null,
  public val other: BillingAlert? = null,
  public val reactions: Reactions? = null,
) : AlertsAnyResponse() {
  @Serializable
  public data class Links(
    public val self: String? = null,
  )
}
