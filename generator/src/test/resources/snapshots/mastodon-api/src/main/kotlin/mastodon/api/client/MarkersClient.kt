package mastodon.api.client

import io.ktor.client.call.body
import io.ktor.client.request.`get`
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.Headers
import io.ktor.http.contentType
import kotlin.Int
import kotlin.String
import kotlin.Unit
import kotlin.collections.List
import kotlin.collections.Map
import kotlin.collections.Set
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient
import mastodon.api.client.ClientConfiguration.Companion.defaultClientConfiguration
import mastodon.api.model.Error
import mastodon.api.model.FilterContextEnum
import mastodon.api.model.Marker
import mastodon.api.model.ValidationError

public interface MarkersClient {
  /**
   * Get saved timeline positions
   */
  public suspend fun getMarkers(timeline: List<FilterContextEnum>? = null): GetMarkersResponse

  /**
   * Save your position in a timeline
   */
  public suspend fun createMarker(request: CreateMarkerRequest? = null): CreateMarkerResponse

  @Serializable
  public sealed class GetMarkersResponse : OperationResponse<Map<String, Marker>> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetMarkersResponseSuccess(
    override val body: Map<String, Marker>,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetMarkersResponse(),
      OperationResponseSuccess<Map<String, Marker>> {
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
  public data class GetMarkersResponseFailure401(
    override val body: Error,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetMarkersResponse(),
      OperationResponseFailure<Error>

  @Serializable
  public data class GetMarkersResponseFailure410(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetMarkersResponse(),
      OperationResponseFailure<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class GetMarkersResponseFailure(
    override val body: ValidationError,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetMarkersResponse(),
      OperationResponseFailure<ValidationError>

  @Serializable
  public data class GetMarkersResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetMarkersResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public data class CreateMarkerRequest(
    public val home: Home? = null,
    public val notifications: Notifications? = null,
  ) {
    @Serializable
    public data class Home(
      @SerialName("last_read_id")
      public val lastReadId: String? = null,
    )

    @Serializable
    public data class Notifications(
      @SerialName("last_read_id")
      public val lastReadId: String? = null,
    )
  }

  @Serializable
  public sealed class CreateMarkerResponse : OperationResponse<Map<String, Marker>> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class CreateMarkerResponseSuccess(
    override val body: Map<String, Marker>,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : CreateMarkerResponse(),
      OperationResponseSuccess<Map<String, Marker>> {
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
  public data class CreateMarkerResponseFailure401(
    override val body: Error,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : CreateMarkerResponse(),
      OperationResponseFailure<Error>

  @Serializable
  public data class CreateMarkerResponseFailure410(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : CreateMarkerResponse(),
      OperationResponseFailure<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class CreateMarkerResponseFailure(
    override val body: ValidationError,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : CreateMarkerResponse(),
      OperationResponseFailure<ValidationError>

  @Serializable
  public data class CreateMarkerResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : CreateMarkerResponse(),
      OperationResponseUnknownFailure
}

public fun MarkersClient(configuration: ClientConfiguration = defaultClientConfiguration): MarkersClient = DefaultMarkersClient(configuration)

public class DefaultMarkersClient(
  private val configuration: ClientConfiguration = defaultClientConfiguration,
) : MarkersClient {
  override suspend fun getMarkers(timeline: List<FilterContextEnum>?): MarkersClient.GetMarkersResponse {
    try {
      val response = configuration.client.`get`("api/v1/markers") {
        url {
          if (timeline != null) {
            parameters.appendAll("timeline", timeline.map { it.serialName() })
          }
        }
        configuration.authenticate(this, OAUTH2_SECURITY)
      }
      return when (response.status.value) {
        200 -> MarkersClient.GetMarkersResponseSuccess(response.body<Map<String, Marker>>(), response.headers)
        401, 404, 429, 503 -> MarkersClient.GetMarkersResponseFailure401(response.body<Error>(), response.headers)
        410 -> MarkersClient.GetMarkersResponseFailure410(response.headers)
        422 -> MarkersClient.GetMarkersResponseFailure(response.body<ValidationError>(), response.headers)
        else -> MarkersClient.GetMarkersResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return MarkersClient.GetMarkersResponseUnknownFailure(500)
    }
  }

  override suspend fun createMarker(request: MarkersClient.CreateMarkerRequest?): MarkersClient.CreateMarkerResponse {
    try {
      val response = configuration.client.post("api/v1/markers") {
        configuration.authenticate(this, OAUTH2_SECURITY)
        if (request != null) {
          setBody(request)
          contentType(ContentType.Application.Json)
        }
      }
      return when (response.status.value) {
        200 -> MarkersClient.CreateMarkerResponseSuccess(response.body<Map<String, Marker>>(), response.headers)
        401, 404, 429, 503 -> MarkersClient.CreateMarkerResponseFailure401(response.body<Error>(), response.headers)
        410 -> MarkersClient.CreateMarkerResponseFailure410(response.headers)
        422 -> MarkersClient.CreateMarkerResponseFailure(response.body<ValidationError>(), response.headers)
        else -> MarkersClient.CreateMarkerResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return MarkersClient.CreateMarkerResponseUnknownFailure(500)
    }
  }

  private companion object {
    private val OAUTH2_SECURITY: List<Set<ClientConfiguration.SecurityScheme>> =
        listOf(setOf(ClientConfiguration.SecurityScheme.OAUTH2))
  }
}
