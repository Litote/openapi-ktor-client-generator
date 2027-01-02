package mastodon.api.client

import io.ktor.client.call.body
import io.ktor.client.request.`get`
import io.ktor.client.request.post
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
import mastodon.api.model.Account
import mastodon.api.model.Error
import mastodon.api.model.Relationship
import mastodon.api.model.ValidationError

public interface FollowRequestsClient {
  /**
   * View pending follow requests
   */
  public suspend fun getFollowRequests(
    limit: Long? = 40,
    maxId: String? = null,
    sinceId: String? = null,
  ): GetFollowRequestsResponse

  /**
   * Accept follow request
   */
  public suspend fun postFollowRequestAuthorize(accountId: String): PostFollowRequestAuthorizeResponse

  /**
   * Reject follow request
   */
  public suspend fun postFollowRequestReject(accountId: String): PostFollowRequestRejectResponse

  @Serializable
  public sealed class GetFollowRequestsResponse : OperationResponse<List<Account>> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetFollowRequestsResponseSuccess(
    override val body: List<Account>,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetFollowRequestsResponse(),
      OperationResponseSuccess<List<Account>> {
    /**
     * Pagination links for browsing older or newer results. Format: Link: <https://mastodon.example/api/v1/endpoint?max_id=7163058>; rel="next", <https://mastodon.example/api/v1/endpoint?min_id=7275607>; rel="prev". See [RFC 8288](https://www.rfc-editor.org/rfc/rfc8288) for more information.
     */
    public val link: String?
      get() = headers["Link"]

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
  public data class GetFollowRequestsResponseFailure401(
    override val body: Error,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetFollowRequestsResponse(),
      OperationResponseFailure<Error>

  @Serializable
  public data class GetFollowRequestsResponseFailure410(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetFollowRequestsResponse(),
      OperationResponseFailure<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class GetFollowRequestsResponseFailure(
    override val body: ValidationError,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetFollowRequestsResponse(),
      OperationResponseFailure<ValidationError>

  @Serializable
  public data class GetFollowRequestsResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : GetFollowRequestsResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class PostFollowRequestAuthorizeResponse : OperationResponse<Relationship> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class PostFollowRequestAuthorizeResponseSuccess(
    override val body: Relationship,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : PostFollowRequestAuthorizeResponse(),
      OperationResponseSuccess<Relationship> {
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
  public data class PostFollowRequestAuthorizeResponseFailure401(
    override val body: Error,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : PostFollowRequestAuthorizeResponse(),
      OperationResponseFailure<Error>

  @Serializable
  public data class PostFollowRequestAuthorizeResponseFailure410(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : PostFollowRequestAuthorizeResponse(),
      OperationResponseFailure<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class PostFollowRequestAuthorizeResponseFailure(
    override val body: ValidationError,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : PostFollowRequestAuthorizeResponse(),
      OperationResponseFailure<ValidationError>

  @Serializable
  public data class PostFollowRequestAuthorizeResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : PostFollowRequestAuthorizeResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class PostFollowRequestRejectResponse : OperationResponse<Relationship> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class PostFollowRequestRejectResponseSuccess(
    override val body: Relationship,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : PostFollowRequestRejectResponse(),
      OperationResponseSuccess<Relationship> {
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
  public data class PostFollowRequestRejectResponseFailure401(
    override val body: Error,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : PostFollowRequestRejectResponse(),
      OperationResponseFailure<Error>

  @Serializable
  public data class PostFollowRequestRejectResponseFailure410(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : PostFollowRequestRejectResponse(),
      OperationResponseFailure<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class PostFollowRequestRejectResponseFailure(
    override val body: ValidationError,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : PostFollowRequestRejectResponse(),
      OperationResponseFailure<ValidationError>

  @Serializable
  public data class PostFollowRequestRejectResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : PostFollowRequestRejectResponse(),
      OperationResponseUnknownFailure
}

public fun FollowRequestsClient(configuration: ClientConfiguration = defaultClientConfiguration): FollowRequestsClient = DefaultFollowRequestsClient(configuration)

public class DefaultFollowRequestsClient(
  private val configuration: ClientConfiguration = defaultClientConfiguration,
) : FollowRequestsClient {
  override suspend fun getFollowRequests(
    limit: Long?,
    maxId: String?,
    sinceId: String?,
  ): FollowRequestsClient.GetFollowRequestsResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.`get`("api/v1/follow_requests") {
        url {
          if (limit != null) {
            parameters.append("limit", limit.toString())
          }
          if (maxId != null) {
            parameters.append("max_id", maxId)
          }
          if (sinceId != null) {
            parameters.append("since_id", sinceId)
          }
        }
        configuration.authenticate(this, OAUTH2_SECURITY)
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> FollowRequestsClient.GetFollowRequestsResponseSuccess(response.body<List<Account>>(), response.headers)
        401, 404, 429, 503 -> FollowRequestsClient.GetFollowRequestsResponseFailure401(response.body<Error>(), response.headers)
        410 -> FollowRequestsClient.GetFollowRequestsResponseFailure410(response.headers)
        422 -> FollowRequestsClient.GetFollowRequestsResponseFailure(response.body<ValidationError>(), response.headers)
        else -> FollowRequestsClient.GetFollowRequestsResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return FollowRequestsClient.GetFollowRequestsResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun postFollowRequestAuthorize(accountId: String): FollowRequestsClient.PostFollowRequestAuthorizeResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.post("api/v1/follow_requests/{account_id}/authorize".replace("/{account_id}", "/${accountId.encodeURLPathPart()}")) {
        configuration.authenticate(this, OAUTH2_SECURITY)
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> FollowRequestsClient.PostFollowRequestAuthorizeResponseSuccess(response.body<Relationship>(), response.headers)
        401, 404, 429, 503 -> FollowRequestsClient.PostFollowRequestAuthorizeResponseFailure401(response.body<Error>(), response.headers)
        410 -> FollowRequestsClient.PostFollowRequestAuthorizeResponseFailure410(response.headers)
        422 -> FollowRequestsClient.PostFollowRequestAuthorizeResponseFailure(response.body<ValidationError>(), response.headers)
        else -> FollowRequestsClient.PostFollowRequestAuthorizeResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return FollowRequestsClient.PostFollowRequestAuthorizeResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun postFollowRequestReject(accountId: String): FollowRequestsClient.PostFollowRequestRejectResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.post("api/v1/follow_requests/{account_id}/reject".replace("/{account_id}", "/${accountId.encodeURLPathPart()}")) {
        configuration.authenticate(this, OAUTH2_SECURITY)
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> FollowRequestsClient.PostFollowRequestRejectResponseSuccess(response.body<Relationship>(), response.headers)
        401, 404, 429, 503 -> FollowRequestsClient.PostFollowRequestRejectResponseFailure401(response.body<Error>(), response.headers)
        410 -> FollowRequestsClient.PostFollowRequestRejectResponseFailure410(response.headers)
        422 -> FollowRequestsClient.PostFollowRequestRejectResponseFailure(response.body<ValidationError>(), response.headers)
        else -> FollowRequestsClient.PostFollowRequestRejectResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return FollowRequestsClient.PostFollowRequestRejectResponseUnknownFailure(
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
