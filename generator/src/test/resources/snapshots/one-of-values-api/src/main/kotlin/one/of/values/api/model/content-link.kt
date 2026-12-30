package one.of.values.api.model

import kotlin.String
import kotlinx.serialization.Serializable

@Serializable
public data class `content-link`(
  public val name: String,
  public val target: String? = null,
) : AnyContent,
    `Get-contentResponse`
