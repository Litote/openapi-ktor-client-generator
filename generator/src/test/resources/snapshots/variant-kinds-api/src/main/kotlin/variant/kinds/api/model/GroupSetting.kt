package variant.kinds.api.model

import kotlinx.serialization.Serializable

@Serializable
public data class GroupSetting(
  public val `value`: Label,
) : Setting
