package parameter.styles.api.client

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
import kotlin.Double
import kotlin.Exception
import kotlin.Int
import kotlin.Long
import kotlin.String
import kotlin.Throwable
import kotlin.collections.List
import kotlin.coroutines.cancellation.CancellationException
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
import parameter.styles.api.client.ClientConfiguration.Companion.defaultClientConfiguration
import parameter.styles.api.model.Level
import parameter.styles.api.model.Pagination
import parameter.styles.api.model.Range
import io.ktor.client.request.`header` as setHeader

public interface ItemsClient {
  public suspend fun listItems(
    ids: List<String>? = null,
    tagsCsv: List<String>? = null,
    tagsSpace: List<Long>? = null,
    tagsPipe: List<String>? = null,
    statuses: List<Statuses>? = null,
    filter: Filter? = null,
    range: Range? = null,
    page: Pagination? = null,
    level: Level? = null,
    levels: List<Level>? = null,
    invalidMatrix: String? = null,
    invalidDeep: Long? = null,
    xRequestIds: List<String>? = null,
    xMode: XMode? = null,
    xLevel: Level? = null,
    xFreeForm: JsonElement? = null,
    session: String,
    prefs: List<String>? = null,
  ): ListItemsResponse

  @Serializable
  public enum class Statuses {
    @SerialName("open")
    OPEN,
    @SerialName("closed")
    CLOSED,
    ;

    public fun serialName(): String = Statuses.serializer().descriptor.getElementName(this.ordinal)
  }

  @Serializable
  public data class Filter(
    public val minPrice: Double? = null,
    public val name: String? = null,
  )

  @Serializable
  public enum class XMode {
    @SerialName("fast")
    FAST,
    @SerialName("slow")
    SLOW,
    ;

    public fun serialName(): String = XMode.serializer().descriptor.getElementName(this.ordinal)
  }

  @Serializable
  public sealed class ListItemsResponse : OperationResponse<List<String>> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class ListItemsResponseSuccess(
    override val body: List<String>,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : ListItemsResponse(),
      OperationResponseSuccess<List<String>>

  @Serializable
  public data class ListItemsResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : ListItemsResponse(),
      OperationResponseUnknownFailure
}

public fun ItemsClient(configuration: ClientConfiguration = defaultClientConfiguration): ItemsClient = DefaultItemsClient(configuration)

public class DefaultItemsClient(
  private val configuration: ClientConfiguration = defaultClientConfiguration,
) : ItemsClient {
  override suspend fun listItems(
    ids: List<String>?,
    tagsCsv: List<String>?,
    tagsSpace: List<Long>?,
    tagsPipe: List<String>?,
    statuses: List<ItemsClient.Statuses>?,
    filter: ItemsClient.Filter?,
    range: Range?,
    page: Pagination?,
    level: Level?,
    levels: List<Level>?,
    invalidMatrix: String?,
    invalidDeep: Long?,
    xRequestIds: List<String>?,
    xMode: ItemsClient.XMode?,
    xLevel: Level?,
    xFreeForm: JsonElement?,
    session: String,
    prefs: List<String>?,
  ): ItemsClient.ListItemsResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.`get`("items") {
        if (xRequestIds != null) {
          setHeader("X-Request-Ids", xRequestIds.joinToString(","))
        }
        if (xMode != null) {
          setHeader("X-Mode", xMode.serialName())
        }
        if (xLevel != null) {
          setHeader("X-Level", xLevel.serialName())
        }
        if (xFreeForm != null) {
          setHeader("X-Free-Form", configuration.json.encodeToJsonElement(xFreeForm).toParameterValues().joinToString(","))
        }
        cookie("session", session)
        if (prefs != null) {
          cookie("prefs", prefs.joinToString(","))
        }
        url {
          if (ids != null) {
            parameters.appendAll("ids", ids)
          }
          if (tagsCsv != null) {
            parameters.append("tagsCsv", tagsCsv.joinToString(","))
          }
          if (tagsSpace != null) {
            parameters.append("tagsSpace", tagsSpace.joinToString(" "))
          }
          if (tagsPipe != null) {
            parameters.append("tagsPipe", tagsPipe.joinToString("|"))
          }
          if (statuses != null) {
            parameters.appendAll("statuses", statuses.map { it.serialName() })
          }
          if (filter != null) {
            parameters.appendDeepObject("filter", configuration.json.encodeToJsonElement(filter))
          }
          if (range != null) {
            parameters.append("range", configuration.json.encodeToJsonElement(range).jsonObject.toDelimitedString(","))
          }
          if (page != null) {
            parameters.appendExplodedObject(configuration.json.encodeToJsonElement(page).jsonObject)
          }
          if (level != null) {
            parameters.append("level", level.serialName())
          }
          if (levels != null) {
            parameters.appendAll("levels", levels.map { it.serialName() })
          }
          if (invalidMatrix != null) {
            parameters.append("invalidMatrix", invalidMatrix)
          }
          if (invalidDeep != null) {
            parameters.append("invalidDeep", invalidDeep.toString())
          }
        }
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> ItemsClient.ListItemsResponseSuccess(response.body<List<String>>(), response.headers)
        else -> ItemsClient.ListItemsResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ItemsClient.ListItemsResponseUnknownFailure(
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
