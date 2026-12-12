package model.fidelity.api.model

import kotlin.Long
import kotlin.String
import kotlinx.serialization.Serializable

@Serializable
public data class Account(
  public val id: Long? = null,
  public val name: String,
  public val password: String? = null,
) : CurrentAccountResponse()
