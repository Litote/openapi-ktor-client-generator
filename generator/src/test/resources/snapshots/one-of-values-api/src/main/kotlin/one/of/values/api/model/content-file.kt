package one.of.values.api.model

import kotlin.Long
import kotlin.String
import kotlinx.serialization.Serializable

@Serializable
public data class `content-file`(
  public val name: String,
  public val size: Long,
) : `Get-contentResponse`
