package several.types.api.client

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
import kotlin.coroutines.cancellation.CancellationException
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
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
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
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : CreateIssueResponse(),
      OperationResponseUnknownFailure
}

public fun IssueClient(configuration: ClientConfiguration = defaultClientConfiguration): IssueClient = DefaultIssueClient(configuration)

public class DefaultIssueClient(
  private val configuration: ClientConfiguration = defaultClientConfiguration,
) : IssueClient {
  override suspend fun listIssues(milestone: JsonElement?, labels: JsonElement?): IssueClient.ListIssuesResponse {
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
      return when (response.status.value) {
        200 -> IssueClient.ListIssuesResponseSuccess(response.headers)
        else -> IssueClient.ListIssuesResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return IssueClient.ListIssuesResponseUnknownFailure(500)
    }
  }

  override suspend fun createIssue(request: Issue): IssueClient.CreateIssueResponse {
    try {
      val response = configuration.client.post("issues") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      return when (response.status.value) {
        200 -> IssueClient.CreateIssueResponseSuccess(response.headers)
        else -> IssueClient.CreateIssueResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return IssueClient.CreateIssueResponseUnknownFailure(500)
    }
  }

  private fun JsonElement.toParameterValues(): List<String> = when (this) {
    is JsonNull -> emptyList()
    is JsonPrimitive -> listOf(content)
    is JsonArray -> flatMap { it.toParameterValues() }
    is JsonObject -> listOf(toString())
  }
}
