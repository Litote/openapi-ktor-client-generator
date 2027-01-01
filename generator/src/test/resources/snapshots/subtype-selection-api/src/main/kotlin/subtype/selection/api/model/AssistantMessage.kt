package subtype.selection.api.model

import kotlin.String
import kotlin.collections.List
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.serializer

@Serializable
@SerialName("message")
public data class AssistantMessage(
  public val id: String,
  public val parts: List<String>,
  public val role: Role,
  public val type: Type,
) : ConversationItem {
  @Serializable
  public enum class Role {
    @SerialName("assistant")
    ASSISTANT,
    ;

    public fun serialName(): String = Role.serializer().descriptor.getElementName(this.ordinal)
  }

  @Serializable
  public enum class Type {
    @SerialName("message")
    MESSAGE,
    ;

    public fun serialName(): String = Type.serializer().descriptor.getElementName(this.ordinal)
  }
}
