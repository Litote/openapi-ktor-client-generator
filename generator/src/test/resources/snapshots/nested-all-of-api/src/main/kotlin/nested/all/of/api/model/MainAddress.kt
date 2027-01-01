package nested.all.of.api.model

import kotlin.String
import kotlinx.serialization.Serializable

@Serializable
public data class MainAddress(
  public val floor: String,
  public val street: String,
)
