package shared.properties.api.model

import kotlin.Boolean
import kotlin.Int
import kotlin.String
import kotlinx.serialization.Serializable

@Serializable
public data class Lion(
  public val claws: Int,
  public val mane: Boolean,
  public val name: String,
) : Feline
