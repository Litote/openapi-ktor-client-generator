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
import kotlin.Boolean
import kotlin.Exception
import kotlin.Int
import kotlin.Long
import kotlin.String
import kotlin.Throwable
import kotlin.Unit
import kotlin.collections.List
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.io.Buffer
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient
import mastodon.api.client.ClientConfiguration.Companion.defaultClientConfiguration
import mastodon.api.model.Account
import mastodon.api.model.Error
import mastodon.api.model.ValidationError

public interface DirectoryClient {
  /**
   * View profile directory
   */
  public suspend fun getDirectory(
    limit: Long? = 40,
    local: Boolean? = null,
    offset: Long? = null,
    order: String? = null,
  ): GetDirectoryResponse

  @Serializable
  public sealed class GetDirectoryResponse : OperationResponse<List<Account>> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetDirectoryResponseSuccess(
    override val body: List<Account>,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetDirectoryResponse(),
      OperationResponseSuccess<List<Account>> {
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
  public data class GetDirectoryResponseFailure401(
    override val body: Error,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetDirectoryResponse(),
      OperationResponseFailure<Error>

  @Serializable
  public data class GetDirectoryResponseFailure410(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetDirectoryResponse(),
      OperationResponseFailure<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class GetDirectoryResponseFailure(
    override val body: ValidationError,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetDirectoryResponse(),
      OperationResponseFailure<ValidationError>

  @Serializable
  public data class GetDirectoryResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : GetDirectoryResponse(),
      OperationResponseUnknownFailure
}

public fun DirectoryClient(configuration: ClientConfiguration = defaultClientConfiguration): DirectoryClient = DefaultDirectoryClient(configuration)

public class DefaultDirectoryClient(
  private val configuration: ClientConfiguration = defaultClientConfiguration,
) : DirectoryClient {
  override suspend fun getDirectory(
    limit: Long?,
    local: Boolean?,
    offset: Long?,
    order: String?,
  ): DirectoryClient.GetDirectoryResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.`get`("api/v1/directory") {
        url {
          if (limit != null) {
            parameters.append("limit", limit.toString())
          }
          if (local != null) {
            parameters.append("local", local.toString())
          }
          if (offset != null) {
            parameters.append("offset", offset.toString())
          }
          if (order != null) {
            parameters.append("order", order)
          }
        }
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> DirectoryClient.GetDirectoryResponseSuccess(response.body<List<Account>>(), response.headers)
        401, 404, 429, 503 -> DirectoryClient.GetDirectoryResponseFailure401(response.body<Error>(), response.headers)
        410 -> DirectoryClient.GetDirectoryResponseFailure410(response.headers)
        422 -> DirectoryClient.GetDirectoryResponseFailure(response.body<ValidationError>(), response.headers)
        else -> DirectoryClient.GetDirectoryResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return DirectoryClient.GetDirectoryResponseUnknownFailure(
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
