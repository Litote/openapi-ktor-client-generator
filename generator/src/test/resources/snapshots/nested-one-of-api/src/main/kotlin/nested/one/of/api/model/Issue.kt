package nested.one.of.api.model

import kotlin.String
import kotlin.collections.List
import kotlin.collections.Map
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement

@Serializable
public data class Issue(
  public val assignee: IssueAssignee? = null,
  public val fields: Map<String, IssueFields>? = null,
  public val labels: List<IssueLabels>? = null,
  public val milestone: User? = null,
  public val owner: Owner,
  public val payload: JsonElement? = null,
  public val state: JsonElement? = null,
  public val title: IssueTitle,
)
