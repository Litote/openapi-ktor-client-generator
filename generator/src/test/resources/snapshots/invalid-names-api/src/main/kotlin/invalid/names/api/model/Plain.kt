package invalid.names.api.model

import kotlin.Long
import kotlin.String
import kotlinx.serialization.Serializable

@Serializable
public data class Plain(
  public val label: String,
  public val size: Long,
) : AlertsAnyResponse()
