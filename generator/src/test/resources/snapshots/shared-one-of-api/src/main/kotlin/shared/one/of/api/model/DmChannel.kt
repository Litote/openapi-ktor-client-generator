package shared.one.of.api.model

import kotlin.String
import kotlinx.serialization.Serializable

@Serializable
public data class DmChannel(
  public val id: String,
  public val recipient: String,
) : ReplaceChannelRequest,
    GetChannelResponse,
    ReplaceChannelResponse,
    `Update-channelResponse`,
    CreateDmResponse
