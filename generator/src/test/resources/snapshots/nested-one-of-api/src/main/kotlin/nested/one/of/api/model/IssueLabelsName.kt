package nested.one.of.api.model

import kotlin.String
import kotlinx.serialization.Serializable

@Serializable
public data class IssueLabelsName(
  public val color: String? = null,
  public val name: String,
) : IssueLabels
