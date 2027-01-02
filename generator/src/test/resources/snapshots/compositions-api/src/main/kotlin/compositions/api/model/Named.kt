package compositions.api.model

import kotlin.String
import kotlinx.serialization.Serializable

@Serializable
public data class Named(
  public val label: String,
)
