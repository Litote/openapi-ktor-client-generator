package compositions.api.model

import kotlin.String
import kotlinx.serialization.Serializable

@Serializable
public data class Dog(
  public val bark: String,
) : Animal
