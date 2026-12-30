package `inline`.variants.api.model

import kotlin.Long
import kotlinx.serialization.Serializable

@Serializable
public data class SetLabelsRequestLabelId(
  public val id: Long,
) : SetLabelsRequest
