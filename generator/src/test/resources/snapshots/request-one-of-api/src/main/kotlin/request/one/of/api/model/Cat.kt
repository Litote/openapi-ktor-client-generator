package request.one.of.api.model

import kotlin.Long
import kotlin.String
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
@SerialName("cat")
public data class Cat(
  public val lives: Long,
  public val petType: String,
) : Pet
