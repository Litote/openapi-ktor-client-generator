package union.properties.api.model

import kotlin.Int
import kotlin.String
import kotlinx.serialization.Serializable

@Serializable
public data class SearchResult(
  public val limit: Int? = null,
  public val page: Int? = null,
  public val query: String,
  public val total: Int,
)
