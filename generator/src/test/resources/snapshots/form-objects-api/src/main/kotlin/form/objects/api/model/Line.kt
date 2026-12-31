package form.objects.api.model

import kotlin.Long
import kotlin.String
import kotlin.collections.List
import kotlinx.serialization.Serializable

@Serializable
public data class Line(
  public val options: List<String>? = null,
  public val quantity: Long? = null,
  public val sku: String,
)
