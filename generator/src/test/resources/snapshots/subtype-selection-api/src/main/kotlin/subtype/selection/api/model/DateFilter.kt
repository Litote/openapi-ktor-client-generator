package subtype.selection.api.model

import kotlin.String
import kotlinx.serialization.Serializable

@Serializable
public data class DateFilter(
  public val after: String? = null,
  public val before: String? = null,
  public val locale: String? = null,
) : CreateFilterRequest
