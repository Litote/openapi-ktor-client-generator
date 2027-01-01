package shared.properties.api.model

import kotlin.String
import kotlinx.serialization.Serializable

@Serializable
public data class Created(
  public val createdBy: String,
  public val id: String,
  public val note: String? = null,
) : Event
