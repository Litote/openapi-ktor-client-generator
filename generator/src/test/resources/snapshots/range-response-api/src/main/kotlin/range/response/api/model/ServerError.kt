package range.response.api.model

import kotlin.String
import kotlinx.serialization.Serializable

@Serializable
public data class ServerError(
  public val traceId: String? = null,
)
