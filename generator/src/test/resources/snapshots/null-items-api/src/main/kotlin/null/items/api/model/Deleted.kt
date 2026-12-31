package `null`.items.api.model

import kotlin.String
import kotlinx.serialization.Serializable

@Serializable
public data class Deleted(
  public val reason: String,
) : Event,
    LastEvent
