package explicit.`null`.api.model

import explicit.`null`.api.client.Optional
import kotlin.OptIn
import kotlin.String
import kotlinx.serialization.EncodeDefault
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.Serializable

@Serializable
@OptIn(ExperimentalSerializationApi::class)
public data class Owner(
  @EncodeDefault(EncodeDefault.Mode.NEVER)
  public val email: Optional<String?> = Optional.Absent,
  public val name: String,
)
