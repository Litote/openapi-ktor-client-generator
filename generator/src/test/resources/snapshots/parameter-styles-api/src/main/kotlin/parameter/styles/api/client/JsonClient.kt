package parameter.styles.api.client

import io.ktor.client.request.`get`
import io.ktor.client.request.cookie
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsChannel
import io.ktor.http.Headers
import io.ktor.http.charset
import io.ktor.http.encodeURLPathPart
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
import kotlin.collections.Map
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.io.Buffer
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient
import kotlinx.serialization.builtins.serializer
import kotlinx.serialization.json.JsonElement
import parameter.styles.api.client.ClientConfiguration.Companion.defaultClientConfiguration
import parameter.styles.api.model.JsonFilter
import parameter.styles.api.model.JsonOrder
import io.ktor.client.request.`header` as setHeader

public interface JsonClient {
  public suspend fun findJson(
    key: JsonFilter,
    filter: JsonFilter,
    metadata: Map<String, JsonElement>? = null,
    inlineFilter: InlineFilter? = null,
    names: List<String>? = null,
    order: JsonOrder? = null,
    state: State? = null,
    text: String? = null,
    count: Long? = null,
    jsonPage: Long? = ClientConfiguration.PARAMETER_JSONPAGE_DEFAULT_VALUE,
    xFilter: List<Long>? = null,
    session: Map<String, Long>? = null,
  ): FindJsonResponse

  @Serializable
  public data class InlineFilter(
    public val active: Boolean? = null,
  )

  @Serializable
  public enum class State {
    @SerialName("on")
    ON,
    @SerialName("off")
    OFF,
    ;

    public fun serialName(): String = State.serializer().descriptor.getElementName(this.ordinal)
  }

  @Serializable
  public sealed class FindJsonResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class FindJsonResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : FindJsonResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class FindJsonResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : FindJsonResponse(),
      OperationResponseUnknownFailure
}

public fun JsonClient(configuration: ClientConfiguration = defaultClientConfiguration): JsonClient = DefaultJsonClient(configuration)

public class DefaultJsonClient(
  private val configuration: ClientConfiguration = defaultClientConfiguration,
) : JsonClient {
  override suspend fun findJson(
    key: JsonFilter,
    filter: JsonFilter,
    metadata: Map<String, JsonElement>?,
    inlineFilter: JsonClient.InlineFilter?,
    names: List<String>?,
    order: JsonOrder?,
    state: JsonClient.State?,
    text: String?,
    count: Long?,
    jsonPage: Long?,
    xFilter: List<Long>?,
    session: Map<String, Long>?,
  ): JsonClient.FindJsonResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.`get`("json/{key}".replace("/{key}", "/" + configuration.json.encodeToString(key).encodeURLPathPart())) {
        if (xFilter != null) {
          setHeader("X-Filter", configuration.json.encodeToString(xFilter))
        }
        if (session != null) {
          cookie("session", configuration.json.encodeToString(session))
        }
        url {
          parameters.append("filter", configuration.json.encodeToString(filter))
          if (metadata != null) {
            parameters.append("metadata", configuration.json.encodeToString(metadata))
          }
          if (inlineFilter != null) {
            parameters.append("inlineFilter", configuration.json.encodeToString(inlineFilter))
          }
          if (names != null) {
            parameters.append("names", configuration.json.encodeToString(names))
          }
          if (order != null) {
            parameters.append("order", configuration.json.encodeToString(order))
          }
          if (state != null) {
            parameters.append("state", configuration.json.encodeToString(state))
          }
          if (text != null) {
            parameters.append("text", configuration.json.encodeToString(text))
          }
          if (count != null) {
            parameters.append("count", configuration.json.encodeToString(count))
          }
          if (jsonPage != null) {
            parameters.append("jsonPage", configuration.json.encodeToString(jsonPage))
          }
        }
      }
      receivedResponse = response
      return when (response.status.value) {
        204 -> JsonClient.FindJsonResponseSuccess(response.headers)
        else -> JsonClient.FindJsonResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return JsonClient.FindJsonResponseUnknownFailure(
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
