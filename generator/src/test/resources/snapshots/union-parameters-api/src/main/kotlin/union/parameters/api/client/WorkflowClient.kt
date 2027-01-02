package union.parameters.api.client

import io.ktor.client.request.`get`
import io.ktor.client.request.cookie
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsChannel
import io.ktor.http.Headers
import io.ktor.http.ParametersBuilder
import io.ktor.http.charset
import io.ktor.http.encodeURLPathPart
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
import kotlinx.serialization.json.jsonObject
import union.parameters.api.client.ClientConfiguration.Companion.defaultClientConfiguration
import union.parameters.api.model.Line
import io.ktor.client.request.`header` as setHeader

public interface WorkflowClient {
  public suspend fun getWorkflow(
    workflowId: JsonElement,
    cwes: JsonElement? = null,
    ids: JsonElement? = null,
    created: JsonElement? = null,
    mixed: List<JsonElement>? = null,
    lines: List<Line>? = null,
    xVersion: JsonElement? = null,
    xTags: JsonElement? = null,
    theme: JsonElement? = null,
  ): GetWorkflowResponse

  public suspend fun getMaps(
    point: Line,
    labels: Map<String, String>,
    metadata: Map<String, String>? = null,
    exploded: Map<String, String>? = null,
    joined: Map<String, Long>? = null,
    xLabels: Map<String, String>? = null,
  ): GetMapsResponse

  @Serializable
  public sealed class GetWorkflowResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetWorkflowResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetWorkflowResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class GetWorkflowResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : GetWorkflowResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class GetMapsResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetMapsResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetMapsResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class GetMapsResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : GetMapsResponse(),
      OperationResponseUnknownFailure
}

public fun WorkflowClient(configuration: ClientConfiguration = defaultClientConfiguration): WorkflowClient = DefaultWorkflowClient(configuration)

public class DefaultWorkflowClient(
  private val configuration: ClientConfiguration = defaultClientConfiguration,
) : WorkflowClient {
  override suspend fun getWorkflow(
    workflowId: JsonElement,
    cwes: JsonElement?,
    ids: JsonElement?,
    created: JsonElement?,
    mixed: List<JsonElement>?,
    lines: List<Line>?,
    xVersion: JsonElement?,
    xTags: JsonElement?,
    theme: JsonElement?,
  ): WorkflowClient.GetWorkflowResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.`get`("workflows/{workflow_id}".replace("/{workflow_id}", "/" + configuration.json.encodeToJsonElement(workflowId).toParameterValues().joinToString(",").encodeURLPathPart())) {
        if (xVersion != null) {
          setHeader("X-Version", configuration.json.encodeToJsonElement(xVersion).toParameterValues().joinToString(","))
        }
        if (xTags != null) {
          setHeader("X-Tags", configuration.json.encodeToJsonElement(xTags).toParameterValues().joinToString(","))
        }
        if (theme != null) {
          cookie("theme", configuration.json.encodeToJsonElement(theme).toParameterValues().joinToString(","))
        }
        url {
          if (cwes != null) {
            parameters.appendAll("cwes", configuration.json.encodeToJsonElement(cwes).toParameterValues())
          }
          if (ids != null) {
            parameters.append("ids", configuration.json.encodeToJsonElement(ids).toParameterValues().joinToString(","))
          }
          if (created != null) {
            parameters.appendDeepObject("created", configuration.json.encodeToJsonElement(created))
          }
          if (mixed != null) {
            parameters.appendAll("mixed", configuration.json.encodeToJsonElement(mixed).toParameterValues())
          }
          if (lines != null) {
            parameters.appendDeepObject("lines", configuration.json.encodeToJsonElement(lines))
          }
        }
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> WorkflowClient.GetWorkflowResponseSuccess(response.headers)
        else -> WorkflowClient.GetWorkflowResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return WorkflowClient.GetWorkflowResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun getMaps(
    point: Line,
    labels: Map<String, String>,
    metadata: Map<String, String>?,
    exploded: Map<String, String>?,
    joined: Map<String, Long>?,
    xLabels: Map<String, String>?,
  ): WorkflowClient.GetMapsResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.`get`("maps/{point}/{labels}".replace("/{point}", "/" + configuration.json.encodeToJsonElement(point).jsonObject.toDelimitedString(",").encodeURLPathPart()).replace("/{labels}", "/" + configuration.json.encodeToJsonElement(labels).jsonObject.toDelimitedString(",", "=").encodeURLPathPart())) {
        if (xLabels != null) {
          setHeader("X-Labels", configuration.json.encodeToJsonElement(xLabels).jsonObject.toDelimitedString(","))
        }
        url {
          if (metadata != null) {
            parameters.appendDeepObject("metadata", configuration.json.encodeToJsonElement(metadata))
          }
          if (exploded != null) {
            parameters.appendExplodedObject(configuration.json.encodeToJsonElement(exploded).jsonObject)
          }
          if (joined != null) {
            parameters.append("joined", configuration.json.encodeToJsonElement(joined).jsonObject.toDelimitedString(","))
          }
        }
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> WorkflowClient.GetMapsResponseSuccess(response.headers)
        else -> WorkflowClient.GetMapsResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return WorkflowClient.GetMapsResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  private fun ParametersBuilder.appendExplodedObject(`value`: JsonObject) {
    value.forEach { (key, element) -> appendAll(key, element.toParameterValues()) }
  }

  private fun ParametersBuilder.appendDeepObject(name: String, `value`: JsonElement) {
    when (value) {
      is JsonObject -> value.forEach { (key, element) -> appendDeepObject("$name[$key]", element) }
      is JsonArray -> value.forEachIndexed { index, item ->
        appendDeepObject(if (item is JsonPrimitive) "$name[]" else "$name[$index]", item)
      }
      else -> value.toParameterValues().forEach { append(name, it) }
    }
  }

  private fun JsonObject.toDelimitedString(separator: String, keyValueSeparator: String = separator): String = entries.filter { it.value !is JsonNull }.joinToString(separator) { (key, element) -> key + keyValueSeparator + element.toParameterValues().joinToString(",") }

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
