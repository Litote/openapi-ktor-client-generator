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
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.io.Buffer
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient
import mastodon.api.client.ClientConfiguration.Companion.defaultClientConfiguration
import mastodon.api.model.Error
import mastodon.api.model.OEmbedResponse
import mastodon.api.model.ValidationError

public interface OembedClient {
  /**
   * Get OEmbed info as JSON
   */
  public suspend fun getOembed(
    url: String,
    maxheight: Long? = null,
    maxwidth: Long? = 400,
  ): GetOembedResponse

  @Serializable
  public sealed class GetOembedResponse : OperationResponse<OEmbedResponse> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetOembedResponseSuccess(
    override val body: OEmbedResponse,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetOembedResponse(),
      OperationResponseSuccess<OEmbedResponse> {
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
  public data class GetOembedResponseFailure401(
    override val body: Error,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetOembedResponse(),
      OperationResponseFailure<Error>

  @Serializable
  public data class GetOembedResponseFailure410(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetOembedResponse(),
      OperationResponseFailure<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class GetOembedResponseFailure(
    override val body: ValidationError,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetOembedResponse(),
      OperationResponseFailure<ValidationError>

  @Serializable
  public data class GetOembedResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : GetOembedResponse(),
      OperationResponseUnknownFailure
}

public fun OembedClient(configuration: ClientConfiguration = defaultClientConfiguration): OembedClient = DefaultOembedClient(configuration)

public class DefaultOembedClient(
  private val configuration: ClientConfiguration = defaultClientConfiguration,
) : OembedClient {
  override suspend fun getOembed(
    url: String,
    maxheight: Long?,
    maxwidth: Long?,
  ): OembedClient.GetOembedResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.`get`("api/oembed") {
        url {
          parameters.append("url", url)
          if (maxheight != null) {
            parameters.append("maxheight", maxheight.toString())
          }
          if (maxwidth != null) {
            parameters.append("maxwidth", maxwidth.toString())
          }
        }
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> OembedClient.GetOembedResponseSuccess(response.body<OEmbedResponse>(), response.headers)
        401, 404, 429, 503 -> OembedClient.GetOembedResponseFailure401(response.body<Error>(), response.headers)
        410 -> OembedClient.GetOembedResponseFailure410(response.headers)
        422 -> OembedClient.GetOembedResponseFailure(response.body<ValidationError>(), response.headers)
        else -> OembedClient.GetOembedResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return OembedClient.GetOembedResponseUnknownFailure(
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
