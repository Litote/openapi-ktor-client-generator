package clashing.names.api.model

import kotlin.Long
import kotlin.String
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.serializer

@Serializable
public data class Accents(
  public val année: Long? = null,
  public val prénom: String,
  public val saison: Saison? = null,
  @SerialName("日本")
  public val 日本Value: 日本? = null,
) {
  @Serializable
  public enum class Saison {
    @SerialName("été")
    ÉTÉ,
    @SerialName("hiver")
    HIVER,
    ;

    public fun serialName(): String = Saison.serializer().descriptor.getElementName(this.ordinal)
  }

  @Serializable
  public data class 日本(
    public val 名: String? = null,
  )
}
