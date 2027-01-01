package shared.properties.api.model

import kotlin.Int
import kotlin.String
import kotlinx.serialization.Serializable

@Serializable
public data class FelineCat(
  public val claws: Int,
  public val lives: Int,
  public val name: String,
) : Feline
