package union.properties.api.model

import kotlin.Boolean
import kotlin.String
import kotlinx.serialization.Serializable

@Serializable
public data class Asset(
  public val executable: Boolean? = null,
  public val rawContent: String? = null,
  public val textContent: String? = null,
)
