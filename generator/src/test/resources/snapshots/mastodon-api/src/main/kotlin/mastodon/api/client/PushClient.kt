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
import mastodon.api.model.ValidationError
import mastodon.api.model.WebPushSubscription

public interface PushClient {
  /**
   * Get current subscription
   */
  public suspend fun getPushSubscription(): GetPushSubscriptionResponse

  /**
   * Change types of notifications
   */
  public suspend fun putPushSubscription(request: PutPushSubscriptionRequest? = null): PutPushSubscriptionResponse

  /**
   * Subscribe to push notifications
   */
  public suspend fun createPushSubscription(request: CreatePushSubscriptionRequest): CreatePushSubscriptionResponse

  /**
   * Remove current subscription
   */
  public suspend fun deletePushSubscription(): DeletePushSubscriptionResponse

  @Serializable
  public sealed class GetPushSubscriptionResponse : OperationResponse<WebPushSubscription> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetPushSubscriptionResponseSuccess(
    override val body: WebPushSubscription,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetPushSubscriptionResponse(),
      OperationResponseSuccess<WebPushSubscription> {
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
  public data class GetPushSubscriptionResponseFailure401(
    override val body: Error,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetPushSubscriptionResponse(),
      OperationResponseFailure<Error>

  @Serializable
  public data class GetPushSubscriptionResponseFailure410(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetPushSubscriptionResponse(),
      OperationResponseFailure<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class GetPushSubscriptionResponseFailure(
    override val body: ValidationError,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetPushSubscriptionResponse(),
      OperationResponseFailure<ValidationError>

  @Serializable
  public data class GetPushSubscriptionResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : GetPushSubscriptionResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public data class PutPushSubscriptionRequest(
    public val `data`: Data? = null,
    public val policy: String? = null,
  ) {
    @Serializable
    public data class Data(
      public val alerts: Alerts? = null,
    ) {
      @Serializable
      public data class Alerts(
        @SerialName("admin.report")
        public val adminReport: Boolean? = null,
        @SerialName("admin.sign_up")
        public val adminSignUp: Boolean? = null,
        public val favourite: Boolean? = null,
        public val follow: Boolean? = null,
        @SerialName("follow_request")
        public val followRequest: Boolean? = null,
        public val mention: Boolean? = null,
        public val poll: Boolean? = null,
        public val reblog: Boolean? = null,
        public val status: Boolean? = null,
        public val update: Boolean? = null,
      )
    }
  }

  @Serializable
  public sealed class PutPushSubscriptionResponse : OperationResponse<WebPushSubscription> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class PutPushSubscriptionResponseSuccess(
    override val body: WebPushSubscription,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : PutPushSubscriptionResponse(),
      OperationResponseSuccess<WebPushSubscription> {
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
  public data class PutPushSubscriptionResponseFailure401(
    override val body: Error,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : PutPushSubscriptionResponse(),
      OperationResponseFailure<Error>

  @Serializable
  public data class PutPushSubscriptionResponseFailure410(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : PutPushSubscriptionResponse(),
      OperationResponseFailure<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class PutPushSubscriptionResponseFailure(
    override val body: ValidationError,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : PutPushSubscriptionResponse(),
      OperationResponseFailure<ValidationError>

  @Serializable
  public data class PutPushSubscriptionResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : PutPushSubscriptionResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public data class CreatePushSubscriptionRequest(
    public val `data`: Data? = null,
    public val subscription: Subscription,
  ) {
    @Serializable
    public data class Data(
      public val alerts: Alerts? = null,
      public val policy: String? = null,
    ) {
      @Serializable
      public data class Alerts(
        @SerialName("admin.report")
        public val adminReport: Boolean? = null,
        @SerialName("admin.sign_up")
        public val adminSignUp: Boolean? = null,
        public val favourite: Boolean? = null,
        public val follow: Boolean? = null,
        @SerialName("follow_request")
        public val followRequest: Boolean? = null,
        public val mention: Boolean? = null,
        public val poll: Boolean? = null,
        public val quote: Boolean? = null,
        @SerialName("quoted_update")
        public val quotedUpdate: Boolean? = null,
        public val reblog: Boolean? = null,
        public val status: Boolean? = null,
        public val update: Boolean? = null,
      )
    }

    @Serializable
    public data class Subscription(
      public val endpoint: String? = null,
      public val keys: Keys? = null,
      public val standard: Boolean? = null,
    ) {
      @Serializable
      public data class Keys(
        public val auth: String? = null,
        public val p256dh: String? = null,
      )
    }
  }

  @Serializable
  public sealed class CreatePushSubscriptionResponse : OperationResponse<WebPushSubscription> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class CreatePushSubscriptionResponseSuccess(
    override val body: WebPushSubscription,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : CreatePushSubscriptionResponse(),
      OperationResponseSuccess<WebPushSubscription> {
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
  public data class CreatePushSubscriptionResponseFailure401(
    override val body: Error,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : CreatePushSubscriptionResponse(),
      OperationResponseFailure<Error>

  @Serializable
  public data class CreatePushSubscriptionResponseFailure410(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : CreatePushSubscriptionResponse(),
      OperationResponseFailure<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class CreatePushSubscriptionResponseFailure(
    override val body: ValidationError,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : CreatePushSubscriptionResponse(),
      OperationResponseFailure<ValidationError>

  @Serializable
  public data class CreatePushSubscriptionResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : CreatePushSubscriptionResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class DeletePushSubscriptionResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class DeletePushSubscriptionResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : DeletePushSubscriptionResponse(),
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
  public data class DeletePushSubscriptionResponseFailure401(
    override val body: Error,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : DeletePushSubscriptionResponse(),
      OperationResponseFailure<Error>

  @Serializable
  public data class DeletePushSubscriptionResponseFailure410(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : DeletePushSubscriptionResponse(),
      OperationResponseFailure<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class DeletePushSubscriptionResponseFailure(
    override val body: ValidationError,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : DeletePushSubscriptionResponse(),
      OperationResponseFailure<ValidationError>

  @Serializable
  public data class DeletePushSubscriptionResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : DeletePushSubscriptionResponse(),
      OperationResponseUnknownFailure
}

public fun PushClient(configuration: ClientConfiguration = defaultClientConfiguration): PushClient = DefaultPushClient(configuration)

public class DefaultPushClient(
  private val configuration: ClientConfiguration = defaultClientConfiguration,
) : PushClient {
  override suspend fun getPushSubscription(): PushClient.GetPushSubscriptionResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.`get`("api/v1/push/subscription") {
        configuration.authenticate(this, OAUTH2_SECURITY)
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> PushClient.GetPushSubscriptionResponseSuccess(response.body<WebPushSubscription>(), response.headers)
        401, 404, 429, 503 -> PushClient.GetPushSubscriptionResponseFailure401(response.body<Error>(), response.headers)
        410 -> PushClient.GetPushSubscriptionResponseFailure410(response.headers)
        422 -> PushClient.GetPushSubscriptionResponseFailure(response.body<ValidationError>(), response.headers)
        else -> PushClient.GetPushSubscriptionResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return PushClient.GetPushSubscriptionResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun putPushSubscription(request: PushClient.PutPushSubscriptionRequest?): PushClient.PutPushSubscriptionResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.put("api/v1/push/subscription") {
        configuration.authenticate(this, OAUTH2_SECURITY)
        if (request != null) {
          setBody(request)
          contentType(ContentType.Application.Json)
        }
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> PushClient.PutPushSubscriptionResponseSuccess(response.body<WebPushSubscription>(), response.headers)
        401, 404, 429, 503 -> PushClient.PutPushSubscriptionResponseFailure401(response.body<Error>(), response.headers)
        410 -> PushClient.PutPushSubscriptionResponseFailure410(response.headers)
        422 -> PushClient.PutPushSubscriptionResponseFailure(response.body<ValidationError>(), response.headers)
        else -> PushClient.PutPushSubscriptionResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return PushClient.PutPushSubscriptionResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun createPushSubscription(request: PushClient.CreatePushSubscriptionRequest): PushClient.CreatePushSubscriptionResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.post("api/v1/push/subscription") {
        configuration.authenticate(this, OAUTH2_SECURITY)
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> PushClient.CreatePushSubscriptionResponseSuccess(response.body<WebPushSubscription>(), response.headers)
        401, 404, 429, 503 -> PushClient.CreatePushSubscriptionResponseFailure401(response.body<Error>(), response.headers)
        410 -> PushClient.CreatePushSubscriptionResponseFailure410(response.headers)
        422 -> PushClient.CreatePushSubscriptionResponseFailure(response.body<ValidationError>(), response.headers)
        else -> PushClient.CreatePushSubscriptionResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return PushClient.CreatePushSubscriptionResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun deletePushSubscription(): PushClient.DeletePushSubscriptionResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.delete("api/v1/push/subscription") {
        configuration.authenticate(this, OAUTH2_SECURITY)
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> PushClient.DeletePushSubscriptionResponseSuccess(response.headers)
        401, 404, 429, 503 -> PushClient.DeletePushSubscriptionResponseFailure401(response.body<Error>(), response.headers)
        410 -> PushClient.DeletePushSubscriptionResponseFailure410(response.headers)
        422 -> PushClient.DeletePushSubscriptionResponseFailure(response.body<ValidationError>(), response.headers)
        else -> PushClient.DeletePushSubscriptionResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return PushClient.DeletePushSubscriptionResponseUnknownFailure(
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
