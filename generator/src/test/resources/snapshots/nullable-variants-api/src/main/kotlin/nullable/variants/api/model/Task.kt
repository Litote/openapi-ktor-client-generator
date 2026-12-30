package nullable.variants.api.model

import kotlin.Long
import kotlin.String
import kotlin.collections.List
import kotlin.collections.Map
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.serializer
import kotlinx.serialization.json.JsonElement

@Serializable
public data class Task(
  public val base: Base? = null,
  public val counts: Map<String, Long>? = null,
  public val due: String? = null,
  public val extended: Extended,
  public val legacy: Long? = null,
  public val level: Level? = null,
  public val maybeOwner: Owner? = null,
  public val maybeText: String? = null,
  public val mode: Mode? = Mode.SLOW,
  public val owner: Owner? = null,
  public val parent: MaybeParent? = null,
  public val retries: Long? = 3,
  public val reviewers: List<Owner?>,
  public val single: Owner,
  public val status: Status? = null,
  public val tags: List<String>? = null,
  public val title: String? = null,
  public val union: JsonElement? = null,
) {
  @Serializable
  public enum class Level {
    @SerialName("low")
    LOW,
    @SerialName("high")
    HIGH,
    ;

    public fun serialName(): String = Level.serializer().descriptor.getElementName(this.ordinal)
  }

  @Serializable
  public enum class Mode {
    @SerialName("fast")
    FAST,
    @SerialName("slow")
    SLOW,
    ;

    public fun serialName(): String = Mode.serializer().descriptor.getElementName(this.ordinal)
  }
}
