package nullable.variants.api.model

import kotlin.Long
import kotlin.OptIn
import kotlin.String
import kotlin.collections.List
import kotlin.collections.Map
import kotlinx.serialization.EncodeDefault
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.serializer
import kotlinx.serialization.json.JsonElement

@Serializable
@OptIn(ExperimentalSerializationApi::class)
public data class Task(
  @EncodeDefault
  public val base: Base? = null,
  @EncodeDefault
  public val counts: Map<String, Long>? = null,
  public val createdAt: String? = null,
  @EncodeDefault
  public val due: String? = null,
  public val extended: Extended,
  @EncodeDefault
  public val legacy: Long? = null,
  @EncodeDefault
  public val level: Level? = null,
  @EncodeDefault
  public val maybeOwner: Owner? = null,
  @EncodeDefault
  public val maybeText: String? = null,
  public val mode: Mode? = Mode.SLOW,
  @EncodeDefault
  public val owner: Owner? = null,
  @EncodeDefault
  public val parent: MaybeParent? = null,
  @EncodeDefault
  public val priority: Long = 1,
  public val retries: Long? = 3,
  public val reviewers: List<Owner?>,
  public val single: Owner,
  public val status: Status? = null,
  @EncodeDefault
  public val tags: List<String>? = null,
  @EncodeDefault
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
