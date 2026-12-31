package `null`.items.api.model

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
public data class Board(
  public val cells: List<List<Long?>>,
  @EncodeDefault
  public val first: LastEvent? = null,
  public val free: List<JsonElement>? = null,
  public val history: List<Team?>? = null,
  @EncodeDefault
  public val last: Event? = null,
  public val levels: List<Level?>? = null,
  public val marks: List<Marks?>? = null,
  @EncodeDefault
  public val next: Team? = null,
  public val owners: Map<String, Team?>? = null,
  public val pinned: Event? = null,
  public val recent: List<LastEvent?>? = null,
) {
  @Serializable
  public enum class Marks {
    @SerialName("x")
    X,
    @SerialName("o")
    O,
    ;

    public fun serialName(): String = Marks.serializer().descriptor.getElementName(this.ordinal)
  }
}
