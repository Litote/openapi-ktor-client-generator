package sse.api.model

import kotlin.Double
import kotlinx.serialization.Serializable

@Serializable
public data class Tick(
  public val `value`: Double,
)
