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
import kotlin.collections.Set
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.io.Buffer
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient
import mastodon.api.client.ClientConfiguration.Companion.defaultClientConfiguration
import mastodon.api.model.Application
import mastodon.api.model.CredentialApplication
import mastodon.api.model.Error
import mastodon.api.model.ValidationError

public interface AppsClient {
  /**
   * Create an application
   */
  public suspend fun createApp(request: CreateAppRequest): CreateAppResponse

  /**
   * Verify your app works
   */
  public suspend fun getAppsVerifyCredentials(): GetAppsVerifyCredentialsResponse

  @Serializable
  public data class CreateAppRequest(
    @SerialName("client_name")
    public val clientName: String,
    @SerialName("redirect_uris")
    public val redirectUris: List<String>,
    public val scopes: String? = "read",
    public val website: String? = null,
  )

  @Serializable
  public sealed class CreateAppResponse : OperationResponse<CredentialApplication> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class CreateAppResponseSuccess(
    override val body: CredentialApplication,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : CreateAppResponse(),
      OperationResponseSuccess<CredentialApplication> {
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
  public data class CreateAppResponseFailure401(
    override val body: Error,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : CreateAppResponse(),
      OperationResponseFailure<Error>

  @Serializable
  public data class CreateAppResponseFailure(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : CreateAppResponse(),
      OperationResponseFailure<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class CreateAppResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : CreateAppResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class GetAppsVerifyCredentialsResponse : OperationResponse<Application> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetAppsVerifyCredentialsResponseSuccess(
    override val body: Application,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetAppsVerifyCredentialsResponse(),
      OperationResponseSuccess<Application> {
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
  public data class GetAppsVerifyCredentialsResponseFailure401(
    override val body: Error,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetAppsVerifyCredentialsResponse(),
      OperationResponseFailure<Error>

  @Serializable
  public data class GetAppsVerifyCredentialsResponseFailure410(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetAppsVerifyCredentialsResponse(),
      OperationResponseFailure<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class GetAppsVerifyCredentialsResponseFailure(
    override val body: ValidationError,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetAppsVerifyCredentialsResponse(),
      OperationResponseFailure<ValidationError>

  @Serializable
  public data class GetAppsVerifyCredentialsResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : GetAppsVerifyCredentialsResponse(),
      OperationResponseUnknownFailure
}

public fun AppsClient(configuration: ClientConfiguration = defaultClientConfiguration): AppsClient = DefaultAppsClient(configuration)

public class DefaultAppsClient(
  private val configuration: ClientConfiguration = defaultClientConfiguration,
) : AppsClient {
  override suspend fun createApp(request: AppsClient.CreateAppRequest): AppsClient.CreateAppResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.post("api/v1/apps") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> AppsClient.CreateAppResponseSuccess(response.body<CredentialApplication>(), response.headers)
        401, 404, 422, 429, 503 -> AppsClient.CreateAppResponseFailure401(response.body<Error>(), response.headers)
        410 -> AppsClient.CreateAppResponseFailure(response.headers)
        else -> AppsClient.CreateAppResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return AppsClient.CreateAppResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun getAppsVerifyCredentials(): AppsClient.GetAppsVerifyCredentialsResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.`get`("api/v1/apps/verify_credentials") {
        configuration.authenticate(this, OAUTH2_SECURITY)
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> AppsClient.GetAppsVerifyCredentialsResponseSuccess(response.body<Application>(), response.headers)
        401, 404, 429, 503 -> AppsClient.GetAppsVerifyCredentialsResponseFailure401(response.body<Error>(), response.headers)
        410 -> AppsClient.GetAppsVerifyCredentialsResponseFailure410(response.headers)
        422 -> AppsClient.GetAppsVerifyCredentialsResponseFailure(response.body<ValidationError>(), response.headers)
        else -> AppsClient.GetAppsVerifyCredentialsResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return AppsClient.GetAppsVerifyCredentialsResponseUnknownFailure(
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
