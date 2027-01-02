package rare.constructs.api.model

import kotlin.String
import kotlin.collections.List
import kotlinx.serialization.Serializable

@Serializable
public data class Node(
  public val children: List<Node>? = null,
  public val label: String,
)
