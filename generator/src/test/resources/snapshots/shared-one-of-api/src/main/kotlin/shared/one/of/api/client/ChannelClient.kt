package shared.one.of.api.client

import io.ktor.client.call.body
import io.ktor.client.request.`get`
import io.ktor.client.request.patch
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsChannel
import io.ktor.http.ContentType
import io.ktor.http.Headers
import io.ktor.http.charset
import io.ktor.http.contentType
import io.ktor.utils.io.charsets.Charsets
import io.ktor.utils.io.core.readText
import io.ktor.utils.io.readAvailable
import kotlin.Exception
import kotlin.Int
import kotlin.Long
import kotlin.String
import kotlin.Throwable
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.io.Buffer
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient
import shared.one.of.api.client.ClientConfiguration.Companion.defaultClientConfiguration
import shared.one.of.api.model.GetChannelResponse
import shared.one.of.api.model.ReplaceChannelRequest
import shared.one.of.api.model.ReplaceChannelResponse
import shared.one.of.api.model.`Update-channelResponse`

public interface ChannelClient {
  public suspend fun getChannel(): GetChannelResponse

  public suspend fun replaceChannel(request: ReplaceChannelRequest): ReplaceChannelResponse

  public suspend fun updateChannel(): UpdateChannelResponse

  @Serializable
  public sealed class GetChannelResponse : OperationResponse<shared.one.of.api.model.GetChannelResponse> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetChannelResponseSuccess(
    override val body: shared.one.of.api.model.GetChannelResponse,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetChannelResponse(),
      OperationResponseSuccess<shared.one.of.api.model.GetChannelResponse>

  @Serializable
  public data class GetChannelResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : GetChannelResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class ReplaceChannelResponse : OperationResponse<shared.one.of.api.model.ReplaceChannelResponse> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class ReplaceChannelResponseSuccess(
    override val body: shared.one.of.api.model.ReplaceChannelResponse,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : ReplaceChannelResponse(),
      OperationResponseSuccess<shared.one.of.api.model.ReplaceChannelResponse>

  @Serializable
  public data class ReplaceChannelResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : ReplaceChannelResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class UpdateChannelResponse : OperationResponse<`Update-channelResponse`> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class UpdateChannelResponseSuccess(
    override val body: `Update-channelResponse`,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : UpdateChannelResponse(),
      OperationResponseSuccess<`Update-channelResponse`>

  @Serializable
  public data class UpdateChannelResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : UpdateChannelResponse(),
      OperationResponseUnknownFailure
}

public fun ChannelClient(configuration: ClientConfiguration = defaultClientConfiguration): ChannelClient = DefaultChannelClient(configuration)

public class DefaultChannelClient(
  private val configuration: ClientConfiguration = defaultClientConfiguration,
) : ChannelClient {
  override suspend fun getChannel(): ChannelClient.GetChannelResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.`get`("channel") {
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> ChannelClient.GetChannelResponseSuccess(response.body<GetChannelResponse>(), response.headers)
        else -> ChannelClient.GetChannelResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ChannelClient.GetChannelResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun replaceChannel(request: ReplaceChannelRequest): ChannelClient.ReplaceChannelResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.put("channel") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> ChannelClient.ReplaceChannelResponseSuccess(response.body<ReplaceChannelResponse>(), response.headers)
        else -> ChannelClient.ReplaceChannelResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ChannelClient.ReplaceChannelResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun updateChannel(): ChannelClient.UpdateChannelResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.patch("channel") {
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> ChannelClient.UpdateChannelResponseSuccess(response.body<`Update-channelResponse`>(), response.headers)
        else -> ChannelClient.UpdateChannelResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ChannelClient.UpdateChannelResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  private suspend fun rawBodyText(response: HttpResponse, limit: Long = Long.MAX_VALUE): String? = try {
    val charset = response.charset() ?: Charsets.UTF_8
    val channel = response.bodyAsChannel()
    val content = Buffer()
    val chunk = ByteArray(8_192)
    while (content.size < limit) {
      val size = channel.readAvailable(chunk)
      if (size < 0) break
      content.write(chunk, 0, size)
    }
    content.readText(charset).ifEmpty { null }
  } catch (e: CancellationException) {
    throw e
  } catch (_: Exception) {
    null
  }
}
