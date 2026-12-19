package json.sequence.api.model

import kotlin.Long
import kotlin.String
import kotlinx.serialization.Serializable

@Serializable
public data class Event(
  public val id: Long,
  public val payload: String? = null,
  public val type: String,
)
