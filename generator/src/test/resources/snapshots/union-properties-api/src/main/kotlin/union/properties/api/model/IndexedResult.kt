package union.properties.api.model

import kotlin.Int
import kotlin.String
import kotlinx.serialization.Serializable

@Serializable
public data class IndexedResult(
  public val index: String,
  public val limit: Int? = null,
  public val page: Int? = null,
  public val query: String,
  public val total: Int,
)
