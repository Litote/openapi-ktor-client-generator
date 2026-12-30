package `inline`.variants.api.model

import kotlin.String
import kotlin.collections.List
import kotlinx.serialization.Serializable

@Serializable
public data class DeleteLabelsRequestNames(
  public val names: List<String>,
) : DeleteLabelsRequest
