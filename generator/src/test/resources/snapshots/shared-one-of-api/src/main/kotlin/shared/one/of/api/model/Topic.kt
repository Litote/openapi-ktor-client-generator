package shared.one.of.api.model

import kotlin.String
import kotlinx.serialization.Serializable

@Serializable
public data class Topic(
  public val title: String,
)
