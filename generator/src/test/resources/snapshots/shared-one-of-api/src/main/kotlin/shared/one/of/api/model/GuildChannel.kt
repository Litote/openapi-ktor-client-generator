package shared.one.of.api.model

import kotlin.String
import kotlinx.serialization.Serializable

@Serializable
public data class GuildChannel(
  public val guild: String,
  public val id: String,
  public val topic: Topic? = null,
) : ReplaceChannelRequest,
    GetChannelResponse,
    ReplaceChannelResponse,
    `Update-channelResponse`
