package variant.kinds.api.model

import kotlin.Int
import kotlinx.serialization.Serializable

@Serializable
public data class NumberSetting(
  public val `value`: Int,
) : Setting
