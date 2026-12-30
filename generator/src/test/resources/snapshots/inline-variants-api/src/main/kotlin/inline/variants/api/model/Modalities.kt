package `inline`.variants.api.model

import kotlin.String
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.serializer

@Serializable
public enum class Modalities {
  @SerialName("text")
  TEXT,
  @SerialName("audio")
  AUDIO,
  ;

  public fun serialName(): String = Modalities.serializer().descriptor.getElementName(this.ordinal)
}
