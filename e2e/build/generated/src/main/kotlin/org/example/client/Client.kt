package org.example.client

import io.ktor.client.call.body
import io.ktor.client.request.`get`
import io.ktor.client.request.cookie
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsChannel
import io.ktor.http.Headers
import io.ktor.http.ParametersBuilder
import io.ktor.http.charset
import io.ktor.utils.io.charsets.Charsets
import io.ktor.utils.io.core.readText
import io.ktor.utils.io.readAvailable
import kotlin.Exception
import kotlin.Int
import kotlin.Long
import kotlin.String
import kotlin.Throwable
import kotlin.collections.List
import kotlin.coroutines.cancellation.CancellationException
import kotlin.uuid.Uuid
import kotlinx.datetime.LocalDate
import kotlinx.io.Buffer
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient
import kotlinx.serialization.builtins.serializer
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.encodeToJsonElement
import kotlinx.serialization.json.jsonObject
import org.example.client.ClientConfiguration.Companion.defaultClientConfiguration
import org.example.model.TestRange
import org.example.model.TestStatusEnum
import org.example.model.TestStatusResponse
import io.ktor.client.request.`header` as setHeader

public interface Client {
  /**
   * Get test status
   */
  public suspend fun getTestStatus(
    runId: Uuid? = null,
    day: LocalDate? = LocalDate.parse("2024-01-31"),
    runIds: List<Uuid>? = null,
    statuses: List<Statuses>? = null,
    filter: Filter? = null,
    range: TestRange? = null,
    compactRange: TestRange? = null,
    states: List<TestStatusEnum>? = null,
    xTraceIds: List<String>? = null,
    session: String,
  ): GetTestStatusResponse

  @Serializable
  public enum class Statuses {
    @SerialName("PENDING")
    PENDING,
    @SerialName("RUNNING")
    RUNNING,
    ;

    public fun serialName(): String = Statuses.serializer().descriptor.getElementName(this.ordinal)
  }

  @Serializable
  public data class Filter(
    public val minId: Long? = null,
    public val name: String? = null,
  )

  @Serializable
  public sealed class GetTestStatusResponse : OperationResponse<TestStatusResponse> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetTestStatusResponseSuccess(
    override val body: TestStatusResponse,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetTestStatusResponse(),
      OperationResponseSuccess<TestStatusResponse>

  @Serializable
  public data class GetTestStatusResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : GetTestStatusResponse(),
      OperationResponseUnknownFailure
}

public fun Client(configuration: ClientConfiguration = defaultClientConfiguration): Client = DefaultClient(configuration)

public class DefaultClient(
  private val configuration: ClientConfiguration = defaultClientConfiguration,
) : Client {
  override suspend fun getTestStatus(
    runId: Uuid?,
    day: LocalDate?,
    runIds: List<Uuid>?,
    statuses: List<Client.Statuses>?,
    filter: Client.Filter?,
    range: TestRange?,
    compactRange: TestRange?,
    states: List<TestStatusEnum>?,
    xTraceIds: List<String>?,
    session: String,
  ): Client.GetTestStatusResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.`get`("test-status") {
        if (xTraceIds != null) {
          setHeader("X-Trace-Ids", xTraceIds.joinToString(","))
        }
        cookie("session", session)
        url {
          if (runId != null) {
            parameters.append("runId", runId.toString())
          }
          if (day != null) {
            parameters.append("day", day.toString())
          }
          if (runIds != null) {
            parameters.appendAll("runIds", runIds.map { value -> value.toString() })
          }
          if (statuses != null) {
            parameters.append("statuses", statuses.joinToString("|") { it.serialName() })
          }
          if (filter != null) {
            parameters.appendDeepObject("filter", configuration.json.encodeToJsonElement(filter))
          }
          if (range != null) {
            parameters.appendExplodedObject(configuration.json.encodeToJsonElement(range).jsonObject)
          }
          if (compactRange != null) {
            parameters.append("compactRange", configuration.json.encodeToJsonElement(compactRange).jsonObject.toDelimitedString(","))
          }
          if (states != null) {
            parameters.appendAll("states", states.map { it.serialName() })
          }
        }
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> Client.GetTestStatusResponseSuccess(response.body<TestStatusResponse>(), response.headers)
        else -> Client.GetTestStatusResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return Client.GetTestStatusResponseUnknownFailure(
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
