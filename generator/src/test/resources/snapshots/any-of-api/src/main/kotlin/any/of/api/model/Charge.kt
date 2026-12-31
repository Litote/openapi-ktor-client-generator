package any.of.api.model

import kotlin.String
import kotlin.collections.List
import kotlin.collections.Map
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement

@Serializable
public data class Charge(
  public val amount: ChargeAmount? = null,
  public val choices: JsonElement? = null,
  public val customer: ChargeCustomer,
  public val details: Details? = null,
  public val free: JsonElement? = null,
  public val id: String,
  public val mixed: JsonElement? = null,
  public val mode: JsonElement? = null,
  public val nested: ChargeNested? = null,
  public val parties: Map<String, ChargeParties>? = null,
  public val refunds: List<ChargeRefunds>? = null,
  public val same: ChargeSame? = null,
  public val source: ChargeSource? = null,
  public val text: String? = null,
) : EventObject {
  @Serializable
  public data class Details(
    public val owner: ChargeDetailsOwner? = null,
  )
}
