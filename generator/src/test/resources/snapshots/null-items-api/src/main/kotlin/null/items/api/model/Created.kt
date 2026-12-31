package `null`.items.api.model

import kotlin.String
import kotlinx.serialization.Serializable

@Serializable
public data class Created(
  public val author: String,
) : Event,
    LastEvent
