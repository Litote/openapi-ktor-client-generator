package variant.kinds.api.model

import kotlin.String
import kotlinx.serialization.Serializable

@Serializable
public data class PartialMessage(
  public val content: String? = null,
) : OptionalMessage
