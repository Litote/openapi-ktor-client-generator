package subtype.selection.api.model

import kotlin.Boolean
import kotlin.OptIn
import kotlin.String
import kotlinx.serialization.EncodeDefault
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.serializer

@Serializable
@OptIn(ExperimentalSerializationApi::class)
@SerialName("code")
public data class CodeTool(
  public val language: String? = "kotlin",
  @EncodeDefault
  public val stream: Boolean? = false,
  @EncodeDefault
  public val type: Type? = Type.CODE,
) : Tool {
  @Serializable
  public enum class Type {
    @SerialName("code")
    CODE,
    ;

    public fun serialName(): String = Type.serializer().descriptor.getElementName(this.ordinal)
  }
}
