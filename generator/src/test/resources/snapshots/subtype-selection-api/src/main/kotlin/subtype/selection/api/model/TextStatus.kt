package subtype.selection.api.model

import kotlin.String
import kotlinx.serialization.Serializable

@Serializable
public data class TextStatus(
  public val language: String? = null,
  public val status: String,
) : CreateStatusRequest,
    SetAttachmentsRequest
