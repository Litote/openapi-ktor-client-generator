package mastodon.api.model

import kotlin.String
import kotlin.collections.List
import kotlin.collections.Map
import kotlinx.serialization.Serializable

@Serializable
public data class ValidationError(
  public val details: Map<String, List<Details>>,
  public val error: String,
) {
  @Serializable
  public data class Details(
    public val description: String,
    public val error: String,
  )
}
