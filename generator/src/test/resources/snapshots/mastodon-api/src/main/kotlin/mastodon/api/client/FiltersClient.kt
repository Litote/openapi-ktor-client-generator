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
import kotlin.collections.List
import kotlin.collections.Set
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.io.Buffer
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient
import mastodon.api.client.ClientConfiguration.Companion.defaultClientConfiguration
import mastodon.api.model.Error
import mastodon.api.model.Filter
import mastodon.api.model.FilterContextEnum
import mastodon.api.model.FilterKeyword
import mastodon.api.model.FilterStatus
import mastodon.api.model.ValidationError

public interface FiltersClient {
  /**
   * View all filters
   */
  public suspend fun getFiltersV2(): GetFiltersV2Response

  /**
   * Create a filter
   */
  public suspend fun createFilterV2(request: CreateFilterV2Request): CreateFilterV2Response

  /**
   * View keywords added to a filter
   */
  public suspend fun getFilterKeywordsV2(filterId: String): GetFilterKeywordsV2Response

  /**
   * Add a keyword to a filter
   */
  public suspend fun postFilterKeywordsV2(request: PostFilterKeywordsV2Request, filterId: String): PostFilterKeywordsV2Response

  /**
   * View all status filters
   */
  public suspend fun getFilterStatusesV2(filterId: String): GetFilterStatusesV2Response

  /**
   * Add a status to a filter group
   */
  public suspend fun postFilterStatusesV2(request: PostFilterStatusesV2Request, filterId: String): PostFilterStatusesV2Response

  /**
   * View a specific filter
   */
  public suspend fun getFilterV2(id: String): GetFilterV2Response

  /**
   * Update a filter
   */
  public suspend fun updateFilterV2(request: UpdateFilterV2Request? = null, id: String): UpdateFilterV2Response

  /**
   * Delete a filter
   */
  public suspend fun deleteFilterV2(id: String): DeleteFilterV2Response

  /**
   * View a single keyword
   */
  public suspend fun getFiltersKeywordsByIdV2(id: String): GetFiltersKeywordsByIdV2Response

  /**
   * Edit a keyword within a filter
   */
  public suspend fun updateFiltersKeywordsByIdV2(request: UpdateFiltersKeywordsByIdV2Request, id: String): UpdateFiltersKeywordsByIdV2Response

  /**
   * Remove keywords from a filter
   */
  public suspend fun deleteFiltersKeywordsByIdV2(id: String): DeleteFiltersKeywordsByIdV2Response

  /**
   * View a single status filter
   */
  public suspend fun getFiltersStatusesByIdV2(id: String): GetFiltersStatusesByIdV2Response

  /**
   * Remove a status from a filter group
   */
  public suspend fun deleteFiltersStatusesByIdV2(id: String): DeleteFiltersStatusesByIdV2Response

  @Serializable
  public sealed class GetFiltersV2Response : OperationResponse<List<Filter>> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetFiltersV2ResponseSuccess(
    override val body: List<Filter>,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetFiltersV2Response(),
      OperationResponseSuccess<List<Filter>> {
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
  public data class GetFiltersV2ResponseFailure401(
    override val body: Error,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetFiltersV2Response(),
      OperationResponseFailure<Error>

  @Serializable
  public data class GetFiltersV2ResponseFailure410(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetFiltersV2Response(),
      OperationResponseFailure<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class GetFiltersV2ResponseFailure(
    override val body: ValidationError,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetFiltersV2Response(),
      OperationResponseFailure<ValidationError>

  @Serializable
  public data class GetFiltersV2ResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : GetFiltersV2Response(),
      OperationResponseUnknownFailure

  @Serializable
  public data class CreateFilterV2Request(
    public val context: List<FilterContextEnum>,
    @SerialName("expires_in")
    public val expiresIn: Long? = null,
    @SerialName("filter_action")
    public val filterAction: String? = null,
    @SerialName("keywords_attributes")
    public val keywordsAttributes: List<KeywordsAttributes>? = null,
    public val title: String,
  ) {
    @Serializable
    public data class KeywordsAttributes(
      @SerialName("_destroy")
      public val Destroy: Boolean? = null,
      public val id: String? = null,
      public val keyword: String? = null,
      @SerialName("whole_word")
      public val wholeWord: Boolean? = null,
    )
  }

  @Serializable
  public sealed class CreateFilterV2Response : OperationResponse<Filter> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class CreateFilterV2ResponseSuccess(
    override val body: Filter,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : CreateFilterV2Response(),
      OperationResponseSuccess<Filter> {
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
  public data class CreateFilterV2ResponseFailure401(
    override val body: Error,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : CreateFilterV2Response(),
      OperationResponseFailure<Error>

  @Serializable
  public data class CreateFilterV2ResponseFailure(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : CreateFilterV2Response(),
      OperationResponseFailure<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class CreateFilterV2ResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : CreateFilterV2Response(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class GetFilterKeywordsV2Response : OperationResponse<List<FilterKeyword>> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetFilterKeywordsV2ResponseSuccess(
    override val body: List<FilterKeyword>,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetFilterKeywordsV2Response(),
      OperationResponseSuccess<List<FilterKeyword>> {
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
  public data class GetFilterKeywordsV2ResponseFailure401(
    override val body: Error,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetFilterKeywordsV2Response(),
      OperationResponseFailure<Error>

  @Serializable
  public data class GetFilterKeywordsV2ResponseFailure410(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetFilterKeywordsV2Response(),
      OperationResponseFailure<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class GetFilterKeywordsV2ResponseFailure(
    override val body: ValidationError,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetFilterKeywordsV2Response(),
      OperationResponseFailure<ValidationError>

  @Serializable
  public data class GetFilterKeywordsV2ResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : GetFilterKeywordsV2Response(),
      OperationResponseUnknownFailure

  @Serializable
  public data class PostFilterKeywordsV2Request(
    public val keyword: String,
    @SerialName("whole_word")
    public val wholeWord: Boolean? = null,
  )

  @Serializable
  public sealed class PostFilterKeywordsV2Response : OperationResponse<FilterKeyword> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class PostFilterKeywordsV2ResponseSuccess(
    override val body: FilterKeyword,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : PostFilterKeywordsV2Response(),
      OperationResponseSuccess<FilterKeyword> {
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
  public data class PostFilterKeywordsV2ResponseFailure401(
    override val body: Error,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : PostFilterKeywordsV2Response(),
      OperationResponseFailure<Error>

  @Serializable
  public data class PostFilterKeywordsV2ResponseFailure(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : PostFilterKeywordsV2Response(),
      OperationResponseFailure<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class PostFilterKeywordsV2ResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : PostFilterKeywordsV2Response(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class GetFilterStatusesV2Response : OperationResponse<List<FilterStatus>> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetFilterStatusesV2ResponseSuccess(
    override val body: List<FilterStatus>,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetFilterStatusesV2Response(),
      OperationResponseSuccess<List<FilterStatus>> {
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
  public data class GetFilterStatusesV2ResponseFailure401(
    override val body: Error,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetFilterStatusesV2Response(),
      OperationResponseFailure<Error>

  @Serializable
  public data class GetFilterStatusesV2ResponseFailure410(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetFilterStatusesV2Response(),
      OperationResponseFailure<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class GetFilterStatusesV2ResponseFailure(
    override val body: ValidationError,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetFilterStatusesV2Response(),
      OperationResponseFailure<ValidationError>

  @Serializable
  public data class GetFilterStatusesV2ResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : GetFilterStatusesV2Response(),
      OperationResponseUnknownFailure

  @Serializable
  public data class PostFilterStatusesV2Request(
    @SerialName("status_id")
    public val statusId: String,
  )

  @Serializable
  public sealed class PostFilterStatusesV2Response : OperationResponse<FilterStatus> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class PostFilterStatusesV2ResponseSuccess(
    override val body: FilterStatus,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : PostFilterStatusesV2Response(),
      OperationResponseSuccess<FilterStatus> {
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
  public data class PostFilterStatusesV2ResponseFailure401(
    override val body: Error,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : PostFilterStatusesV2Response(),
      OperationResponseFailure<Error>

  @Serializable
  public data class PostFilterStatusesV2ResponseFailure410(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : PostFilterStatusesV2Response(),
      OperationResponseFailure<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class PostFilterStatusesV2ResponseFailure(
    override val body: ValidationError,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : PostFilterStatusesV2Response(),
      OperationResponseFailure<ValidationError>

  @Serializable
  public data class PostFilterStatusesV2ResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : PostFilterStatusesV2Response(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class GetFilterV2Response : OperationResponse<Filter> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetFilterV2ResponseSuccess(
    override val body: Filter,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetFilterV2Response(),
      OperationResponseSuccess<Filter> {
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
  public data class GetFilterV2ResponseFailure401(
    override val body: Error,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetFilterV2Response(),
      OperationResponseFailure<Error>

  @Serializable
  public data class GetFilterV2ResponseFailure410(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetFilterV2Response(),
      OperationResponseFailure<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class GetFilterV2ResponseFailure(
    override val body: ValidationError,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetFilterV2Response(),
      OperationResponseFailure<ValidationError>

  @Serializable
  public data class GetFilterV2ResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : GetFilterV2Response(),
      OperationResponseUnknownFailure

  @Serializable
  public data class UpdateFilterV2Request(
    public val context: List<FilterContextEnum>? = null,
    @SerialName("expires_in")
    public val expiresIn: Long? = null,
    @SerialName("filter_action")
    public val filterAction: String? = null,
    @SerialName("keywords_attributes")
    public val keywordsAttributes: List<KeywordsAttributes>? = null,
    public val title: String? = null,
  ) {
    @Serializable
    public data class KeywordsAttributes(
      @SerialName("_destroy")
      public val Destroy: Boolean? = null,
      public val id: String? = null,
      public val keyword: String? = null,
      @SerialName("whole_word")
      public val wholeWord: Boolean? = null,
    )
  }

  @Serializable
  public sealed class UpdateFilterV2Response : OperationResponse<Filter> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class UpdateFilterV2ResponseSuccess(
    override val body: Filter,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : UpdateFilterV2Response(),
      OperationResponseSuccess<Filter> {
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
  public data class UpdateFilterV2ResponseFailure401(
    override val body: Error,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : UpdateFilterV2Response(),
      OperationResponseFailure<Error>

  @Serializable
  public data class UpdateFilterV2ResponseFailure410(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : UpdateFilterV2Response(),
      OperationResponseFailure<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class UpdateFilterV2ResponseFailure(
    override val body: ValidationError,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : UpdateFilterV2Response(),
      OperationResponseFailure<ValidationError>

  @Serializable
  public data class UpdateFilterV2ResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : UpdateFilterV2Response(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class DeleteFilterV2Response : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class DeleteFilterV2ResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : DeleteFilterV2Response(),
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
  public data class DeleteFilterV2ResponseFailure401(
    override val body: Error,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : DeleteFilterV2Response(),
      OperationResponseFailure<Error>

  @Serializable
  public data class DeleteFilterV2ResponseFailure410(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : DeleteFilterV2Response(),
      OperationResponseFailure<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class DeleteFilterV2ResponseFailure(
    override val body: ValidationError,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : DeleteFilterV2Response(),
      OperationResponseFailure<ValidationError>

  @Serializable
  public data class DeleteFilterV2ResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : DeleteFilterV2Response(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class GetFiltersKeywordsByIdV2Response : OperationResponse<FilterKeyword> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetFiltersKeywordsByIdV2ResponseSuccess(
    override val body: FilterKeyword,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetFiltersKeywordsByIdV2Response(),
      OperationResponseSuccess<FilterKeyword> {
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
  public data class GetFiltersKeywordsByIdV2ResponseFailure401(
    override val body: Error,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetFiltersKeywordsByIdV2Response(),
      OperationResponseFailure<Error>

  @Serializable
  public data class GetFiltersKeywordsByIdV2ResponseFailure410(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetFiltersKeywordsByIdV2Response(),
      OperationResponseFailure<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class GetFiltersKeywordsByIdV2ResponseFailure(
    override val body: ValidationError,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetFiltersKeywordsByIdV2Response(),
      OperationResponseFailure<ValidationError>

  @Serializable
  public data class GetFiltersKeywordsByIdV2ResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : GetFiltersKeywordsByIdV2Response(),
      OperationResponseUnknownFailure

  @Serializable
  public data class UpdateFiltersKeywordsByIdV2Request(
    public val keyword: String,
    @SerialName("whole_word")
    public val wholeWord: Boolean? = null,
  )

  @Serializable
  public sealed class UpdateFiltersKeywordsByIdV2Response : OperationResponse<FilterKeyword> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class UpdateFiltersKeywordsByIdV2ResponseSuccess(
    override val body: FilterKeyword,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : UpdateFiltersKeywordsByIdV2Response(),
      OperationResponseSuccess<FilterKeyword> {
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
  public data class UpdateFiltersKeywordsByIdV2ResponseFailure401(
    override val body: Error,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : UpdateFiltersKeywordsByIdV2Response(),
      OperationResponseFailure<Error>

  @Serializable
  public data class UpdateFiltersKeywordsByIdV2ResponseFailure(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : UpdateFiltersKeywordsByIdV2Response(),
      OperationResponseFailure<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class UpdateFiltersKeywordsByIdV2ResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : UpdateFiltersKeywordsByIdV2Response(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class DeleteFiltersKeywordsByIdV2Response : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class DeleteFiltersKeywordsByIdV2ResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : DeleteFiltersKeywordsByIdV2Response(),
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
  public data class DeleteFiltersKeywordsByIdV2ResponseFailure401(
    override val body: Error,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : DeleteFiltersKeywordsByIdV2Response(),
      OperationResponseFailure<Error>

  @Serializable
  public data class DeleteFiltersKeywordsByIdV2ResponseFailure410(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : DeleteFiltersKeywordsByIdV2Response(),
      OperationResponseFailure<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class DeleteFiltersKeywordsByIdV2ResponseFailure(
    override val body: ValidationError,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : DeleteFiltersKeywordsByIdV2Response(),
      OperationResponseFailure<ValidationError>

  @Serializable
  public data class DeleteFiltersKeywordsByIdV2ResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : DeleteFiltersKeywordsByIdV2Response(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class GetFiltersStatusesByIdV2Response : OperationResponse<FilterStatus> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetFiltersStatusesByIdV2ResponseSuccess(
    override val body: FilterStatus,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetFiltersStatusesByIdV2Response(),
      OperationResponseSuccess<FilterStatus> {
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
  public data class GetFiltersStatusesByIdV2ResponseFailure401(
    override val body: Error,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetFiltersStatusesByIdV2Response(),
      OperationResponseFailure<Error>

  @Serializable
  public data class GetFiltersStatusesByIdV2ResponseFailure410(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetFiltersStatusesByIdV2Response(),
      OperationResponseFailure<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class GetFiltersStatusesByIdV2ResponseFailure(
    override val body: ValidationError,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetFiltersStatusesByIdV2Response(),
      OperationResponseFailure<ValidationError>

  @Serializable
  public data class GetFiltersStatusesByIdV2ResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : GetFiltersStatusesByIdV2Response(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class DeleteFiltersStatusesByIdV2Response : OperationResponse<FilterStatus> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class DeleteFiltersStatusesByIdV2ResponseSuccess(
    override val body: FilterStatus,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : DeleteFiltersStatusesByIdV2Response(),
      OperationResponseSuccess<FilterStatus> {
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
  public data class DeleteFiltersStatusesByIdV2ResponseFailure401(
    override val body: Error,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : DeleteFiltersStatusesByIdV2Response(),
      OperationResponseFailure<Error>

  @Serializable
  public data class DeleteFiltersStatusesByIdV2ResponseFailure410(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : DeleteFiltersStatusesByIdV2Response(),
      OperationResponseFailure<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class DeleteFiltersStatusesByIdV2ResponseFailure(
    override val body: ValidationError,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : DeleteFiltersStatusesByIdV2Response(),
      OperationResponseFailure<ValidationError>

  @Serializable
  public data class DeleteFiltersStatusesByIdV2ResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : DeleteFiltersStatusesByIdV2Response(),
      OperationResponseUnknownFailure
}

public fun FiltersClient(configuration: ClientConfiguration = defaultClientConfiguration): FiltersClient = DefaultFiltersClient(configuration)

public class DefaultFiltersClient(
  private val configuration: ClientConfiguration = defaultClientConfiguration,
) : FiltersClient {
  override suspend fun getFiltersV2(): FiltersClient.GetFiltersV2Response {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.`get`("api/v2/filters") {
        configuration.authenticate(this, OAUTH2_SECURITY)
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> FiltersClient.GetFiltersV2ResponseSuccess(response.body<List<Filter>>(), response.headers)
        401, 404, 429, 503 -> FiltersClient.GetFiltersV2ResponseFailure401(response.body<Error>(), response.headers)
        410 -> FiltersClient.GetFiltersV2ResponseFailure410(response.headers)
        422 -> FiltersClient.GetFiltersV2ResponseFailure(response.body<ValidationError>(), response.headers)
        else -> FiltersClient.GetFiltersV2ResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return FiltersClient.GetFiltersV2ResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun createFilterV2(request: FiltersClient.CreateFilterV2Request): FiltersClient.CreateFilterV2Response {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.post("api/v2/filters") {
        configuration.authenticate(this, OAUTH2_SECURITY)
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> FiltersClient.CreateFilterV2ResponseSuccess(response.body<Filter>(), response.headers)
        401, 404, 422, 429, 503 -> FiltersClient.CreateFilterV2ResponseFailure401(response.body<Error>(), response.headers)
        410 -> FiltersClient.CreateFilterV2ResponseFailure(response.headers)
        else -> FiltersClient.CreateFilterV2ResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return FiltersClient.CreateFilterV2ResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun getFilterKeywordsV2(filterId: String): FiltersClient.GetFilterKeywordsV2Response {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.`get`("api/v2/filters/{filter_id}/keywords".replace("/{filter_id}", "/${filterId.encodeURLPathPart()}")) {
        configuration.authenticate(this, OAUTH2_SECURITY)
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> FiltersClient.GetFilterKeywordsV2ResponseSuccess(response.body<List<FilterKeyword>>(), response.headers)
        401, 404, 429, 503 -> FiltersClient.GetFilterKeywordsV2ResponseFailure401(response.body<Error>(), response.headers)
        410 -> FiltersClient.GetFilterKeywordsV2ResponseFailure410(response.headers)
        422 -> FiltersClient.GetFilterKeywordsV2ResponseFailure(response.body<ValidationError>(), response.headers)
        else -> FiltersClient.GetFilterKeywordsV2ResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return FiltersClient.GetFilterKeywordsV2ResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun postFilterKeywordsV2(request: FiltersClient.PostFilterKeywordsV2Request, filterId: String): FiltersClient.PostFilterKeywordsV2Response {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.post("api/v2/filters/{filter_id}/keywords".replace("/{filter_id}", "/${filterId.encodeURLPathPart()}")) {
        configuration.authenticate(this, OAUTH2_SECURITY)
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> FiltersClient.PostFilterKeywordsV2ResponseSuccess(response.body<FilterKeyword>(), response.headers)
        401, 404, 422, 429, 503 -> FiltersClient.PostFilterKeywordsV2ResponseFailure401(response.body<Error>(), response.headers)
        410 -> FiltersClient.PostFilterKeywordsV2ResponseFailure(response.headers)
        else -> FiltersClient.PostFilterKeywordsV2ResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return FiltersClient.PostFilterKeywordsV2ResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun getFilterStatusesV2(filterId: String): FiltersClient.GetFilterStatusesV2Response {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.`get`("api/v2/filters/{filter_id}/statuses".replace("/{filter_id}", "/${filterId.encodeURLPathPart()}")) {
        configuration.authenticate(this, OAUTH2_SECURITY)
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> FiltersClient.GetFilterStatusesV2ResponseSuccess(response.body<List<FilterStatus>>(), response.headers)
        401, 404, 429, 503 -> FiltersClient.GetFilterStatusesV2ResponseFailure401(response.body<Error>(), response.headers)
        410 -> FiltersClient.GetFilterStatusesV2ResponseFailure410(response.headers)
        422 -> FiltersClient.GetFilterStatusesV2ResponseFailure(response.body<ValidationError>(), response.headers)
        else -> FiltersClient.GetFilterStatusesV2ResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return FiltersClient.GetFilterStatusesV2ResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun postFilterStatusesV2(request: FiltersClient.PostFilterStatusesV2Request, filterId: String): FiltersClient.PostFilterStatusesV2Response {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.post("api/v2/filters/{filter_id}/statuses".replace("/{filter_id}", "/${filterId.encodeURLPathPart()}")) {
        configuration.authenticate(this, OAUTH2_SECURITY)
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> FiltersClient.PostFilterStatusesV2ResponseSuccess(response.body<FilterStatus>(), response.headers)
        401, 404, 429, 503 -> FiltersClient.PostFilterStatusesV2ResponseFailure401(response.body<Error>(), response.headers)
        410 -> FiltersClient.PostFilterStatusesV2ResponseFailure410(response.headers)
        422 -> FiltersClient.PostFilterStatusesV2ResponseFailure(response.body<ValidationError>(), response.headers)
        else -> FiltersClient.PostFilterStatusesV2ResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return FiltersClient.PostFilterStatusesV2ResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun getFilterV2(id: String): FiltersClient.GetFilterV2Response {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.`get`("api/v2/filters/{id}".replace("/{id}", "/${id.encodeURLPathPart()}")) {
        configuration.authenticate(this, OAUTH2_SECURITY)
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> FiltersClient.GetFilterV2ResponseSuccess(response.body<Filter>(), response.headers)
        401, 404, 429, 503 -> FiltersClient.GetFilterV2ResponseFailure401(response.body<Error>(), response.headers)
        410 -> FiltersClient.GetFilterV2ResponseFailure410(response.headers)
        422 -> FiltersClient.GetFilterV2ResponseFailure(response.body<ValidationError>(), response.headers)
        else -> FiltersClient.GetFilterV2ResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return FiltersClient.GetFilterV2ResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun updateFilterV2(request: FiltersClient.UpdateFilterV2Request?, id: String): FiltersClient.UpdateFilterV2Response {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.put("api/v2/filters/{id}".replace("/{id}", "/${id.encodeURLPathPart()}")) {
        configuration.authenticate(this, OAUTH2_SECURITY)
        if (request != null) {
          setBody(request)
          contentType(ContentType.Application.Json)
        }
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> FiltersClient.UpdateFilterV2ResponseSuccess(response.body<Filter>(), response.headers)
        401, 404, 429, 503 -> FiltersClient.UpdateFilterV2ResponseFailure401(response.body<Error>(), response.headers)
        410 -> FiltersClient.UpdateFilterV2ResponseFailure410(response.headers)
        422 -> FiltersClient.UpdateFilterV2ResponseFailure(response.body<ValidationError>(), response.headers)
        else -> FiltersClient.UpdateFilterV2ResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return FiltersClient.UpdateFilterV2ResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun deleteFilterV2(id: String): FiltersClient.DeleteFilterV2Response {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.delete("api/v2/filters/{id}".replace("/{id}", "/${id.encodeURLPathPart()}")) {
        configuration.authenticate(this, OAUTH2_SECURITY)
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> FiltersClient.DeleteFilterV2ResponseSuccess(response.headers)
        401, 404, 429, 503 -> FiltersClient.DeleteFilterV2ResponseFailure401(response.body<Error>(), response.headers)
        410 -> FiltersClient.DeleteFilterV2ResponseFailure410(response.headers)
        422 -> FiltersClient.DeleteFilterV2ResponseFailure(response.body<ValidationError>(), response.headers)
        else -> FiltersClient.DeleteFilterV2ResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return FiltersClient.DeleteFilterV2ResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun getFiltersKeywordsByIdV2(id: String): FiltersClient.GetFiltersKeywordsByIdV2Response {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.`get`("api/v2/filters/keywords/{id}".replace("/{id}", "/${id.encodeURLPathPart()}")) {
        configuration.authenticate(this, OAUTH2_SECURITY)
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> FiltersClient.GetFiltersKeywordsByIdV2ResponseSuccess(response.body<FilterKeyword>(), response.headers)
        401, 404, 429, 503 -> FiltersClient.GetFiltersKeywordsByIdV2ResponseFailure401(response.body<Error>(), response.headers)
        410 -> FiltersClient.GetFiltersKeywordsByIdV2ResponseFailure410(response.headers)
        422 -> FiltersClient.GetFiltersKeywordsByIdV2ResponseFailure(response.body<ValidationError>(), response.headers)
        else -> FiltersClient.GetFiltersKeywordsByIdV2ResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return FiltersClient.GetFiltersKeywordsByIdV2ResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun updateFiltersKeywordsByIdV2(request: FiltersClient.UpdateFiltersKeywordsByIdV2Request, id: String): FiltersClient.UpdateFiltersKeywordsByIdV2Response {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.put("api/v2/filters/keywords/{id}".replace("/{id}", "/${id.encodeURLPathPart()}")) {
        configuration.authenticate(this, OAUTH2_SECURITY)
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> FiltersClient.UpdateFiltersKeywordsByIdV2ResponseSuccess(response.body<FilterKeyword>(), response.headers)
        401, 404, 422, 429, 503 -> FiltersClient.UpdateFiltersKeywordsByIdV2ResponseFailure401(response.body<Error>(), response.headers)
        410 -> FiltersClient.UpdateFiltersKeywordsByIdV2ResponseFailure(response.headers)
        else -> FiltersClient.UpdateFiltersKeywordsByIdV2ResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return FiltersClient.UpdateFiltersKeywordsByIdV2ResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun deleteFiltersKeywordsByIdV2(id: String): FiltersClient.DeleteFiltersKeywordsByIdV2Response {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.delete("api/v2/filters/keywords/{id}".replace("/{id}", "/${id.encodeURLPathPart()}")) {
        configuration.authenticate(this, OAUTH2_SECURITY)
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> FiltersClient.DeleteFiltersKeywordsByIdV2ResponseSuccess(response.headers)
        401, 404, 429, 503 -> FiltersClient.DeleteFiltersKeywordsByIdV2ResponseFailure401(response.body<Error>(), response.headers)
        410 -> FiltersClient.DeleteFiltersKeywordsByIdV2ResponseFailure410(response.headers)
        422 -> FiltersClient.DeleteFiltersKeywordsByIdV2ResponseFailure(response.body<ValidationError>(), response.headers)
        else -> FiltersClient.DeleteFiltersKeywordsByIdV2ResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return FiltersClient.DeleteFiltersKeywordsByIdV2ResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun getFiltersStatusesByIdV2(id: String): FiltersClient.GetFiltersStatusesByIdV2Response {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.`get`("api/v2/filters/statuses/{id}".replace("/{id}", "/${id.encodeURLPathPart()}")) {
        configuration.authenticate(this, OAUTH2_SECURITY)
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> FiltersClient.GetFiltersStatusesByIdV2ResponseSuccess(response.body<FilterStatus>(), response.headers)
        401, 404, 429, 503 -> FiltersClient.GetFiltersStatusesByIdV2ResponseFailure401(response.body<Error>(), response.headers)
        410 -> FiltersClient.GetFiltersStatusesByIdV2ResponseFailure410(response.headers)
        422 -> FiltersClient.GetFiltersStatusesByIdV2ResponseFailure(response.body<ValidationError>(), response.headers)
        else -> FiltersClient.GetFiltersStatusesByIdV2ResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return FiltersClient.GetFiltersStatusesByIdV2ResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun deleteFiltersStatusesByIdV2(id: String): FiltersClient.DeleteFiltersStatusesByIdV2Response {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.delete("api/v2/filters/statuses/{id}".replace("/{id}", "/${id.encodeURLPathPart()}")) {
        configuration.authenticate(this, OAUTH2_SECURITY)
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> FiltersClient.DeleteFiltersStatusesByIdV2ResponseSuccess(response.body<FilterStatus>(), response.headers)
        401, 404, 429, 503 -> FiltersClient.DeleteFiltersStatusesByIdV2ResponseFailure401(response.body<Error>(), response.headers)
        410 -> FiltersClient.DeleteFiltersStatusesByIdV2ResponseFailure410(response.headers)
        422 -> FiltersClient.DeleteFiltersStatusesByIdV2ResponseFailure(response.body<ValidationError>(), response.headers)
        else -> FiltersClient.DeleteFiltersStatusesByIdV2ResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return FiltersClient.DeleteFiltersStatusesByIdV2ResponseUnknownFailure(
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
