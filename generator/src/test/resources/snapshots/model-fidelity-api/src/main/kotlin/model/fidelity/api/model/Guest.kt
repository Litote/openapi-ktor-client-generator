package model.fidelity.api.model

import kotlin.String
import kotlinx.serialization.Serializable

@Serializable
public data class Guest(
  public val nickname: String,
) : CurrentAccountResponse()
