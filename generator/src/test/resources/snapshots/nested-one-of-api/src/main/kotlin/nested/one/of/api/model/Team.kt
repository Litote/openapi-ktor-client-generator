package nested.one.of.api.model

import kotlin.String
import kotlinx.serialization.Serializable

@Serializable
public data class Team(
  public val slug: String,
) : Owner
