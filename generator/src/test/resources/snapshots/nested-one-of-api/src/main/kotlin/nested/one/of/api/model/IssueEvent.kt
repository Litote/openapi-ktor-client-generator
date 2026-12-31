package nested.one.of.api.model

import kotlin.String
import kotlinx.serialization.Serializable

@Serializable
public data class IssueEvent(
  override val actor: User? = null,
  public val issue: String,
  override val subject: EventSubject,
) : Event
