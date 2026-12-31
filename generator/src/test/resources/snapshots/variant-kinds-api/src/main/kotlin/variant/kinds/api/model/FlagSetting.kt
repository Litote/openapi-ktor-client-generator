package variant.kinds.api.model

import kotlin.Boolean
import kotlinx.serialization.Serializable

@Serializable
public data class FlagSetting(
  public val `value`: Boolean,
) : Setting
