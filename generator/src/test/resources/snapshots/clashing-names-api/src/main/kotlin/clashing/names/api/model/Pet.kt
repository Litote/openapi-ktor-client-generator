package clashing.names.api.model

import kotlin.Long
import kotlin.String
import kotlinx.serialization.Serializable

@Serializable
public data class Pet(
  public val minimum: Long? = kotlin.Long.MIN_VALUE,
  public val name: String,
)
