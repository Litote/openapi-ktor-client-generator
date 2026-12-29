package shared.one.of.api.model

import kotlin.String
import kotlinx.serialization.Serializable

@Serializable
public data class RuleError(
  public val message: String? = null,
  public val rule: String? = null,
) : GetErrorResponse
