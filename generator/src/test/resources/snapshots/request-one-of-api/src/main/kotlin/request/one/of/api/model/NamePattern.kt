package request.one.of.api.model

import kotlin.String
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.serializer

@Serializable
public data class NamePattern(
  public val pattern: String,
  public val type: Type,
) : Rule {
  @Serializable
  public enum class Type {
    @SerialName("name_pattern")
    NAME_PATTERN,
    ;

    public fun serialName(): String = Type.serializer().descriptor.getElementName(this.ordinal)
  }
}
