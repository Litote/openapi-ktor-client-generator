package range.response.api.model

import kotlin.String
import kotlinx.serialization.Serializable

@Serializable
public data class NotFound(
  public val id: String? = null,
)
