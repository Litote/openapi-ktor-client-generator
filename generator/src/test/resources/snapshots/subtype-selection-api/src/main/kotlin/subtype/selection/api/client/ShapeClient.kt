package subtype.selection.api.client

import io.ktor.client.request.post
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.Headers
import io.ktor.http.contentType
import kotlin.Int
import kotlin.Unit
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient
import subtype.selection.api.client.ClientConfiguration.Companion.defaultClientConfiguration
import subtype.selection.api.model.CreateFilterRequest
import subtype.selection.api.model.CreateStatusRequest
import subtype.selection.api.model.SetAttachmentsRequest
import subtype.selection.api.model.SetCellsRequest
import subtype.selection.api.model.SetLabelsRequest

public interface ShapeClient {
  public suspend fun createStatus(request: CreateStatusRequest): CreateStatusResponse

  public suspend fun createFilter(request: CreateFilterRequest): CreateFilterResponse

  public suspend fun setLabels(request: SetLabelsRequest): SetLabelsResponse

  public suspend fun setAttachments(request: SetAttachmentsRequest): SetAttachmentsResponse

  public suspend fun setCells(request: SetCellsRequest): SetCellsResponse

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
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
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
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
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
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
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
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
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
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : SetCellsResponse(),
      OperationResponseUnknownFailure
}

public fun ShapeClient(configuration: ClientConfiguration = defaultClientConfiguration): ShapeClient = DefaultShapeClient(configuration)

public class DefaultShapeClient(
  private val configuration: ClientConfiguration = defaultClientConfiguration,
) : ShapeClient {
  override suspend fun createStatus(request: CreateStatusRequest): ShapeClient.CreateStatusResponse {
    try {
      val response = configuration.client.post("statuses") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      return when (response.status.value) {
        200 -> ShapeClient.CreateStatusResponseSuccess(response.headers)
        else -> ShapeClient.CreateStatusResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ShapeClient.CreateStatusResponseUnknownFailure(500)
    }
  }

  override suspend fun createFilter(request: CreateFilterRequest): ShapeClient.CreateFilterResponse {
    try {
      val response = configuration.client.post("filters") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      return when (response.status.value) {
        200 -> ShapeClient.CreateFilterResponseSuccess(response.headers)
        else -> ShapeClient.CreateFilterResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ShapeClient.CreateFilterResponseUnknownFailure(500)
    }
  }

  override suspend fun setLabels(request: SetLabelsRequest): ShapeClient.SetLabelsResponse {
    try {
      val response = configuration.client.put("labels") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      return when (response.status.value) {
        200 -> ShapeClient.SetLabelsResponseSuccess(response.headers)
        else -> ShapeClient.SetLabelsResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ShapeClient.SetLabelsResponseUnknownFailure(500)
    }
  }

  override suspend fun setAttachments(request: SetAttachmentsRequest): ShapeClient.SetAttachmentsResponse {
    try {
      val response = configuration.client.put("attachments") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      return when (response.status.value) {
        200 -> ShapeClient.SetAttachmentsResponseSuccess(response.headers)
        else -> ShapeClient.SetAttachmentsResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ShapeClient.SetAttachmentsResponseUnknownFailure(500)
    }
  }

  override suspend fun setCells(request: SetCellsRequest): ShapeClient.SetCellsResponse {
    try {
      val response = configuration.client.put("cells") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      return when (response.status.value) {
        200 -> ShapeClient.SetCellsResponseSuccess(response.headers)
        else -> ShapeClient.SetCellsResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ShapeClient.SetCellsResponseUnknownFailure(500)
    }
  }
}
