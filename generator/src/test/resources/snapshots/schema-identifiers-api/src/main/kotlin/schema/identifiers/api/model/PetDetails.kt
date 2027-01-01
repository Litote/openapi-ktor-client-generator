package schema.identifiers.api.model

import kotlin.Long
import kotlin.String
import kotlinx.serialization.Serializable

@Serializable
public data class PetDetails(
  public val category: Category? = null,
  public val id: Long? = null,
  public val parentId: Long? = null,
  public val place: Place? = null,
) {
  @Serializable
  public data class Place(
    public val inside: schema.identifiers.api.model.Place? = null,
    public val name: String? = null,
  )
}
