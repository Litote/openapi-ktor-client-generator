package any.of.api.model

import kotlin.String
import kotlinx.serialization.Serializable

@Serializable
public data class Invoice(
  override val id: String,
  public val number: String,
) : Document,
    Resource
