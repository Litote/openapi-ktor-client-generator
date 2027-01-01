package shared.properties.api.model

import kotlin.String
import kotlinx.serialization.Serializable

@Serializable
public data class GetTransferResponseCard(
  public val number: String,
  public val reason: String,
) : GetTransferResponse
