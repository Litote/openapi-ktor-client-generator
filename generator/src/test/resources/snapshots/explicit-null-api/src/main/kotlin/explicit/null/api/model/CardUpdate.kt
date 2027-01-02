package explicit.`null`.api.model

import explicit.`null`.api.client.Optional
import kotlin.OptIn
import kotlin.String
import kotlinx.serialization.EncodeDefault
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.Serializable

@Serializable
@OptIn(ExperimentalSerializationApi::class)
public data class CardUpdate(
  public val card: String,
  @EncodeDefault(EncodeDefault.Mode.NEVER)
  override val comment: Optional<String?> = Optional.Absent,
  @EncodeDefault(EncodeDefault.Mode.NEVER)
  public val holder: Optional<String?> = Optional.Absent,
  @EncodeDefault
  override val reason: String? = null,
) : PaymentUpdate,
    BaseUpdate
