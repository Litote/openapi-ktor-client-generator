package shared.properties.api.model

import kotlin.String
import kotlinx.serialization.Serializable

@Serializable
public data class Numbered(
  public val country: String,
  public val number: String,
) : HolderComplete
