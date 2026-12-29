package shared.one.of.api.model

import kotlin.String
import kotlinx.serialization.Serializable

@Serializable
public data class ThreadChannel(
  public val id: String,
) : ReplaceChannelRequest,
    GetChannelResponse,
    ReplaceChannelResponse,
    `Update-channelResponse`
