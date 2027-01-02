package mastodon.api.client

import io.ktor.client.call.body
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
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient
import mastodon.api.client.ClientConfiguration.Companion.defaultClientConfiguration
import mastodon.api.model.Error
import mastodon.api.model.ValidationError

public interface EmailsClient {
  /**
   * Resend confirmation email
   */
  public suspend fun createEmailConfirmations(request: CreateEmailConfirmationsRequest? = null): CreateEmailConfirmationsResponse

  @Serializable
  public data class CreateEmailConfirmationsRequest(
    public val email: String? = null,
  )

  @Serializable
  public sealed class CreateEmailConfirmationsResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class CreateEmailConfirmationsResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : CreateEmailConfirmationsResponse(),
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
  public data class CreateEmailConfirmationsResponseFailure401(
    override val body: Error,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : CreateEmailConfirmationsResponse(),
      OperationResponseFailure<Error>

  @Serializable
  public data class CreateEmailConfirmationsResponseFailure410(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : CreateEmailConfirmationsResponse(),
      OperationResponseFailure<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class CreateEmailConfirmationsResponseFailure(
    override val body: ValidationError,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : CreateEmailConfirmationsResponse(),
      OperationResponseFailure<ValidationError>

  @Serializable
  public data class CreateEmailConfirmationsResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : CreateEmailConfirmationsResponse(),
      OperationResponseUnknownFailure
}

public fun EmailsClient(configuration: ClientConfiguration = defaultClientConfiguration): EmailsClient = DefaultEmailsClient(configuration)

public class DefaultEmailsClient(
  private val configuration: ClientConfiguration = defaultClientConfiguration,
) : EmailsClient {
  override suspend fun createEmailConfirmations(request: EmailsClient.CreateEmailConfirmationsRequest?): EmailsClient.CreateEmailConfirmationsResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.post("api/v1/emails/confirmations") {
        configuration.authenticate(this, OAUTH2_SECURITY)
        if (request != null) {
          setBody(request)
          contentType(ContentType.Application.Json)
        }
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> EmailsClient.CreateEmailConfirmationsResponseSuccess(response.headers)
        401, 403, 404, 429, 503 -> EmailsClient.CreateEmailConfirmationsResponseFailure401(response.body<Error>(), response.headers)
        410 -> EmailsClient.CreateEmailConfirmationsResponseFailure410(response.headers)
        422 -> EmailsClient.CreateEmailConfirmationsResponseFailure(response.body<ValidationError>(), response.headers)
        else -> EmailsClient.CreateEmailConfirmationsResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return EmailsClient.CreateEmailConfirmationsResponseUnknownFailure(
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
