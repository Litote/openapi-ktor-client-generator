package variant.kinds.api.model

import kotlin.String
import kotlinx.serialization.Serializable

@Serializable
public data class RankingRuleAsc(
  public val asc: String,
) : RankingRule
