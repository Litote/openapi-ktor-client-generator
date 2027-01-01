package subtype.selection.api.model

import kotlin.OptIn
import kotlin.String
import kotlinx.serialization.EncodeDefault
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.serializer

@Serializable
@OptIn(ExperimentalSerializationApi::class)
@SerialName("search")
public data class SearchTool(
  public val query: String? = null,
  @EncodeDefault
  public val type: Type? = Type.SEARCH,
) : Tool {
  @Serializable
  public enum class Type {
    @SerialName("search")
    SEARCH,
    ;

    public fun serialName(): String = Type.serializer().descriptor.getElementName(this.ordinal)
  }
}
