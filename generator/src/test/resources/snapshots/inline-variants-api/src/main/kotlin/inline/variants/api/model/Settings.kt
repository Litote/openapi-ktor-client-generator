package `inline`.variants.api.model

import kotlin.collections.List
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement

@Serializable
public data class Settings(
  public val closed: Closed? = null,
  public val content: SettingsContent,
  public val free: JsonElement? = null,
  public val modalities: List<Modalities>? = null,
  public val union: JsonElement? = null,
)
