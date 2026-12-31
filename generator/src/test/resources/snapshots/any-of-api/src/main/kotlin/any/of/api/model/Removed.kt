package any.of.api.model

import kotlin.String
import kotlinx.serialization.Serializable

@Serializable
public data class Removed(
  public val id: String? = null,
  public val type: String,
) : Change
