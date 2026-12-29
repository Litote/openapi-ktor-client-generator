package shared.one.of.api.model

import kotlin.String
import kotlin.collections.List
import kotlinx.serialization.Serializable

@Serializable
public data class GroupChannel(
  public val id: String,
  public val recipients: List<String>,
) : CreateDmResponse
