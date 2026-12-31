package any.of.api.model

import kotlin.Int
import kotlin.String
import kotlinx.serialization.Serializable

@Serializable
public data class Profile(
  public val age: Int? = null,
  public val name: String,
) : GetPersonResponseBody,
    SetPersonRequestBody
