package union.properties.api.model

import kotlin.Int
import kotlin.String
import kotlinx.serialization.Serializable

@Serializable
public data class Contact(
  public val code: Int? = null,
  public val id: String,
  public val name: String? = null,
)
