package any.of.api.model

import kotlin.Int
import kotlin.String
import kotlinx.serialization.Serializable

@Serializable
public data class Order(
  override val id: String,
  public val total: Int,
) : Document,
    Resource
