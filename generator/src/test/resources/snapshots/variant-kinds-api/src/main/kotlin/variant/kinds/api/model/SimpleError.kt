package variant.kinds.api.model

import kotlin.String
import kotlin.collections.List
import kotlinx.serialization.Serializable

@Serializable
public data class SimpleError(
  public val errors: List<String>? = null,
  public val message: String,
) : Error
