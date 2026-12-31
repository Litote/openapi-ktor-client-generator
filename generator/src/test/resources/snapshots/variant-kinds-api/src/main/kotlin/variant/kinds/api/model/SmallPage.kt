package variant.kinds.api.model

import kotlin.Int
import kotlin.String
import kotlinx.serialization.Serializable

@Serializable
public data class SmallPage(
  public val id: String,
  public val next: Int? = null,
) : Page
