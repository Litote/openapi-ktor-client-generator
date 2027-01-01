package shared.properties.api.model

import kotlin.String
import kotlinx.serialization.Serializable

@Serializable
public data class AnimalDog(
  public val breed: String,
  public val name: String,
) : Animal
