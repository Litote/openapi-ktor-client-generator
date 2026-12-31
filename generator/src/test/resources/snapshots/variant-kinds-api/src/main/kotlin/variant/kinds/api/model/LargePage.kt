package variant.kinds.api.model

import kotlin.Int
import kotlin.String
import kotlinx.serialization.Serializable

@Serializable
public data class LargePage(
  public val id: String,
  public val next: String? = null,
  public val total: Int? = null,
) : Page
