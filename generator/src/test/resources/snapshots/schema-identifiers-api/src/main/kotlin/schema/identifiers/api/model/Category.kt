package schema.identifiers.api.model

import kotlin.String
import kotlinx.serialization.Serializable

@Serializable
public data class Category(
  public val name: String? = null,
)
