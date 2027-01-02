package mastodon.api.client

import io.ktor.client.call.body
import io.ktor.client.request.`get`
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsChannel
import io.ktor.http.Headers
import io.ktor.http.charset
import io.ktor.http.encodeURLPathPart
import io.ktor.utils.io.charsets.Charsets
import io.ktor.utils.io.core.readText
import io.ktor.utils.io.readAvailable
import kotlin.Exception
import kotlin.Int
import kotlin.Long
import kotlin.String
import kotlin.Throwable
import kotlin.Unit
import kotlin.collections.List
import kotlin.collections.Set
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.io.Buffer
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient
import mastodon.api.client.ClientConfiguration.Companion.defaultClientConfiguration
import mastodon.api.model.AsyncRefreshResponse
import mastodon.api.model.Error
import mastodon.api.model.ValidationError

public interface AsyncRefreshesClient {
  /**
   * Get Status of Async Refresh
   */
  public suspend fun getAsyncRefreshV1Alpha(id: String): GetAsyncRefreshV1AlphaResponse

  @Serializable
  public sealed class GetAsyncRefreshV1AlphaResponse : OperationResponse<AsyncRefreshResponse> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetAsyncRefreshV1AlphaResponseSuccess(
    override val body: AsyncRefreshResponse,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetAsyncRefreshV1AlphaResponse(),
      OperationResponseSuccess<AsyncRefreshResponse> {
    /**
     * Number of requests permitted per time period
     */
    public val xRateLimitLimit: Int?
      get() = headers["X-RateLimit-Limit"]?.toIntOrNull()

    /**
     * Number of requests you can still make
     */
    public val xRateLimitRemaining: Int?
      get() = headers["X-RateLimit-Remaining"]?.toIntOrNull()

    /**
     * Timestamp when your rate limit will reset
     */
    public val xRateLimitReset: String?
      get() = headers["X-RateLimit-Reset"]
  }

  @Serializable
  public data class GetAsyncRefreshV1AlphaResponseFailure401(
    override val body: Error,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetAsyncRefreshV1AlphaResponse(),
      OperationResponseFailure<Error>

  @Serializable
  public data class GetAsyncRefreshV1AlphaResponseFailure410(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetAsyncRefreshV1AlphaResponse(),
      OperationResponseFailure<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class GetAsyncRefreshV1AlphaResponseFailure(
    override val body: ValidationError,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetAsyncRefreshV1AlphaResponse(),
      OperationResponseFailure<ValidationError>

  @Serializable
  public data class GetAsyncRefreshV1AlphaResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : GetAsyncRefreshV1AlphaResponse(),
      OperationResponseUnknownFailure
}

public fun AsyncRefreshesClient(configuration: ClientConfiguration = defaultClientConfiguration): AsyncRefreshesClient = DefaultAsyncRefreshesClient(configuration)

public class DefaultAsyncRefreshesClient(
  private val configuration: ClientConfiguration = defaultClientConfiguration,
) : AsyncRefreshesClient {
  override suspend fun getAsyncRefreshV1Alpha(id: String): AsyncRefreshesClient.GetAsyncRefreshV1AlphaResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.`get`("api/v1_alpha/async_refreshes/{id}".replace("/{id}", "/${id.encodeURLPathPart()}")) {
        configuration.authenticate(this, OAUTH2_SECURITY)
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> AsyncRefreshesClient.GetAsyncRefreshV1AlphaResponseSuccess(response.body<AsyncRefreshResponse>(), response.headers)
        401, 404, 429, 503 -> AsyncRefreshesClient.GetAsyncRefreshV1AlphaResponseFailure401(response.body<Error>(), response.headers)
        410 -> AsyncRefreshesClient.GetAsyncRefreshV1AlphaResponseFailure410(response.headers)
        422 -> AsyncRefreshesClient.GetAsyncRefreshV1AlphaResponseFailure(response.body<ValidationError>(), response.headers)
        else -> AsyncRefreshesClient.GetAsyncRefreshV1AlphaResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return AsyncRefreshesClient.GetAsyncRefreshV1AlphaResponseUnknownFailure(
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

  private companion object {
    private val OAUTH2_SECURITY: List<Set<ClientConfiguration.SecurityScheme>> =
        listOf(setOf(ClientConfiguration.SecurityScheme.OAUTH2))
  }
}
