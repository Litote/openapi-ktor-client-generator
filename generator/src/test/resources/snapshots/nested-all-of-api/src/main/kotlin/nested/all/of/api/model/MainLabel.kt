package nested.all.of.api.model

import kotlin.String
import kotlinx.serialization.Serializable

@Serializable
public data class MainLabel(
  public val color: String,
  public val text: String,
)
