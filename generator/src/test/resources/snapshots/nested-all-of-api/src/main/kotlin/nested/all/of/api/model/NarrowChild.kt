package nested.all.of.api.model

import kotlin.Int
import kotlin.String
import kotlinx.serialization.Serializable

@Serializable
public data class NarrowChild(
  override val comment: String,
  override val extra: String? = null,
  override val id: String,
  public val rank: Int,
  override val status: Base.Status? = null,
) : Narrow
