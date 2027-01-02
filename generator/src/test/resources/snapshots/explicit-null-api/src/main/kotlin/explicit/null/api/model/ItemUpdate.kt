package explicit.`null`.api.model

import explicit.`null`.api.client.Optional
import kotlin.Long
import kotlin.OptIn
import kotlin.String
import kotlin.collections.List
import kotlinx.serialization.EncodeDefault
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.serializer
import kotlinx.serialization.json.JsonElement

@Serializable
@OptIn(ExperimentalSerializationApi::class)
public data class ItemUpdate(
  public val color: String? = "blue",
  @EncodeDefault(EncodeDefault.Mode.NEVER)
  public val description: Optional<String?> = Optional.Absent,
  @EncodeDefault(EncodeDefault.Mode.NEVER)
  public val details: Optional<Details?> = Optional.Absent,
  public val metadata: JsonElement? = null,
  @EncodeDefault
  public val note: String? = null,
  @EncodeDefault(EncodeDefault.Mode.NEVER)
  public val owner: Optional<Owner?> = Optional.Absent,
  @EncodeDefault(EncodeDefault.Mode.NEVER)
  public val priority: Optional<Long?> = Optional.Absent,
  public val revision: Long? = null,
  @EncodeDefault(EncodeDefault.Mode.NEVER)
  public val status: Optional<Status?> = Optional.Absent,
  @EncodeDefault(EncodeDefault.Mode.NEVER)
  public val tags: Optional<List<String>?> = Optional.Absent,
  public val title: String? = null,
) {
  @Serializable
  @OptIn(ExperimentalSerializationApi::class)
  public data class Details(
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    @SerialName("due_date")
    public val dueDate: Optional<String?> = Optional.Absent,
  )

  @Serializable
  public enum class Status {
    @SerialName("open")
    OPEN,
    @SerialName("closed")
    CLOSED,
    ;

    public fun serialName(): String = Status.serializer().descriptor.getElementName(this.ordinal)
  }
}
