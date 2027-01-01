package subtype.selection.api.client

import io.ktor.client.call.body
import io.ktor.client.request.`get`
import io.ktor.client.request.post
import io.ktor.client.request.put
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
import kotlin.Int
import kotlin.Long
import kotlin.String
import kotlin.Throwable
import kotlin.Unit
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.io.Buffer
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient
import subtype.selection.api.client.ClientConfiguration.Companion.defaultClientConfiguration
import subtype.selection.api.model.CreateFilterRequest
import subtype.selection.api.model.CreateStatusRequest
import subtype.selection.api.model.SetAttachmentsRequest
import subtype.selection.api.model.SetCellsRequest
import subtype.selection.api.model.SetLabelsRequest
import subtype.selection.api.model.Tool

public interface ShapeClient {
  public suspend fun createStatus(request: CreateStatusRequest): CreateStatusResponse

  public suspend fun createFilter(request: CreateFilterRequest): CreateFilterResponse

  public suspend fun setLabels(request: SetLabelsRequest): SetLabelsResponse

  public suspend fun setAttachments(request: SetAttachmentsRequest): SetAttachmentsResponse

  public suspend fun setCells(request: SetCellsRequest): SetCellsResponse

  public suspend fun getTool(): GetToolResponse

  public suspend fun setTool(request: Tool): SetToolResponse

  @Serializable
  public sealed class CreateStatusResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class CreateStatusResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : CreateStatusResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class CreateStatusResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : CreateStatusResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class CreateFilterResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class CreateFilterResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : CreateFilterResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class CreateFilterResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : CreateFilterResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class SetLabelsResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class SetLabelsResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : SetLabelsResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class SetLabelsResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : SetLabelsResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class SetAttachmentsResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class SetAttachmentsResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : SetAttachmentsResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class SetAttachmentsResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : SetAttachmentsResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class SetCellsResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class SetCellsResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : SetCellsResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class SetCellsResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : SetCellsResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class GetToolResponse : OperationResponse<Tool> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetToolResponseSuccess(
    override val body: Tool,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetToolResponse(),
      OperationResponseSuccess<Tool>

  @Serializable
  public data class GetToolResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : GetToolResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class SetToolResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class SetToolResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : SetToolResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class SetToolResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : SetToolResponse(),
      OperationResponseUnknownFailure
}

public fun ShapeClient(configuration: ClientConfiguration = defaultClientConfiguration): ShapeClient = DefaultShapeClient(configuration)

public class DefaultShapeClient(
  private val configuration: ClientConfiguration = defaultClientConfiguration,
) : ShapeClient {
  override suspend fun createStatus(request: CreateStatusRequest): ShapeClient.CreateStatusResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.post("statuses") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> ShapeClient.CreateStatusResponseSuccess(response.headers)
        else -> ShapeClient.CreateStatusResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ShapeClient.CreateStatusResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun createFilter(request: CreateFilterRequest): ShapeClient.CreateFilterResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.post("filters") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> ShapeClient.CreateFilterResponseSuccess(response.headers)
        else -> ShapeClient.CreateFilterResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ShapeClient.CreateFilterResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun setLabels(request: SetLabelsRequest): ShapeClient.SetLabelsResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.put("labels") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> ShapeClient.SetLabelsResponseSuccess(response.headers)
        else -> ShapeClient.SetLabelsResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ShapeClient.SetLabelsResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun setAttachments(request: SetAttachmentsRequest): ShapeClient.SetAttachmentsResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.put("attachments") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> ShapeClient.SetAttachmentsResponseSuccess(response.headers)
        else -> ShapeClient.SetAttachmentsResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ShapeClient.SetAttachmentsResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun setCells(request: SetCellsRequest): ShapeClient.SetCellsResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.put("cells") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> ShapeClient.SetCellsResponseSuccess(response.headers)
        else -> ShapeClient.SetCellsResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ShapeClient.SetCellsResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun getTool(): ShapeClient.GetToolResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.`get`("tool") {
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> ShapeClient.GetToolResponseSuccess(response.body<Tool>(), response.headers)
        else -> ShapeClient.GetToolResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ShapeClient.GetToolResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun setTool(request: Tool): ShapeClient.SetToolResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.put("tool") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      receivedResponse = response
      return when (response.status.value) {
        204 -> ShapeClient.SetToolResponseSuccess(response.headers)
        else -> ShapeClient.SetToolResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ShapeClient.SetToolResponseUnknownFailure(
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
