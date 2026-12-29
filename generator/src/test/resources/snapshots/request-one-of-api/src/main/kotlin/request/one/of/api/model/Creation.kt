package request.one.of.api.model

import kotlin.String
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.serializer

@Serializable
public data class Creation(
  public val name: String? = null,
  public val type: Type,
) : Rule,
    SendInlineRequest {
  @Serializable
  public enum class Type {
    @SerialName("creation")
    CREATION,
    ;

    public fun serialName(): String = Type.serializer().descriptor.getElementName(this.ordinal)
  }
}
