package mastodon.api.client

import io.ktor.client.call.body
import io.ktor.client.request.`get`
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsChannel
import io.ktor.http.ContentType
import io.ktor.http.Headers
import io.ktor.http.charset
import io.ktor.http.contentType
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
import mastodon.api.model.Error
import mastodon.api.model.Poll
import mastodon.api.model.ValidationError

public interface PollsClient {
  /**
   * View a poll
   */
  public suspend fun getPoll(id: String): GetPollResponse

  /**
   * Vote on a poll
   */
  public suspend fun postPollVotes(request: PostPollVotesRequest, id: String): PostPollVotesResponse

  @Serializable
  public sealed class GetPollResponse : OperationResponse<Poll> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetPollResponseSuccess(
    override val body: Poll,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetPollResponse(),
      OperationResponseSuccess<Poll> {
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
  public data class GetPollResponseFailure401(
    override val body: Error,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetPollResponse(),
      OperationResponseFailure<Error>

  @Serializable
  public data class GetPollResponseFailure410(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetPollResponse(),
      OperationResponseFailure<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class GetPollResponseFailure(
    override val body: ValidationError,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetPollResponse(),
      OperationResponseFailure<ValidationError>

  @Serializable
  public data class GetPollResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : GetPollResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public data class PostPollVotesRequest(
    public val choices: List<Long>,
  )

  @Serializable
  public sealed class PostPollVotesResponse : OperationResponse<Poll> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class PostPollVotesResponseSuccess(
    override val body: Poll,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : PostPollVotesResponse(),
      OperationResponseSuccess<Poll> {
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
  public data class PostPollVotesResponseFailure401(
    override val body: Error,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : PostPollVotesResponse(),
      OperationResponseFailure<Error>

  @Serializable
  public data class PostPollVotesResponseFailure(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : PostPollVotesResponse(),
      OperationResponseFailure<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class PostPollVotesResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : PostPollVotesResponse(),
      OperationResponseUnknownFailure
}

public fun PollsClient(configuration: ClientConfiguration = defaultClientConfiguration): PollsClient = DefaultPollsClient(configuration)

public class DefaultPollsClient(
  private val configuration: ClientConfiguration = defaultClientConfiguration,
) : PollsClient {
  override suspend fun getPoll(id: String): PollsClient.GetPollResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.`get`("api/v1/polls/{id}".replace("/{id}", "/${id.encodeURLPathPart()}")) {
        configuration.authenticate(this, OAUTH2_SECURITY)
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> PollsClient.GetPollResponseSuccess(response.body<Poll>(), response.headers)
        401, 404, 429, 503 -> PollsClient.GetPollResponseFailure401(response.body<Error>(), response.headers)
        410 -> PollsClient.GetPollResponseFailure410(response.headers)
        422 -> PollsClient.GetPollResponseFailure(response.body<ValidationError>(), response.headers)
        else -> PollsClient.GetPollResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return PollsClient.GetPollResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun postPollVotes(request: PollsClient.PostPollVotesRequest, id: String): PollsClient.PostPollVotesResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.post("api/v1/polls/{id}/votes".replace("/{id}", "/${id.encodeURLPathPart()}")) {
        configuration.authenticate(this, OAUTH2_SECURITY)
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> PollsClient.PostPollVotesResponseSuccess(response.body<Poll>(), response.headers)
        401, 404, 422, 429, 503 -> PollsClient.PostPollVotesResponseFailure401(response.body<Error>(), response.headers)
        410 -> PollsClient.PostPollVotesResponseFailure(response.headers)
        else -> PollsClient.PostPollVotesResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return PollsClient.PostPollVotesResponseUnknownFailure(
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
