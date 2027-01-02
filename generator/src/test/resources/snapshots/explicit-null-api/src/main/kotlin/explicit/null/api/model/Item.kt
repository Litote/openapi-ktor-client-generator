package explicit.`null`.api.model

import kotlin.String
import kotlinx.serialization.Serializable

@Serializable
public data class Item(
  public val description: String? = null,
  public val id: String,
  public val owner: Owner? = null,
)
