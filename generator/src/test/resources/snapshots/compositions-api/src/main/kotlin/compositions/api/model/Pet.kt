package compositions.api.model

import kotlin.String
import kotlinx.serialization.Serializable

@Serializable
public data class Pet(
  public val name: String,
) : Animal
