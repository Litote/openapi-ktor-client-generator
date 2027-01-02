package mastodon.api.client

import io.ktor.client.call.body
import io.ktor.client.request.`get`
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsChannel
import io.ktor.http.Headers
import io.ktor.http.charset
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
import mastodon.api.client.ClientConfiguration.Companion.defaultClientConfiguration
import mastodon.api.model.Error
import mastodon.api.model.ValidationError

public interface HealthClient {
  /**
   * Get basic health status as JSON
   */
  public suspend fun getHealth(): GetHealthResponse

  @Serializable
  public sealed class GetHealthResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetHealthResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetHealthResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit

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
  public data class GetHealthResponseFailure401(
    override val body: Error,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetHealthResponse(),
      OperationResponseFailure<Error>

  @Serializable
  public data class GetHealthResponseFailure410(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetHealthResponse(),
      OperationResponseFailure<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class GetHealthResponseFailure(
    override val body: ValidationError,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetHealthResponse(),
      OperationResponseFailure<ValidationError>

  @Serializable
  public data class GetHealthResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : GetHealthResponse(),
      OperationResponseUnknownFailure
}

public fun HealthClient(configuration: ClientConfiguration = defaultClientConfiguration): HealthClient = DefaultHealthClient(configuration)

public class DefaultHealthClient(
  private val configuration: ClientConfiguration = defaultClientConfiguration,
) : HealthClient {
  override suspend fun getHealth(): HealthClient.GetHealthResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.`get`("health") {
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> HealthClient.GetHealthResponseSuccess(response.headers)
        401, 404, 429, 503 -> HealthClient.GetHealthResponseFailure401(response.body<Error>(), response.headers)
        410 -> HealthClient.GetHealthResponseFailure410(response.headers)
        422 -> HealthClient.GetHealthResponseFailure(response.body<ValidationError>(), response.headers)
        else -> HealthClient.GetHealthResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return HealthClient.GetHealthResponseUnknownFailure(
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
