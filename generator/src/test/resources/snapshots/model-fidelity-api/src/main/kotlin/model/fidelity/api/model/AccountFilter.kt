package model.fidelity.api.model

import kotlin.String
import kotlinx.serialization.Serializable

@Serializable
public data class AccountFilter(
  public val name: String? = null,
)
