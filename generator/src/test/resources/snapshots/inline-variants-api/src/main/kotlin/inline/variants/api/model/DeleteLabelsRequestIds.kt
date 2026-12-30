package `inline`.variants.api.model

import kotlin.Long
import kotlin.collections.List
import kotlinx.serialization.Serializable

@Serializable
public data class DeleteLabelsRequestIds(
  public val ids: List<Long>,
) : DeleteLabelsRequest
