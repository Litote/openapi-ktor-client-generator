package `inline`.items.api.model

import kotlin.String
import kotlinx.serialization.Serializable

@Serializable
public data class Mode(
  public val kind: String,
) : Choice
