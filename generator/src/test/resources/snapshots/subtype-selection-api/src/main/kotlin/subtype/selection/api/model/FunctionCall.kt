package subtype.selection.api.model

import kotlin.String
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.serializer

@Serializable
@SerialName("function_call")
public data class FunctionCall(
  public val name: String,
  public val type: Type,
) : ConversationItem {
  @Serializable
  public enum class Type {
    @SerialName("function_call")
    FUNCTION_CALL,
    ;

    public fun serialName(): String = Type.serializer().descriptor.getElementName(this.ordinal)
  }
}
