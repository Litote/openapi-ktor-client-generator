package shared.one.of.api.model

import kotlin.Long
import kotlinx.serialization.Serializable

@Serializable
public data class Cat(
  public val lives: Long,
) : UnusedAnimal
