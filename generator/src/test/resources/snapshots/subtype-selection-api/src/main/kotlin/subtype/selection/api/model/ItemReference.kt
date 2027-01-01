package subtype.selection.api.model

import kotlin.String
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.serializer

@Serializable
@SerialName("item_reference")
public data class ItemReference(
  public val id: String,
  public val type: Type,
) : ConversationEntry {
  @Serializable
  public enum class Type {
    @SerialName("item_reference")
    ITEM_REFERENCE,
    ;

    public fun serialName(): String = Type.serializer().descriptor.getElementName(this.ordinal)
  }
}
