package sse.api.model

import kotlin.String
import kotlinx.serialization.Serializable

@Serializable
public data class Prompt(
  public val text: String,
)
