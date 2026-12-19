package sse.api.model

import kotlin.String
import kotlinx.serialization.Serializable

@Serializable
public data class Problem(
  public val title: String? = null,
)
