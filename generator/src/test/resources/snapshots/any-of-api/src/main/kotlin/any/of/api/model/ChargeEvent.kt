package any.of.api.model

import kotlin.String
import kotlinx.serialization.Serializable

@Serializable
public data class ChargeEvent(
  public val kind: String,
  override val `object`: EventObject,
) : Event
