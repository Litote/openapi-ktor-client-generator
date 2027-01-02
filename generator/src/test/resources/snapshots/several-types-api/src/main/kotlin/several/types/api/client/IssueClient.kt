package several.types.api.client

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
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.io.Buffer
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.encodeToJsonElement
import several.types.api.client.ClientConfiguration.Companion.defaultClientConfiguration
import several.types.api.model.Issue

public interface IssueClient {
  public suspend fun listIssues(milestone: JsonElement? = null, labels: JsonElement? = null): ListIssuesResponse

  public suspend fun createIssue(request: Issue): CreateIssueResponse

  @Serializable
  public sealed class ListIssuesResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class ListIssuesResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : ListIssuesResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class ListIssuesResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : ListIssuesResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class CreateIssueResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class CreateIssueResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : CreateIssueResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class CreateIssueResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : CreateIssueResponse(),
      OperationResponseUnknownFailure
}

public fun IssueClient(configuration: ClientConfiguration = defaultClientConfiguration): IssueClient = DefaultIssueClient(configuration)

public class DefaultIssueClient(
  private val configuration: ClientConfiguration = defaultClientConfiguration,
) : IssueClient {
  override suspend fun listIssues(milestone: JsonElement?, labels: JsonElement?): IssueClient.ListIssuesResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.`get`("issues") {
        url {
          if (milestone != null) {
            parameters.appendAll("milestone", configuration.json.encodeToJsonElement(milestone).toParameterValues())
          }
          if (labels != null) {
            parameters.appendAll("labels", configuration.json.encodeToJsonElement(labels).toParameterValues())
          }
        }
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> IssueClient.ListIssuesResponseSuccess(response.headers)
        else -> IssueClient.ListIssuesResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return IssueClient.ListIssuesResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun createIssue(request: Issue): IssueClient.CreateIssueResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.post("issues") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> IssueClient.CreateIssueResponseSuccess(response.headers)
        else -> IssueClient.CreateIssueResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return IssueClient.CreateIssueResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  private fun JsonElement.toParameterValues(): List<String> = when (this) {
    is JsonNull -> emptyList()
    is JsonPrimitive -> listOf(content)
    is JsonArray -> flatMap { it.toParameterValues() }
    is JsonObject -> listOf(toString())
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
