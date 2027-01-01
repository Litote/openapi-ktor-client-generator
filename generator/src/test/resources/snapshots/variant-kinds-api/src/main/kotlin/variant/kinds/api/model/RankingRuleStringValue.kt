package variant.kinds.api.model

import kotlin.String
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.serializer

@Serializable
public enum class RankingRuleStringValue {
  @SerialName("words")
  WORDS,
  @SerialName("typo")
  TYPO,
  @SerialName("sort")
  SORT,
  ;

  public fun serialName(): String = RankingRuleStringValue.serializer().descriptor.getElementName(this.ordinal)
}
