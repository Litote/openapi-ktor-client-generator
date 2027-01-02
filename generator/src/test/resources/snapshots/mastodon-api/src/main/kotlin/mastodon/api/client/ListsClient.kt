package mastodon.api.client

import io.ktor.client.call.body
import io.ktor.client.request.`get`
import io.ktor.client.request.delete
import io.ktor.client.request.post
import io.ktor.client.request.put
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
import kotlin.Boolean
import kotlin.Exception
import kotlin.Int
import kotlin.Long
import kotlin.String
import kotlin.Throwable
import kotlin.Unit
import kotlin.collections.Set
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.io.Buffer
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient
import mastodon.api.client.ClientConfiguration.Companion.defaultClientConfiguration
import mastodon.api.model.Account
import mastodon.api.model.Error
import mastodon.api.model.ListRepliesPolicyEnum
import mastodon.api.model.ValidationError
import kotlin.collections.List as CollectionsList
import mastodon.api.model.List as ModelList

public interface ListsClient {
  /**
   * View your lists
   */
  public suspend fun getLists(): GetListsResponse

  /**
   * Create a list
   */
  public suspend fun createList(request: CreateListRequest): CreateListResponse

  /**
   * Show a single list
   */
  public suspend fun getList(id: String): GetListResponse

  /**
   * Update a list
   */
  public suspend fun updateList(request: UpdateListRequest, id: String): UpdateListResponse

  /**
   * Delete a list
   */
  public suspend fun deleteList(id: String): DeleteListResponse

  /**
   * View accounts in a list
   */
  public suspend fun getListAccounts(
    id: String,
    limit: Long? = 40,
    maxId: String? = null,
    minId: String? = null,
    sinceId: String? = null,
  ): GetListAccountsResponse

  /**
   * Add accounts to a list
   */
  public suspend fun postListAccounts(request: PostListAccountsRequest, id: String): PostListAccountsResponse

  /**
   * Remove accounts from list
   */
  public suspend fun deleteListAccounts(request: DeleteListAccountsRequest, id: String): DeleteListAccountsResponse

  @Serializable
  public sealed class GetListsResponse : OperationResponse<CollectionsList<ModelList>> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetListsResponseSuccess(
    override val body: CollectionsList<ModelList>,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetListsResponse(),
      OperationResponseSuccess<CollectionsList<ModelList>> {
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
  public data class GetListsResponseFailure401(
    override val body: Error,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetListsResponse(),
      OperationResponseFailure<Error>

  @Serializable
  public data class GetListsResponseFailure410(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetListsResponse(),
      OperationResponseFailure<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class GetListsResponseFailure(
    override val body: ValidationError,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetListsResponse(),
      OperationResponseFailure<ValidationError>

  @Serializable
  public data class GetListsResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : GetListsResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public data class CreateListRequest(
    public val exclusive: Boolean? = null,
    @SerialName("replies_policy")
    public val repliesPolicy: ListRepliesPolicyEnum? = null,
    public val title: String,
  )

  @Serializable
  public sealed class CreateListResponse : OperationResponse<ModelList> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class CreateListResponseSuccess(
    override val body: ModelList,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : CreateListResponse(),
      OperationResponseSuccess<ModelList> {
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
  public data class CreateListResponseFailure401(
    override val body: Error,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : CreateListResponse(),
      OperationResponseFailure<Error>

  @Serializable
  public data class CreateListResponseFailure(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : CreateListResponse(),
      OperationResponseFailure<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class CreateListResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : CreateListResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class GetListResponse : OperationResponse<ModelList> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetListResponseSuccess(
    override val body: ModelList,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetListResponse(),
      OperationResponseSuccess<ModelList> {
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
  public data class GetListResponseFailure401(
    override val body: Error,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetListResponse(),
      OperationResponseFailure<Error>

  @Serializable
  public data class GetListResponseFailure410(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetListResponse(),
      OperationResponseFailure<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class GetListResponseFailure(
    override val body: ValidationError,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetListResponse(),
      OperationResponseFailure<ValidationError>

  @Serializable
  public data class GetListResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : GetListResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public data class UpdateListRequest(
    public val exclusive: Boolean? = null,
    @SerialName("replies_policy")
    public val repliesPolicy: ListRepliesPolicyEnum? = null,
    public val title: String,
  )

  @Serializable
  public sealed class UpdateListResponse : OperationResponse<ModelList> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class UpdateListResponseSuccess(
    override val body: ModelList,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : UpdateListResponse(),
      OperationResponseSuccess<ModelList> {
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
  public data class UpdateListResponseFailure401(
    override val body: Error,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : UpdateListResponse(),
      OperationResponseFailure<Error>

  @Serializable
  public data class UpdateListResponseFailure(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : UpdateListResponse(),
      OperationResponseFailure<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class UpdateListResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : UpdateListResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class DeleteListResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class DeleteListResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : DeleteListResponse(),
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
  public data class DeleteListResponseFailure401(
    override val body: Error,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : DeleteListResponse(),
      OperationResponseFailure<Error>

  @Serializable
  public data class DeleteListResponseFailure410(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : DeleteListResponse(),
      OperationResponseFailure<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class DeleteListResponseFailure(
    override val body: ValidationError,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : DeleteListResponse(),
      OperationResponseFailure<ValidationError>

  @Serializable
  public data class DeleteListResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : DeleteListResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class GetListAccountsResponse : OperationResponse<CollectionsList<Account>> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetListAccountsResponseSuccess(
    override val body: CollectionsList<Account>,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetListAccountsResponse(),
      OperationResponseSuccess<CollectionsList<Account>> {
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
  public data class GetListAccountsResponseFailure401(
    override val body: Error,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetListAccountsResponse(),
      OperationResponseFailure<Error>

  @Serializable
  public data class GetListAccountsResponseFailure410(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetListAccountsResponse(),
      OperationResponseFailure<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class GetListAccountsResponseFailure(
    override val body: ValidationError,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetListAccountsResponse(),
      OperationResponseFailure<ValidationError>

  @Serializable
  public data class GetListAccountsResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : GetListAccountsResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public data class PostListAccountsRequest(
    @SerialName("account_ids")
    public val accountIds: CollectionsList<String>,
  )

  @Serializable
  public sealed class PostListAccountsResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class PostListAccountsResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : PostListAccountsResponse(),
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
  public data class PostListAccountsResponseFailure401(
    override val body: Error,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : PostListAccountsResponse(),
      OperationResponseFailure<Error>

  @Serializable
  public data class PostListAccountsResponseFailure(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : PostListAccountsResponse(),
      OperationResponseFailure<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class PostListAccountsResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : PostListAccountsResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public data class DeleteListAccountsRequest(
    @SerialName("account_ids")
    public val accountIds: CollectionsList<String>,
  )

  @Serializable
  public sealed class DeleteListAccountsResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class DeleteListAccountsResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : DeleteListAccountsResponse(),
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
  public data class DeleteListAccountsResponseFailure401(
    override val body: Error,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : DeleteListAccountsResponse(),
      OperationResponseFailure<Error>

  @Serializable
  public data class DeleteListAccountsResponseFailure410(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : DeleteListAccountsResponse(),
      OperationResponseFailure<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class DeleteListAccountsResponseFailure(
    override val body: ValidationError,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : DeleteListAccountsResponse(),
      OperationResponseFailure<ValidationError>

  @Serializable
  public data class DeleteListAccountsResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : DeleteListAccountsResponse(),
      OperationResponseUnknownFailure
}

public fun ListsClient(configuration: ClientConfiguration = defaultClientConfiguration): ListsClient = DefaultListsClient(configuration)

public class DefaultListsClient(
  private val configuration: ClientConfiguration = defaultClientConfiguration,
) : ListsClient {
  override suspend fun getLists(): ListsClient.GetListsResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.`get`("api/v1/lists") {
        configuration.authenticate(this, OAUTH2_SECURITY)
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> ListsClient.GetListsResponseSuccess(response.body<CollectionsList<ModelList>>(), response.headers)
        401, 404, 429, 503 -> ListsClient.GetListsResponseFailure401(response.body<Error>(), response.headers)
        410 -> ListsClient.GetListsResponseFailure410(response.headers)
        422 -> ListsClient.GetListsResponseFailure(response.body<ValidationError>(), response.headers)
        else -> ListsClient.GetListsResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ListsClient.GetListsResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun createList(request: ListsClient.CreateListRequest): ListsClient.CreateListResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.post("api/v1/lists") {
        configuration.authenticate(this, OAUTH2_SECURITY)
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> ListsClient.CreateListResponseSuccess(response.body<ModelList>(), response.headers)
        401, 404, 422, 429, 503 -> ListsClient.CreateListResponseFailure401(response.body<Error>(), response.headers)
        410 -> ListsClient.CreateListResponseFailure(response.headers)
        else -> ListsClient.CreateListResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ListsClient.CreateListResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun getList(id: String): ListsClient.GetListResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.`get`("api/v1/lists/{id}".replace("/{id}", "/${id.encodeURLPathPart()}")) {
        configuration.authenticate(this, OAUTH2_SECURITY)
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> ListsClient.GetListResponseSuccess(response.body<ModelList>(), response.headers)
        401, 404, 429, 503 -> ListsClient.GetListResponseFailure401(response.body<Error>(), response.headers)
        410 -> ListsClient.GetListResponseFailure410(response.headers)
        422 -> ListsClient.GetListResponseFailure(response.body<ValidationError>(), response.headers)
        else -> ListsClient.GetListResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ListsClient.GetListResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun updateList(request: ListsClient.UpdateListRequest, id: String): ListsClient.UpdateListResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.put("api/v1/lists/{id}".replace("/{id}", "/${id.encodeURLPathPart()}")) {
        configuration.authenticate(this, OAUTH2_SECURITY)
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> ListsClient.UpdateListResponseSuccess(response.body<ModelList>(), response.headers)
        401, 404, 422, 429, 503 -> ListsClient.UpdateListResponseFailure401(response.body<Error>(), response.headers)
        410 -> ListsClient.UpdateListResponseFailure(response.headers)
        else -> ListsClient.UpdateListResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ListsClient.UpdateListResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun deleteList(id: String): ListsClient.DeleteListResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.delete("api/v1/lists/{id}".replace("/{id}", "/${id.encodeURLPathPart()}")) {
        configuration.authenticate(this, OAUTH2_SECURITY)
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> ListsClient.DeleteListResponseSuccess(response.headers)
        401, 404, 429, 503 -> ListsClient.DeleteListResponseFailure401(response.body<Error>(), response.headers)
        410 -> ListsClient.DeleteListResponseFailure410(response.headers)
        422 -> ListsClient.DeleteListResponseFailure(response.body<ValidationError>(), response.headers)
        else -> ListsClient.DeleteListResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ListsClient.DeleteListResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun getListAccounts(
    id: String,
    limit: Long?,
    maxId: String?,
    minId: String?,
    sinceId: String?,
  ): ListsClient.GetListAccountsResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.`get`("api/v1/lists/{id}/accounts".replace("/{id}", "/${id.encodeURLPathPart()}")) {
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
        200 -> ListsClient.GetListAccountsResponseSuccess(response.body<CollectionsList<Account>>(), response.headers)
        401, 404, 429, 503 -> ListsClient.GetListAccountsResponseFailure401(response.body<Error>(), response.headers)
        410 -> ListsClient.GetListAccountsResponseFailure410(response.headers)
        422 -> ListsClient.GetListAccountsResponseFailure(response.body<ValidationError>(), response.headers)
        else -> ListsClient.GetListAccountsResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ListsClient.GetListAccountsResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun postListAccounts(request: ListsClient.PostListAccountsRequest, id: String): ListsClient.PostListAccountsResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.post("api/v1/lists/{id}/accounts".replace("/{id}", "/${id.encodeURLPathPart()}")) {
        configuration.authenticate(this, OAUTH2_SECURITY)
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> ListsClient.PostListAccountsResponseSuccess(response.headers)
        401, 404, 422, 429, 503 -> ListsClient.PostListAccountsResponseFailure401(response.body<Error>(), response.headers)
        410 -> ListsClient.PostListAccountsResponseFailure(response.headers)
        else -> ListsClient.PostListAccountsResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ListsClient.PostListAccountsResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun deleteListAccounts(request: ListsClient.DeleteListAccountsRequest, id: String): ListsClient.DeleteListAccountsResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.delete("api/v1/lists/{id}/accounts".replace("/{id}", "/${id.encodeURLPathPart()}")) {
        configuration.authenticate(this, OAUTH2_SECURITY)
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> ListsClient.DeleteListAccountsResponseSuccess(response.headers)
        401, 404, 429, 503 -> ListsClient.DeleteListAccountsResponseFailure401(response.body<Error>(), response.headers)
        410 -> ListsClient.DeleteListAccountsResponseFailure410(response.headers)
        422 -> ListsClient.DeleteListAccountsResponseFailure(response.body<ValidationError>(), response.headers)
        else -> ListsClient.DeleteListAccountsResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ListsClient.DeleteListAccountsResponseUnknownFailure(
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
    private val OAUTH2_SECURITY: CollectionsList<Set<ClientConfiguration.SecurityScheme>> =
        listOf(setOf(ClientConfiguration.SecurityScheme.OAUTH2))
  }
}
