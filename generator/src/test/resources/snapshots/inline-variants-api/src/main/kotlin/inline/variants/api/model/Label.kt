package `inline`.variants.api.model

import kotlin.String
import kotlinx.serialization.Serializable

@Serializable
public data class Label(
  public val name: String,
) : SettingsContent,
    SetLabelsRequest,
    SetLabelsResponse
