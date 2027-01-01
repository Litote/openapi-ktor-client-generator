package nested.all.of.api.model

import kotlin.String
import kotlin.collections.List
import kotlin.collections.Map
import kotlinx.serialization.Serializable

@Serializable
public data class Group(
  public val addresses: List<Address>? = null,
  public val labels: Map<String, Label>? = null,
  public val mainAddress: MainAddress? = null,
  public val mainContact: MainContact? = null,
  public val mainLabel: MainLabel? = null,
  public val mainTag: MainTag? = null,
  public val owner: Owner? = null,
  public val tags: List<Tag>? = null,
) {
  @Serializable
  public data class Owner(
    public val contact: Contact? = null,
  )
}
