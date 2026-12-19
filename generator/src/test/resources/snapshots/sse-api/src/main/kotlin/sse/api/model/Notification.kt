package sse.api.model

import kotlin.Long
import kotlin.String
import kotlinx.serialization.Serializable

@Serializable
public data class Notification(
  public val id: Long,
  public val message: String,
)
