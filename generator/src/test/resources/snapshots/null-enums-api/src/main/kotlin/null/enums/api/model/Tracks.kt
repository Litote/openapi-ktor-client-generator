package `null`.enums.api.model

import kotlin.collections.List
import kotlinx.serialization.Serializable

@Serializable
public data class Tracks(
  public val tracks: List<Track?>,
)
