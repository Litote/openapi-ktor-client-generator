package any.of.api.model

import kotlin.collections.List
import kotlinx.serialization.Serializable

@Serializable
public data class NumberChoices(
  public val choices: List<Account>? = null,
)
