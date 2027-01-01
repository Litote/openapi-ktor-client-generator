@file:OptIn(ExperimentalSerializationApi::class)

package variant.kinds.api.model

import kotlin.OptIn
import kotlin.jvm.JvmInline
import kotlinx.serialization.DeserializationStrategy
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonContentPolymorphicSerializer
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonPrimitive

@Serializable(with = RankingRule.Companion::class)
public sealed interface RankingRule {
  @Serializable
  @JvmInline
  public value class StringValue(
    public val `value`: RankingRuleStringValue,
  ) : RankingRule

  @Serializable
  @JvmInline
  public value class StringValue2(
    public val `value`: RankingRuleStringValue_2,
  ) : RankingRule

  @Serializable
  @JvmInline
  public value class Order(
    public val `value`: variant.kinds.api.model.Order,
  ) : RankingRule

  public companion object : JsonContentPolymorphicSerializer<RankingRule>(RankingRule::class) {
    override fun selectDeserializer(element: JsonElement): DeserializationStrategy<RankingRule> = when {
      element is JsonPrimitive && element.isString && element.content in setOf("typo", "sort") -> StringValue2.serializer()
      element is JsonPrimitive && element.isString && element.content in setOf("first", "last") -> Order.serializer()
      element is JsonPrimitive && element.isString -> StringValue.serializer()
      else -> RankingRuleAsc.serializer()
    }
  }
}
