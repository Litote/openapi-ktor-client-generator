package schema.identifiers.api.model

import kotlin.String
import kotlinx.serialization.Serializable

@Serializable
public data class Place(
  public val inside: Place? = null,
  public val name: String? = null,
)
