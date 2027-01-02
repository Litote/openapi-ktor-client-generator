package clashing.names.api.model

import kotlin.String
import kotlinx.serialization.Serializable

@Serializable
public data class Exception(
  public val reason: String,
)
