package nested.one.of.api.model

import kotlin.String
import kotlinx.serialization.Serializable

@Serializable
public data class User(
  public val login: String,
) : Owner,
    IssueAssignee,
    EventActor,
    GetMembersResponseBody,
    SetMembersRequest
