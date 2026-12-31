package variant.kinds.api.model

import kotlin.Int
import kotlin.collections.List
import kotlinx.serialization.Serializable

@Serializable
public data class ListSetting(
  public val `value`: List<Int>,
) : Setting
