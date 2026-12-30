package `inline`.variants.api.model

import kotlin.String
import kotlinx.serialization.Serializable

@Serializable
public data class SendClosedRequestNamedLabel(
  public val name: String,
) : SendClosedRequest
