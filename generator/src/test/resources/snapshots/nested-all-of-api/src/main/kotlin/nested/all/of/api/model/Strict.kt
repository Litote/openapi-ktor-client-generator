package nested.all.of.api.model

import kotlin.Int
import kotlin.String
import kotlinx.serialization.Serializable

@Serializable
public data class Strict(
  override val comment: String,
  override val id: String,
  override val level: Middle.Level? = null,
  override val origin: String,
  public val size: Int,
  override val status: Base.Status,
) : Pair,
    Middle
