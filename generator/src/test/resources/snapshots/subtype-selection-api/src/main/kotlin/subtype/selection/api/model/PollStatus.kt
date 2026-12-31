package subtype.selection.api.model

import kotlin.String
import kotlinx.serialization.Serializable

@Serializable
public data class PollStatus(
  public val language: String? = null,
  public val poll: Label,
  public val status: String? = null,
) : CreateStatusRequest,
    SetAttachmentsRequest
