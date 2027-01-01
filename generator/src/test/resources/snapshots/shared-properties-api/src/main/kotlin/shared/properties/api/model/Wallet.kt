package shared.properties.api.model

import kotlinx.serialization.Serializable

@Serializable
public data class Wallet(
  public val card: Card,
  public val iban: Iban? = null,
)
