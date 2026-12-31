package nested.all.of.api.model

import kotlin.String
import kotlinx.serialization.Serializable

@Serializable
public data class Shared(
  override val comment: String? = null,
  override val id: String,
  public val owner: String,
  override val status: Base.Status? = null,
) : Base
