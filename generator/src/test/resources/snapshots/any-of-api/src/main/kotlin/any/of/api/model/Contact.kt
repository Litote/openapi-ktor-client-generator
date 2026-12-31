package any.of.api.model

import kotlin.String
import kotlinx.serialization.Serializable

@Serializable
public data class Contact(
  public val name: String,
  public val phone: String? = null,
) : GetPersonResponseBody,
    SetPersonRequestBody
