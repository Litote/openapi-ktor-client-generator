package raw.bodies.api.model

import kotlin.String
import kotlinx.serialization.Serializable

@Serializable
public data class Document(
  public val title: String,
)
