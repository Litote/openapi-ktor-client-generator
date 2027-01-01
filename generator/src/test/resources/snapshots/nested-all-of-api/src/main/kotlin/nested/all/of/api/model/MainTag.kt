package nested.all.of.api.model

import kotlin.String
import kotlinx.serialization.Serializable

@Serializable
public data class MainTag(
  public val rank: String,
  public val `value`: String,
)
