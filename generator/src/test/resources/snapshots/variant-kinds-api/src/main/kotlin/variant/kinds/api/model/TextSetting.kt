package variant.kinds.api.model

import kotlin.String
import kotlinx.serialization.Serializable

@Serializable
public data class TextSetting(
  public val `value`: String,
) : Setting
