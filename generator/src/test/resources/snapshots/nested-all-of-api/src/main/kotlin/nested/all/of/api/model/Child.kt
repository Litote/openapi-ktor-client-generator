package nested.all.of.api.model

import kotlin.String
import kotlinx.serialization.Serializable

@Serializable
public data class Child(
  override val comment: String? = null,
  override val id: String,
  override val level: Middle.Level? = null,
  public val note: String? = null,
  override val origin: String,
  override val status: Base.Status? = null,
) : Pair,
    Middle
