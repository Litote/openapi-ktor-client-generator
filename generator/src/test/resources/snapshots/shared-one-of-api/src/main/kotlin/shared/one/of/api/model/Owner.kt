package shared.one.of.api.model

import kotlinx.serialization.Serializable

@Serializable
public data class Owner(
  public val animal: UnusedAnimal,
)
