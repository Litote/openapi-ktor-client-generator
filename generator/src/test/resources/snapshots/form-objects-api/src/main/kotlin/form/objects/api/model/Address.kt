package form.objects.api.model

import kotlin.String
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
public data class Address(
  public val city: String? = null,
  @SerialName("zip_code")
  public val zipCode: String,
)
