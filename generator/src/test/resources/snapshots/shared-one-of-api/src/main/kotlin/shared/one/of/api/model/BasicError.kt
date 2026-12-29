package shared.one.of.api.model

import kotlin.String
import kotlinx.serialization.Serializable

@Serializable
public data class BasicError(
  public val message: String? = null,
) : GetErrorResponse
