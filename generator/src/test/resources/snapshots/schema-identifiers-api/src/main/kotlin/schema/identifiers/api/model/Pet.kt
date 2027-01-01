package schema.identifiers.api.model

import kotlin.Long
import kotlin.collections.List
import kotlinx.serialization.Serializable

@Serializable
public data class Pet(
  public val categories: List<Category>? = null,
  public val details: PetDetails? = null,
  public val detailsId: Long? = null,
  public val place: Place? = null,
)
