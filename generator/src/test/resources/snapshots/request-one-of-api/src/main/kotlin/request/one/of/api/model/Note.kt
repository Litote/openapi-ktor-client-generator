package request.one.of.api.model

import kotlin.String
import kotlinx.serialization.Serializable

@Serializable
public data class Note(
  public val text: String,
) : Item
