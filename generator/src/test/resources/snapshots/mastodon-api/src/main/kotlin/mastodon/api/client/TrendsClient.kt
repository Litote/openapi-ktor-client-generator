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
import mastodon.api.model.Error
import mastodon.api.model.Status
import mastodon.api.model.Tag
import mastodon.api.model.TrendsLink
import mastodon.api.model.ValidationError

public interface TrendsClient {
  /**
   * View trending links
   */
  public suspend fun getTrendLinks(limit: Long? = 10, offset: Long? = null): GetTrendLinksResponse

  /**
   * View trending statuses
   */
  public suspend fun getTrendStatuses(limit: Long? = 20, offset: Long? = null): GetTrendStatusesResponse

  /**
   * View trending tags
   */
  public suspend fun getTrendTags(limit: Long? = 10, offset: Long? = null): GetTrendTagsResponse

  @Serializable
  public sealed class GetTrendLinksResponse : OperationResponse<List<TrendsLink>> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetTrendLinksResponseSuccess(
    override val body: List<TrendsLink>,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetTrendLinksResponse(),
      OperationResponseSuccess<List<TrendsLink>> {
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
  public data class GetTrendLinksResponseFailure401(
    override val body: Error,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetTrendLinksResponse(),
      OperationResponseFailure<Error>

  @Serializable
  public data class GetTrendLinksResponseFailure410(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetTrendLinksResponse(),
      OperationResponseFailure<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class GetTrendLinksResponseFailure(
    override val body: ValidationError,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetTrendLinksResponse(),
      OperationResponseFailure<ValidationError>

  @Serializable
  public data class GetTrendLinksResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : GetTrendLinksResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class GetTrendStatusesResponse : OperationResponse<List<Status>> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetTrendStatusesResponseSuccess(
    override val body: List<Status>,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetTrendStatusesResponse(),
      OperationResponseSuccess<List<Status>> {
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
  public data class GetTrendStatusesResponseFailure401(
    override val body: Error,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetTrendStatusesResponse(),
      OperationResponseFailure<Error>

  @Serializable
  public data class GetTrendStatusesResponseFailure410(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetTrendStatusesResponse(),
      OperationResponseFailure<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class GetTrendStatusesResponseFailure(
    override val body: ValidationError,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetTrendStatusesResponse(),
      OperationResponseFailure<ValidationError>

  @Serializable
  public data class GetTrendStatusesResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : GetTrendStatusesResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class GetTrendTagsResponse : OperationResponse<List<Tag>> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetTrendTagsResponseSuccess(
    override val body: List<Tag>,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetTrendTagsResponse(),
      OperationResponseSuccess<List<Tag>> {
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
  public data class GetTrendTagsResponseFailure401(
    override val body: Error,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetTrendTagsResponse(),
      OperationResponseFailure<Error>

  @Serializable
  public data class GetTrendTagsResponseFailure410(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetTrendTagsResponse(),
      OperationResponseFailure<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class GetTrendTagsResponseFailure(
    override val body: ValidationError,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetTrendTagsResponse(),
      OperationResponseFailure<ValidationError>

  @Serializable
  public data class GetTrendTagsResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : GetTrendTagsResponse(),
      OperationResponseUnknownFailure
}

public fun TrendsClient(configuration: ClientConfiguration = defaultClientConfiguration): TrendsClient = DefaultTrendsClient(configuration)

public class DefaultTrendsClient(
  private val configuration: ClientConfiguration = defaultClientConfiguration,
) : TrendsClient {
  override suspend fun getTrendLinks(limit: Long?, offset: Long?): TrendsClient.GetTrendLinksResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.`get`("api/v1/trends/links") {
        url {
          if (limit != null) {
            parameters.append("limit", limit.toString())
          }
          if (offset != null) {
            parameters.append("offset", offset.toString())
          }
        }
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> TrendsClient.GetTrendLinksResponseSuccess(response.body<List<TrendsLink>>(), response.headers)
        401, 404, 429, 503 -> TrendsClient.GetTrendLinksResponseFailure401(response.body<Error>(), response.headers)
        410 -> TrendsClient.GetTrendLinksResponseFailure410(response.headers)
        422 -> TrendsClient.GetTrendLinksResponseFailure(response.body<ValidationError>(), response.headers)
        else -> TrendsClient.GetTrendLinksResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return TrendsClient.GetTrendLinksResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun getTrendStatuses(limit: Long?, offset: Long?): TrendsClient.GetTrendStatusesResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.`get`("api/v1/trends/statuses") {
        url {
          if (limit != null) {
            parameters.append("limit", limit.toString())
          }
          if (offset != null) {
            parameters.append("offset", offset.toString())
          }
        }
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> TrendsClient.GetTrendStatusesResponseSuccess(response.body<List<Status>>(), response.headers)
        401, 404, 429, 503 -> TrendsClient.GetTrendStatusesResponseFailure401(response.body<Error>(), response.headers)
        410 -> TrendsClient.GetTrendStatusesResponseFailure410(response.headers)
        422 -> TrendsClient.GetTrendStatusesResponseFailure(response.body<ValidationError>(), response.headers)
        else -> TrendsClient.GetTrendStatusesResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return TrendsClient.GetTrendStatusesResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun getTrendTags(limit: Long?, offset: Long?): TrendsClient.GetTrendTagsResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.`get`("api/v1/trends/tags") {
        url {
          if (limit != null) {
            parameters.append("limit", limit.toString())
          }
          if (offset != null) {
            parameters.append("offset", offset.toString())
          }
        }
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> TrendsClient.GetTrendTagsResponseSuccess(response.body<List<Tag>>(), response.headers)
        401, 404, 429, 503 -> TrendsClient.GetTrendTagsResponseFailure401(response.body<Error>(), response.headers)
        410 -> TrendsClient.GetTrendTagsResponseFailure410(response.headers)
        422 -> TrendsClient.GetTrendTagsResponseFailure(response.body<ValidationError>(), response.headers)
        else -> TrendsClient.GetTrendTagsResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return TrendsClient.GetTrendTagsResponseUnknownFailure(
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
