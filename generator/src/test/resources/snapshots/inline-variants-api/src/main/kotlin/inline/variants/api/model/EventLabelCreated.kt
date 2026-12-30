package `inline`.variants.api.model

import kotlin.String
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.serializer

@Serializable
public data class EventLabelCreated(
  public val `data`: Label,
  public val event: Event,
) : Event {
  @Serializable
  public enum class Event {
    @SerialName("label.created")
    LABEL_CREATED,
    ;

    public fun serialName(): String = Event.serializer().descriptor.getElementName(this.ordinal)
  }
}
