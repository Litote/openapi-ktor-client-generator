package rare.constructs.api.model

import kotlinx.serialization.Serializable

@Serializable
public data class Tree(
  public val other: Node? = null,
  public val root: Node,
)
