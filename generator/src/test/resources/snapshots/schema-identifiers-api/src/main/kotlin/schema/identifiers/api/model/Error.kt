package schema.identifiers.api.model

import kotlin.String
import kotlinx.serialization.Serializable

@Serializable
public data class Error(
  public val cause: Error? = null,
  public val message: String? = null,
)
