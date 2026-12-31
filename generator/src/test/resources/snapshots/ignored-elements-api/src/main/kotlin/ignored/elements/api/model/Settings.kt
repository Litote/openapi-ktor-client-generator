package ignored.elements.api.model

import kotlin.Long
import kotlin.String
import kotlinx.serialization.Serializable

@Serializable
public data class Settings(
  public val name: String? = null,
  public val nested: Nested? = null,
) {
  @Serializable
  public data class Nested(
    public val size: Long? = null,
  )
}
