package variant.kinds.api.model

import kotlin.String
import kotlin.collections.List
import kotlinx.serialization.Serializable

@Serializable
public data class DetailedError(
  public val errors: List<Errors>? = null,
  public val message: String,
) : Error {
  @Serializable
  public data class Errors(
    public val code: String,
  )
}
