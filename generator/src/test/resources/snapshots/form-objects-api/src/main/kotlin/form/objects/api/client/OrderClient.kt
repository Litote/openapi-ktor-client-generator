package form.objects.api.client

import form.objects.api.client.ClientConfiguration.Companion.defaultClientConfiguration
import form.objects.api.model.Address
import form.objects.api.model.Level
import form.objects.api.model.Line
import io.ktor.client.request.`get`
import io.ktor.client.request.forms.FormBuilder
import io.ktor.client.request.forms.FormDataContent
import io.ktor.client.request.forms.MultiPartFormDataContent
import io.ktor.client.request.forms.formData
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsChannel
import io.ktor.http.Headers
import io.ktor.http.HttpHeaders
import io.ktor.http.Parameters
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

public interface OrderClient {
  public suspend fun listOrders(
    expand: List<String>? = null,
    levels: List<Level>,
    filter: Filter? = null,
  ): ListOrdersResponse

  public suspend fun createOrder(form: CreateOrderForm): CreateOrderResponse

  public suspend fun createDeepOrder(form: CreateDeepOrderForm): CreateDeepOrderResponse

  public suspend fun createStyledOrder(form: CreateStyledOrderForm): CreateStyledOrderResponse

  public suspend fun uploadOrder(form: UploadOrderForm): UploadOrderResponse

  @Serializable
  public data class Filter(
    public val ids: List<String>? = null,
    public val lines: List<Line>? = null,
  )

  @Serializable
  public sealed class ListOrdersResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class ListOrdersResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : ListOrdersResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class ListOrdersResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : ListOrdersResponse(),
      OperationResponseUnknownFailure

  public data class CreateOrderForm(
    public val title: String,
    public val address: Address,
    public val owner: JsonElement? = null,
    public val lines: List<Line>? = null,
    public val metadata: Map<String, String>? = null,
    public val amount: JsonElement? = null,
    public val tags: List<String>? = null,
    public val levels: List<Level>? = null,
  )

  @Serializable
  public sealed class CreateOrderResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class CreateOrderResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : CreateOrderResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class CreateOrderResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : CreateOrderResponse(),
      OperationResponseUnknownFailure

  public data class CreateDeepOrderForm(
    public val title: String? = null,
    public val address: Address,
    public val owner: JsonElement? = null,
    public val lines: List<Line>? = null,
    public val metadata: Map<String, String>? = null,
    public val amount: JsonElement? = null,
    public val tags: List<String>,
    public val levels: List<Level>? = null,
  )

  @Serializable
  public sealed class CreateDeepOrderResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class CreateDeepOrderResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : CreateDeepOrderResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class CreateDeepOrderResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : CreateDeepOrderResponse(),
      OperationResponseUnknownFailure

  public data class CreateStyledOrderForm(
    public val exploded: Address? = null,
    public val joined: Address? = null,
    public val labels: Map<String, String>? = null,
    public val csv: List<String>? = null,
    public val spaces: List<Long>? = null,
    public val pipes: List<Level>? = null,
    public val undeclaredStyle: Address? = null,
  )

  @Serializable
  public sealed class CreateStyledOrderResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class CreateStyledOrderResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : CreateStyledOrderResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class CreateStyledOrderResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : CreateStyledOrderResponse(),
      OperationResponseUnknownFailure

  public data class UploadOrderForm(
    public val title: String,
    public val address: Address,
    public val owner: JsonElement? = null,
    public val lines: List<Line>? = null,
    public val metadata: Map<String, String>? = null,
    public val amount: JsonElement? = null,
    public val tags: List<String>? = null,
    public val levels: List<Level>? = null,
  )

  @Serializable
  public sealed class UploadOrderResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class UploadOrderResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : UploadOrderResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class UploadOrderResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : UploadOrderResponse(),
      OperationResponseUnknownFailure
}

public fun OrderClient(configuration: ClientConfiguration = defaultClientConfiguration): OrderClient = DefaultOrderClient(configuration)

public class DefaultOrderClient(
  private val configuration: ClientConfiguration = defaultClientConfiguration,
) : OrderClient {
  override suspend fun listOrders(
    expand: List<String>?,
    levels: List<Level>,
    filter: OrderClient.Filter?,
  ): OrderClient.ListOrdersResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.`get`("orders") {
        url {
          if (expand != null) {
            parameters.appendAll("expand[]", expand)
          }
          parameters.appendAll("levels[]", levels.map { it.serialName() })
          if (filter != null) {
            parameters.appendDeepObject("filter", configuration.json.encodeToJsonElement(filter))
          }
        }
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> OrderClient.ListOrdersResponseSuccess(response.headers)
        else -> OrderClient.ListOrdersResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return OrderClient.ListOrdersResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun createOrder(form: OrderClient.CreateOrderForm): OrderClient.CreateOrderResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.post("orders") {
        setBody(FormDataContent(Parameters.build {
        append("title", form.title)
        appendAll("address", configuration.json.encodeToJsonElement(form.address).toParameterValues())
        form.owner?.let { value ->
          appendAll("owner", configuration.json.encodeToJsonElement(value).toParameterValues())
        }
        form.lines?.let { value ->
          appendAll("lines", configuration.json.encodeToJsonElement(value).toParameterValues())
        }
        form.metadata?.let { value ->
          appendAll("metadata", configuration.json.encodeToJsonElement(value).toParameterValues())
        }
        form.amount?.let { value ->
          appendAll("amount", configuration.json.encodeToJsonElement(value).toParameterValues())
        }
        form.tags?.let { value ->
          value.forEach { item -> append("tags", item) }
        }
        form.levels?.let { value ->
          value.forEach { item -> append("levels", item.serialName()) }
        }
        }))
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> OrderClient.CreateOrderResponseSuccess(response.headers)
        else -> OrderClient.CreateOrderResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return OrderClient.CreateOrderResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun createDeepOrder(form: OrderClient.CreateDeepOrderForm): OrderClient.CreateDeepOrderResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.post("deep-orders") {
        setBody(FormDataContent(Parameters.build {
        form.title?.let { value ->
          append("title", value)
        }
        appendDeepObject("address", configuration.json.encodeToJsonElement(form.address))
        form.owner?.let { value ->
          appendDeepObject("owner", configuration.json.encodeToJsonElement(value))
        }
        form.lines?.let { value ->
          appendDeepObject("lines", configuration.json.encodeToJsonElement(value))
        }
        form.metadata?.let { value ->
          appendDeepObject("metadata", configuration.json.encodeToJsonElement(value))
        }
        form.amount?.let { value ->
          appendDeepObject("amount", configuration.json.encodeToJsonElement(value))
        }
        form.tags.forEach { item -> append("tags[]", item) }
        form.levels?.let { value ->
          value.forEach { item -> append("levels[]", item.serialName()) }
        }
        }))
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> OrderClient.CreateDeepOrderResponseSuccess(response.headers)
        else -> OrderClient.CreateDeepOrderResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return OrderClient.CreateDeepOrderResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun createStyledOrder(form: OrderClient.CreateStyledOrderForm): OrderClient.CreateStyledOrderResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.post("styled-orders") {
        setBody(FormDataContent(Parameters.build {
        form.exploded?.let { value ->
          appendExplodedObject(configuration.json.encodeToJsonElement(value).jsonObject)
        }
        form.joined?.let { value ->
          append("joined", configuration.json.encodeToJsonElement(value).jsonObject.toDelimitedString(","))
        }
        form.labels?.let { value ->
          appendExplodedObject(configuration.json.encodeToJsonElement(value).jsonObject)
        }
        form.csv?.let { value ->
          append("csv", value.joinToString(","))
        }
        form.spaces?.let { value ->
          append("spaces", value.joinToString(" ") { item -> item.toString() })
        }
        form.pipes?.let { value ->
          append("pipes", value.joinToString("|") { item -> item.serialName() })
        }
        form.undeclaredStyle?.let { value ->
          appendExplodedObject(configuration.json.encodeToJsonElement(value).jsonObject)
        }
        }))
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> OrderClient.CreateStyledOrderResponseSuccess(response.headers)
        else -> OrderClient.CreateStyledOrderResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return OrderClient.CreateStyledOrderResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun uploadOrder(form: OrderClient.UploadOrderForm): OrderClient.UploadOrderResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.post("multipart-orders") {
        setBody(MultiPartFormDataContent(formData {
        append("title", form.title)
        appendJson("address", configuration.json.encodeToJsonElement(form.address))
        form.owner?.let { value ->
          appendJson("owner", configuration.json.encodeToJsonElement(value))
        }
        form.lines?.let { value ->
          appendJson("lines", configuration.json.encodeToJsonElement(value))
        }
        form.metadata?.let { value ->
          appendJson("metadata", configuration.json.encodeToJsonElement(value))
        }
        form.amount?.let { value ->
          appendJson("amount", configuration.json.encodeToJsonElement(value))
        }
        form.tags?.let { value ->
          value.forEach { item -> append("tags", item) }
        }
        form.levels?.let { value ->
          value.forEach { item -> append("levels", item.serialName()) }
        }
        }))
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> OrderClient.UploadOrderResponseSuccess(response.headers)
        else -> OrderClient.UploadOrderResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return OrderClient.UploadOrderResponseUnknownFailure(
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

  private fun FormBuilder.appendJson(name: String, `value`: JsonElement) {
    when (value) {
      is JsonNull -> Unit
      is JsonPrimitive -> append(name, value.content)
      is JsonArray -> value.forEach { appendJson(name, it) }
      is JsonObject -> append(name, value.toString(), Headers.build { append(HttpHeaders.ContentType, "application/json") })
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
