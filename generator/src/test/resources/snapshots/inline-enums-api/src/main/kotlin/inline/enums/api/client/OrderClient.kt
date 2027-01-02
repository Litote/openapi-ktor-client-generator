package `inline`.enums.api.client

import `inline`.enums.api.client.ClientConfiguration.Companion.defaultClientConfiguration
import `inline`.enums.api.model.Color
import `inline`.enums.api.model.Order
import io.ktor.client.call.body
import io.ktor.client.request.`get`
import io.ktor.client.request.forms.FormDataContent
import io.ktor.client.request.forms.MultiPartFormDataContent
import io.ktor.client.request.forms.formData
import io.ktor.client.request.post
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsChannel
import io.ktor.http.ContentType
import io.ktor.http.Headers
import io.ktor.http.HttpHeaders
import io.ktor.http.Parameters
import io.ktor.http.charset
import io.ktor.http.contentType
import io.ktor.utils.io.charsets.Charsets
import io.ktor.utils.io.core.readText
import io.ktor.utils.io.readAvailable
import kotlin.ByteArray
import kotlin.Exception
import kotlin.Int
import kotlin.Long
import kotlin.String
import kotlin.Throwable
import kotlin.Unit
import kotlin.collections.List
import kotlin.collections.Map
import kotlin.collections.Set
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.io.Buffer
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient
import kotlinx.serialization.builtins.serializer

public interface OrderClient {
  public suspend fun listOrders(bucket: Bucket? = Bucket.`1D`, orderBy: OrderBy? = OrderBy.MINUS_DATE): ListOrdersResponse

  public suspend fun placeOrder(form: PlaceOrderForm): PlaceOrderResponse

  public suspend fun importOrders(form: ImportOrdersForm): ImportOrdersResponse

  public suspend fun setState(request: SetStateRequest): SetStateResponse

  public suspend fun getLabels(): GetLabelsResponse

  @Serializable
  public enum class Bucket {
    @SerialName("1d")
    `1D`,
    @SerialName("1w")
    `1W`,
    ;

    public fun serialName(): String = Bucket.serializer().descriptor.getElementName(this.ordinal)
  }

  @Serializable
  public enum class OrderBy {
    @SerialName("date")
    DATE,
    @SerialName("-date")
    MINUS_DATE,
    ;

    public fun serialName(): String = OrderBy.serializer().descriptor.getElementName(this.ordinal)
  }

  @Serializable
  public sealed class ListOrdersResponse : OperationResponse<List<Order>> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class ListOrdersResponseSuccess(
    override val body: List<Order>,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : ListOrdersResponse(),
      OperationResponseSuccess<List<Order>>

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

  public data class PlaceOrderForm(
    public val status: PlaceOrderFormStatus,
    public val previousStatus: PlaceOrderFormPreviousStatus? = null,
    public val channels: List<PlaceOrderFormChannels>? = null,
    public val color: Color? = null,
    public val tags: List<String>? = null,
    public val ids: Set<Long>? = null,
  )

  @Serializable
  public enum class PlaceOrderFormStatus {
    @SerialName("in-progress")
    IN_PROGRESS,
    @SerialName("done")
    DONE,
    ;

    public fun serialName(): String = PlaceOrderFormStatus.serializer().descriptor.getElementName(this.ordinal)
  }

  @Serializable
  public enum class PlaceOrderFormPreviousStatus {
    @SerialName("in-progress")
    IN_PROGRESS,
    @SerialName("done")
    DONE,
    @SerialName("")
    EMPTY,
    ;

    public fun serialName(): String = PlaceOrderFormPreviousStatus.serializer().descriptor.getElementName(this.ordinal)
  }

  @Serializable
  public enum class PlaceOrderFormChannels {
    @SerialName("e-mail")
    E_MAIL,
    @SerialName("sms")
    SMS,
    ;

    public fun serialName(): String = PlaceOrderFormChannels.serializer().descriptor.getElementName(this.ordinal)
  }

  @Serializable
  public sealed class PlaceOrderResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class PlaceOrderResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : PlaceOrderResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class PlaceOrderResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : PlaceOrderResponse(),
      OperationResponseUnknownFailure

  public data class ImportOrdersForm(
    public val upload: ImportOrdersFormFile,
    public val `file`: ImportOrdersFormFileEnum,
    public val formats: List<ImportOrdersFormFormats>,
    public val color: Color? = null,
    public val tags: List<String>? = null,
    public val ids: List<Long>? = null,
  )

  public data class ImportOrdersFormFile(
    public val bytes: ByteArray,
    public val contentType: ContentType,
    public val filename: String = "upload",
  )

  @Serializable
  public enum class ImportOrdersFormFileEnum {
    @SerialName("csv")
    CSV,
    @SerialName("json-lines")
    JSON_LINES,
    ;

    public fun serialName(): String = ImportOrdersFormFileEnum.serializer().descriptor.getElementName(this.ordinal)
  }

  @Serializable
  public enum class ImportOrdersFormFormats {
    @SerialName("a-b")
    A_B,
    @SerialName("c")
    C,
    ;

    public fun serialName(): String = ImportOrdersFormFormats.serializer().descriptor.getElementName(this.ordinal)
  }

  @Serializable
  public sealed class ImportOrdersResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class ImportOrdersResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : ImportOrdersResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class ImportOrdersResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : ImportOrdersResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public enum class SetStateRequest {
    @SerialName("on")
    ON,
    @SerialName("off")
    OFF,
    ;

    public fun serialName(): String = SetStateRequest.serializer().descriptor.getElementName(this.ordinal)
  }

  @Serializable
  public enum class SetStateResponse200Body {
    @SerialName("on")
    ON,
    @SerialName("off")
    OFF,
    ;

    public fun serialName(): String = SetStateResponse200Body.serializer().descriptor.getElementName(this.ordinal)
  }

  @Serializable
  public enum class SetStateResponse409Body {
    @SerialName("busy")
    BUSY,
    @SerialName("locked")
    LOCKED,
    ;

    public fun serialName(): String = SetStateResponse409Body.serializer().descriptor.getElementName(this.ordinal)
  }

  @Serializable
  public sealed class SetStateResponse : OperationResponse<SetStateResponse200Body> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class SetStateResponseSuccess(
    override val body: SetStateResponse200Body,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : SetStateResponse(),
      OperationResponseSuccess<SetStateResponse200Body>

  @Serializable
  public data class SetStateResponseFailure(
    override val body: List<SetStateResponse409Body>,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : SetStateResponse(),
      OperationResponseFailure<List<SetStateResponse409Body>>

  @Serializable
  public data class SetStateResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : SetStateResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class GetLabelsResponse : OperationResponse<Map<String, String>> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetLabelsResponseSuccess(
    override val body: Map<String, String>,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetLabelsResponse(),
      OperationResponseSuccess<Map<String, String>>

  @Serializable
  public data class GetLabelsResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : GetLabelsResponse(),
      OperationResponseUnknownFailure
}

public fun OrderClient(configuration: ClientConfiguration = defaultClientConfiguration): OrderClient = DefaultOrderClient(configuration)

public class DefaultOrderClient(
  private val configuration: ClientConfiguration = defaultClientConfiguration,
) : OrderClient {
  override suspend fun listOrders(bucket: OrderClient.Bucket?, orderBy: OrderClient.OrderBy?): OrderClient.ListOrdersResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.`get`("orders") {
        url {
          if (bucket != null) {
            parameters.append("bucket", bucket.serialName())
          }
          if (orderBy != null) {
            parameters.append("order_by", orderBy.serialName())
          }
        }
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> OrderClient.ListOrdersResponseSuccess(response.body<List<Order>>(), response.headers)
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

  override suspend fun placeOrder(form: OrderClient.PlaceOrderForm): OrderClient.PlaceOrderResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.post("orders") {
        setBody(FormDataContent(Parameters.build {
        append("status", form.status.serialName())
        form.previousStatus?.let { value ->
          append("previous_status", value.serialName())
        }
        form.channels?.let { value ->
          value.forEach { item -> append("channels", item.serialName()) }
        }
        form.color?.let { value ->
          append("color", value.serialName())
        }
        form.tags?.let { value ->
          value.forEach { item -> append("tags", item) }
        }
        form.ids?.let { value ->
          value.forEach { item -> append("ids", item.toString()) }
        }
        }))
      }
      receivedResponse = response
      return when (response.status.value) {
        204 -> OrderClient.PlaceOrderResponseSuccess(response.headers)
        else -> OrderClient.PlaceOrderResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return OrderClient.PlaceOrderResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun importOrders(form: OrderClient.ImportOrdersForm): OrderClient.ImportOrdersResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.post("orders/import") {
        setBody(MultiPartFormDataContent(formData {
        append("upload", form.upload.bytes, Headers.build {
          append(HttpHeaders.ContentType, form.upload.contentType.toString())
          append(HttpHeaders.ContentDisposition, "form-data; name=\"upload\"; filename=\"" + form.upload.filename.replace("\\", "\\\\").replace("\"", "\\\"") + "\"")
        })
        append("file", form.file.serialName())
        form.formats.forEach { item -> append("formats", item.serialName()) }
        form.color?.let { value ->
          append("color", value.serialName())
        }
        form.tags?.let { value ->
          value.forEach { item -> append("tags", item) }
        }
        form.ids?.let { value ->
          value.forEach { item -> append("ids", item.toString()) }
        }
        }))
      }
      receivedResponse = response
      return when (response.status.value) {
        204 -> OrderClient.ImportOrdersResponseSuccess(response.headers)
        else -> OrderClient.ImportOrdersResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return OrderClient.ImportOrdersResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun setState(request: OrderClient.SetStateRequest): OrderClient.SetStateResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.put("orders/state") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> OrderClient.SetStateResponseSuccess(response.body<OrderClient.SetStateResponse200Body>(), response.headers)
        409 -> OrderClient.SetStateResponseFailure(response.body<List<OrderClient.SetStateResponse409Body>>(), response.headers)
        else -> OrderClient.SetStateResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return OrderClient.SetStateResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun getLabels(): OrderClient.GetLabelsResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.`get`("orders/labels") {
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> OrderClient.GetLabelsResponseSuccess(response.body<Map<String, String>>(), response.headers)
        else -> OrderClient.GetLabelsResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return OrderClient.GetLabelsResponseUnknownFailure(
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
