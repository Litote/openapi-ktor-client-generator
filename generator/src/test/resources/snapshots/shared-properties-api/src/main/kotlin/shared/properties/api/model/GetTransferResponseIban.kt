package shared.properties.api.model

import kotlin.String
import kotlinx.serialization.Serializable

@Serializable
public data class GetTransferResponseIban(
  public val iban: String,
  public val reason: String,
) : GetTransferResponse
