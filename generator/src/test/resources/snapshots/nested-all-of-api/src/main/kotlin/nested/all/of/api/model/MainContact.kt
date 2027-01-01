package nested.all.of.api.model

import kotlin.String
import kotlinx.serialization.Serializable

@Serializable
public data class MainContact(
  public val email: String,
  public val phone: String,
)
