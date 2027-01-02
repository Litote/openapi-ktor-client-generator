package `null`.enums.api.client

import `null`.enums.api.client.ClientConfiguration.Companion.defaultClientConfiguration
import `null`.enums.api.model.Player
import `null`.enums.api.model.Tracks
import io.ktor.client.call.body
import io.ktor.client.request.`get`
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
import kotlin.Unit
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.io.Buffer
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient

public interface PlayerClient {
  public suspend fun getPlayer(): GetPlayerResponse

  public suspend fun setPlayer(request: Player): SetPlayerResponse

  public suspend fun getTracks(): GetTracksResponse

  public suspend fun setTracks(request: Tracks): SetTracksResponse

  @Serializable
  public sealed class GetPlayerResponse : OperationResponse<Player> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetPlayerResponseSuccess(
    override val body: Player,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetPlayerResponse(),
      OperationResponseSuccess<Player>

  @Serializable
  public data class GetPlayerResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : GetPlayerResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class SetPlayerResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class SetPlayerResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : SetPlayerResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class SetPlayerResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : SetPlayerResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class GetTracksResponse : OperationResponse<Tracks> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetTracksResponseSuccess(
    override val body: Tracks,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetTracksResponse(),
      OperationResponseSuccess<Tracks>

  @Serializable
  public data class GetTracksResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : GetTracksResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class SetTracksResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class SetTracksResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : SetTracksResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class SetTracksResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : SetTracksResponse(),
      OperationResponseUnknownFailure
}

public fun PlayerClient(configuration: ClientConfiguration = defaultClientConfiguration): PlayerClient = DefaultPlayerClient(configuration)

public class DefaultPlayerClient(
  private val configuration: ClientConfiguration = defaultClientConfiguration,
) : PlayerClient {
  override suspend fun getPlayer(): PlayerClient.GetPlayerResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.`get`("player") {
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> PlayerClient.GetPlayerResponseSuccess(response.body<Player>(), response.headers)
        else -> PlayerClient.GetPlayerResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return PlayerClient.GetPlayerResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun setPlayer(request: Player): PlayerClient.SetPlayerResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.put("player") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      receivedResponse = response
      return when (response.status.value) {
        204 -> PlayerClient.SetPlayerResponseSuccess(response.headers)
        else -> PlayerClient.SetPlayerResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return PlayerClient.SetPlayerResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun getTracks(): PlayerClient.GetTracksResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.`get`("tracks") {
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> PlayerClient.GetTracksResponseSuccess(response.body<Tracks>(), response.headers)
        else -> PlayerClient.GetTracksResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return PlayerClient.GetTracksResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun setTracks(request: Tracks): PlayerClient.SetTracksResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.put("tracks") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      receivedResponse = response
      return when (response.status.value) {
        204 -> PlayerClient.SetTracksResponseSuccess(response.headers)
        else -> PlayerClient.SetTracksResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return PlayerClient.SetTracksResponseUnknownFailure(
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
