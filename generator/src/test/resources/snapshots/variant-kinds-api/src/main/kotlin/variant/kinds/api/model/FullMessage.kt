package variant.kinds.api.model

import kotlin.Boolean
import kotlin.String
import kotlinx.serialization.Serializable

@Serializable
public data class FullMessage(
  public val content: String? = null,
  public val tts: Boolean? = null,
) : OptionalMessage
