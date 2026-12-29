package `inline`.enums.api.model

import kotlin.Long
import kotlin.String
import kotlin.collections.List
import kotlin.collections.Map
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.serializer
import kotlinx.serialization.json.JsonElement

@Serializable
public data class Order(
  public val address: Address? = null,
  public val channels: Map<String, Channels>? = null,
  public val freeMap: Map<String, JsonElement>? = null,
  public val id: String,
  override val kind: Base.Kind,
  override val label: String,
  public val labels: Map<String, String>? = null,
  public val lines: List<Map<String, JsonElement>>? = null,
  public val metadata: Map<String, JsonElement>? = null,
  override val origin: Base.Origin? = null,
  override val precision: Base.Precision? = Base.Precision.`1D`,
  public val priority: Long? = 1,
  public val reaction: Reaction? = null,
  public val `sealed`: JsonElement? = null,
  public val sort: Sort? = Sort.MINUS_NAME,
  public val statusByItem: Map<String, StatusByItem>? = null,
  public val stocks: Map<String, List<Stock>>? = null,
  public val tree: Map<String, JsonElement>? = null,
) : Base {
  @Serializable
  public data class Address(
    public val city: String? = null,
  )

  @Serializable
  public enum class Sort {
    @SerialName("name")
    NAME,
    @SerialName("-name")
    MINUS_NAME,
    ;

    public fun serialName(): String = Sort.serializer().descriptor.getElementName(this.ordinal)
  }

  @Serializable
  public enum class StatusByItem {
    @SerialName("new")
    NEW,
    @SerialName("sent")
    SENT,
    ;

    public fun serialName(): String = StatusByItem.serializer().descriptor.getElementName(this.ordinal)
  }
}
