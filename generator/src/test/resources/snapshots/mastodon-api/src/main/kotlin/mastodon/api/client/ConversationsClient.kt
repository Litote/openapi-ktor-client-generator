package mastodon.api.client

import io.ktor.client.call.body
import io.ktor.client.request.`get`
import io.ktor.client.request.delete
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
import mastodon.api.model.Conversation
import mastodon.api.model.Error
import mastodon.api.model.ValidationError

public interface ConversationsClient {
  /**
   * View all conversations
   */
  public suspend fun getConversations(
    limit: Long? = 20,
    maxId: String? = null,
    minId: String? = null,
    sinceId: String? = null,
  ): GetConversationsResponse

  /**
   * Remove a conversation
   */
  public suspend fun deleteConversation(id: String): DeleteConversationResponse

  /**
   * Mark a conversation as read
   */
  public suspend fun postConversationRead(id: String): PostConversationReadResponse

  @Serializable
  public sealed class GetConversationsResponse : OperationResponse<List<Conversation>> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetConversationsResponseSuccess(
    override val body: List<Conversation>,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetConversationsResponse(),
      OperationResponseSuccess<List<Conversation>> {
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
  public data class GetConversationsResponseFailure401(
    override val body: Error,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetConversationsResponse(),
      OperationResponseFailure<Error>

  @Serializable
  public data class GetConversationsResponseFailure410(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetConversationsResponse(),
      OperationResponseFailure<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class GetConversationsResponseFailure(
    override val body: ValidationError,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetConversationsResponse(),
      OperationResponseFailure<ValidationError>

  @Serializable
  public data class GetConversationsResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : GetConversationsResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class DeleteConversationResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class DeleteConversationResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : DeleteConversationResponse(),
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
  public data class DeleteConversationResponseFailure401(
    override val body: Error,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : DeleteConversationResponse(),
      OperationResponseFailure<Error>

  @Serializable
  public data class DeleteConversationResponseFailure410(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : DeleteConversationResponse(),
      OperationResponseFailure<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class DeleteConversationResponseFailure(
    override val body: ValidationError,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : DeleteConversationResponse(),
      OperationResponseFailure<ValidationError>

  @Serializable
  public data class DeleteConversationResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : DeleteConversationResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class PostConversationReadResponse : OperationResponse<Conversation> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class PostConversationReadResponseSuccess(
    override val body: Conversation,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : PostConversationReadResponse(),
      OperationResponseSuccess<Conversation> {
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
  public data class PostConversationReadResponseFailure401(
    override val body: Error,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : PostConversationReadResponse(),
      OperationResponseFailure<Error>

  @Serializable
  public data class PostConversationReadResponseFailure410(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : PostConversationReadResponse(),
      OperationResponseFailure<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class PostConversationReadResponseFailure(
    override val body: ValidationError,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : PostConversationReadResponse(),
      OperationResponseFailure<ValidationError>

  @Serializable
  public data class PostConversationReadResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : PostConversationReadResponse(),
      OperationResponseUnknownFailure
}

public fun ConversationsClient(configuration: ClientConfiguration = defaultClientConfiguration): ConversationsClient = DefaultConversationsClient(configuration)

public class DefaultConversationsClient(
  private val configuration: ClientConfiguration = defaultClientConfiguration,
) : ConversationsClient {
  override suspend fun getConversations(
    limit: Long?,
    maxId: String?,
    minId: String?,
    sinceId: String?,
  ): ConversationsClient.GetConversationsResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.`get`("api/v1/conversations") {
        url {
          if (limit != null) {
            parameters.append("limit", limit.toString())
          }
          if (maxId != null) {
            parameters.append("max_id", maxId)
          }
          if (minId != null) {
            parameters.append("min_id", minId)
          }
          if (sinceId != null) {
            parameters.append("since_id", sinceId)
          }
        }
        configuration.authenticate(this, OAUTH2_SECURITY)
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> ConversationsClient.GetConversationsResponseSuccess(response.body<List<Conversation>>(), response.headers)
        401, 404, 429, 503 -> ConversationsClient.GetConversationsResponseFailure401(response.body<Error>(), response.headers)
        410 -> ConversationsClient.GetConversationsResponseFailure410(response.headers)
        422 -> ConversationsClient.GetConversationsResponseFailure(response.body<ValidationError>(), response.headers)
        else -> ConversationsClient.GetConversationsResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ConversationsClient.GetConversationsResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun deleteConversation(id: String): ConversationsClient.DeleteConversationResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.delete("api/v1/conversations/{id}".replace("/{id}", "/${id.encodeURLPathPart()}")) {
        configuration.authenticate(this, OAUTH2_SECURITY)
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> ConversationsClient.DeleteConversationResponseSuccess(response.headers)
        401, 404, 429, 503 -> ConversationsClient.DeleteConversationResponseFailure401(response.body<Error>(), response.headers)
        410 -> ConversationsClient.DeleteConversationResponseFailure410(response.headers)
        422 -> ConversationsClient.DeleteConversationResponseFailure(response.body<ValidationError>(), response.headers)
        else -> ConversationsClient.DeleteConversationResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ConversationsClient.DeleteConversationResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun postConversationRead(id: String): ConversationsClient.PostConversationReadResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.post("api/v1/conversations/{id}/read".replace("/{id}", "/${id.encodeURLPathPart()}")) {
        configuration.authenticate(this, OAUTH2_SECURITY)
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> ConversationsClient.PostConversationReadResponseSuccess(response.body<Conversation>(), response.headers)
        401, 404, 429, 503 -> ConversationsClient.PostConversationReadResponseFailure401(response.body<Error>(), response.headers)
        410 -> ConversationsClient.PostConversationReadResponseFailure410(response.headers)
        422 -> ConversationsClient.PostConversationReadResponseFailure(response.body<ValidationError>(), response.headers)
        else -> ConversationsClient.PostConversationReadResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ConversationsClient.PostConversationReadResponseUnknownFailure(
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
