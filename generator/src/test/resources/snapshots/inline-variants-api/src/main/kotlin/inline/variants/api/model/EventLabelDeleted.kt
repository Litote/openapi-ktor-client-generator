package `inline`.variants.api.model

import kotlin.String
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.serializer

@Serializable
public data class EventLabelDeleted(
  public val `data`: String,
  public val event: Event,
) : Event {
  @Serializable
  public enum class Event {
    @SerialName("label.deleted")
    LABEL_DELETED,
    ;

    public fun serialName(): String = Event.serializer().descriptor.getElementName(this.ordinal)
  }
}
