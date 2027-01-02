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
import kotlin.collections.Map
import kotlin.collections.Set
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.io.Buffer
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
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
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
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : CreateMarkerResponse(),
      OperationResponseUnknownFailure
}

public fun MarkersClient(configuration: ClientConfiguration = defaultClientConfiguration): MarkersClient = DefaultMarkersClient(configuration)

public class DefaultMarkersClient(
  private val configuration: ClientConfiguration = defaultClientConfiguration,
) : MarkersClient {
  override suspend fun getMarkers(timeline: List<FilterContextEnum>?): MarkersClient.GetMarkersResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.`get`("api/v1/markers") {
        url {
          if (timeline != null) {
            parameters.appendAll("timeline", timeline.map { it.serialName() })
          }
        }
        configuration.authenticate(this, OAUTH2_SECURITY)
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> MarkersClient.GetMarkersResponseSuccess(response.body<Map<String, Marker>>(), response.headers)
        401, 404, 429, 503 -> MarkersClient.GetMarkersResponseFailure401(response.body<Error>(), response.headers)
        410 -> MarkersClient.GetMarkersResponseFailure410(response.headers)
        422 -> MarkersClient.GetMarkersResponseFailure(response.body<ValidationError>(), response.headers)
        else -> MarkersClient.GetMarkersResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return MarkersClient.GetMarkersResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun createMarker(request: MarkersClient.CreateMarkerRequest?): MarkersClient.CreateMarkerResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.post("api/v1/markers") {
        configuration.authenticate(this, OAUTH2_SECURITY)
        if (request != null) {
          setBody(request)
          contentType(ContentType.Application.Json)
        }
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> MarkersClient.CreateMarkerResponseSuccess(response.body<Map<String, Marker>>(), response.headers)
        401, 404, 429, 503 -> MarkersClient.CreateMarkerResponseFailure401(response.body<Error>(), response.headers)
        410 -> MarkersClient.CreateMarkerResponseFailure410(response.headers)
        422 -> MarkersClient.CreateMarkerResponseFailure(response.body<ValidationError>(), response.headers)
        else -> MarkersClient.CreateMarkerResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return MarkersClient.CreateMarkerResponseUnknownFailure(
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
