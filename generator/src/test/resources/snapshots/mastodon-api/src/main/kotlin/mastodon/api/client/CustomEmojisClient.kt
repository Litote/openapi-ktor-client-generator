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
import kotlin.collections.List
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.io.Buffer
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient
import mastodon.api.client.ClientConfiguration.Companion.defaultClientConfiguration
import mastodon.api.model.CustomEmoji
import mastodon.api.model.Error
import mastodon.api.model.ValidationError

public interface CustomEmojisClient {
  /**
   * View all custom emoji
   */
  public suspend fun getCustomEmojis(): GetCustomEmojisResponse

  @Serializable
  public sealed class GetCustomEmojisResponse : OperationResponse<List<CustomEmoji>> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetCustomEmojisResponseSuccess(
    override val body: List<CustomEmoji>,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetCustomEmojisResponse(),
      OperationResponseSuccess<List<CustomEmoji>> {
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
  public data class GetCustomEmojisResponseFailure401(
    override val body: Error,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetCustomEmojisResponse(),
      OperationResponseFailure<Error>

  @Serializable
  public data class GetCustomEmojisResponseFailure410(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetCustomEmojisResponse(),
      OperationResponseFailure<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class GetCustomEmojisResponseFailure(
    override val body: ValidationError,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetCustomEmojisResponse(),
      OperationResponseFailure<ValidationError>

  @Serializable
  public data class GetCustomEmojisResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : GetCustomEmojisResponse(),
      OperationResponseUnknownFailure
}

public fun CustomEmojisClient(configuration: ClientConfiguration = defaultClientConfiguration): CustomEmojisClient = DefaultCustomEmojisClient(configuration)

public class DefaultCustomEmojisClient(
  private val configuration: ClientConfiguration = defaultClientConfiguration,
) : CustomEmojisClient {
  override suspend fun getCustomEmojis(): CustomEmojisClient.GetCustomEmojisResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.`get`("api/v1/custom_emojis") {
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> CustomEmojisClient.GetCustomEmojisResponseSuccess(response.body<List<CustomEmoji>>(), response.headers)
        401, 404, 429, 503 -> CustomEmojisClient.GetCustomEmojisResponseFailure401(response.body<Error>(), response.headers)
        410 -> CustomEmojisClient.GetCustomEmojisResponseFailure410(response.headers)
        422 -> CustomEmojisClient.GetCustomEmojisResponseFailure(response.body<ValidationError>(), response.headers)
        else -> CustomEmojisClient.GetCustomEmojisResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return CustomEmojisClient.GetCustomEmojisResponseUnknownFailure(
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
