package nullable.variants.api.model

import kotlin.String
import kotlinx.serialization.Serializable

@Serializable
public data class Extended(
  public val code: String,
  public val extra: String? = null,
)
