package nullable.variants.api.model

import kotlin.String
import kotlinx.serialization.Serializable

@Serializable
public data class Owner(
  public val name: String,
)
