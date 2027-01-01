package shared.properties.api.model

import kotlin.String
import kotlinx.serialization.Serializable

@Serializable
public data class HolderHistoryDog(
  public val at: String,
  public val breed: String,
) : HolderHistory
