package simple.api.client

import io.ktor.client.call.body
import io.ktor.client.request.post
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
import kotlin.Exception
import kotlin.Int
import kotlin.Long
import kotlin.String
import kotlin.Throwable
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.io.Buffer
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient
import simple.api.client.ClientConfiguration.Companion.defaultClientConfiguration
import simple.api.model.TestRequest
import simple.api.model.TestResponse

public interface Client {
  /**
   * Create a test
   */
  public suspend fun postTestWithTestId(
    request: TestRequest,
    testId: String,
    skip: Int? = null,
  ): PostTestWithTestIdResponse

  @Serializable
  public sealed class PostTestWithTestIdResponse : OperationResponse<TestResponse> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class PostTestWithTestIdResponseSuccess(
    override val body: TestResponse,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : PostTestWithTestIdResponse(),
      OperationResponseSuccess<TestResponse>

  @Serializable
  public data class PostTestWithTestIdResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : PostTestWithTestIdResponse(),
      OperationResponseUnknownFailure
}

public fun Client(configuration: ClientConfiguration = defaultClientConfiguration): Client = DefaultClient(configuration)

public class DefaultClient(
  private val configuration: ClientConfiguration = defaultClientConfiguration,
) : Client {
  override suspend fun postTestWithTestId(
    request: TestRequest,
    testId: String,
    skip: Int?,
  ): Client.PostTestWithTestIdResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.post("test/{testId}".replace("/{testId}", "/${testId.encodeURLPathPart()}")) {
        url {
          if (skip != null) {
            parameters.append("skip", skip.toString())
          }
        }
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      receivedResponse = response
      return when (response.status.value) {
        201 -> Client.PostTestWithTestIdResponseSuccess(response.body<TestResponse>(), response.headers)
        else -> Client.PostTestWithTestIdResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return Client.PostTestWithTestIdResponseUnknownFailure(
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
