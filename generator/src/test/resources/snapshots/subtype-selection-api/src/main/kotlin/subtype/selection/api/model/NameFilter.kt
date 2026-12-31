package subtype.selection.api.model

import kotlin.String
import kotlinx.serialization.Serializable

@Serializable
public data class NameFilter(
  public val locale: String? = null,
  public val name: String? = null,
) : CreateFilterRequest
