package any.of.api.model

import kotlin.collections.List
import kotlinx.serialization.Serializable

@Serializable
public data class TextChoices(
  public val choices: List<Card>? = null,
)
