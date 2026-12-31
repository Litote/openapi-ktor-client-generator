package shared.one.of.api.model

import kotlin.String
import kotlinx.serialization.Serializable

@Serializable
public data class Dog(
  public val breed: String,
) : UnusedAnimal
