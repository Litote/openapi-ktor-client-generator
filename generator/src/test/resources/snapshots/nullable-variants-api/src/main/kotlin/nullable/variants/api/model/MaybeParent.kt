package nullable.variants.api.model

import kotlin.String
import kotlinx.serialization.Serializable

@Serializable
public data class MaybeParent(
  public val id: String,
)
