package shared.one.of.api.client

import io.ktor.client.call.body
import io.ktor.client.request.`get`
import io.ktor.http.Headers
import kotlin.Int
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient
import shared.one.of.api.client.ClientConfiguration.Companion.defaultClientConfiguration
import shared.one.of.api.model.GetErrorResponse
import shared.one.of.api.model.RoundShape
import shared.one.of.api.model.Shape

public interface ShapeClient {
  public suspend fun getShape(): GetShapeResponse

  public suspend fun getRoundShape(): GetRoundShapeResponse

  public suspend fun getInlineShape(): GetInlineShapeResponse

  public suspend fun getError(): GetErrorResponse

  @Serializable
  public sealed class GetShapeResponse : OperationResponse<Shape> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetShapeResponseSuccess(
    override val body: Shape,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetShapeResponse(),
      OperationResponseSuccess<Shape>

  @Serializable
  public data class GetShapeResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetShapeResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class GetRoundShapeResponse : OperationResponse<RoundShape> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetRoundShapeResponseSuccess(
    override val body: RoundShape,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetRoundShapeResponse(),
      OperationResponseSuccess<RoundShape>

  @Serializable
  public data class GetRoundShapeResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetRoundShapeResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class GetInlineShapeResponse : OperationResponse<Shape> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetInlineShapeResponseSuccess(
    override val body: Shape,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetInlineShapeResponse(),
      OperationResponseSuccess<Shape>

  @Serializable
  public data class GetInlineShapeResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetInlineShapeResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class GetErrorResponse : OperationResponse<shared.one.of.api.model.GetErrorResponse> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetErrorResponseSuccess(
    override val body: shared.one.of.api.model.GetErrorResponse,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetErrorResponse(),
      OperationResponseSuccess<shared.one.of.api.model.GetErrorResponse>

  @Serializable
  public data class GetErrorResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetErrorResponse(),
      OperationResponseUnknownFailure
}

public fun ShapeClient(configuration: ClientConfiguration = defaultClientConfiguration): ShapeClient = DefaultShapeClient(configuration)

public class DefaultShapeClient(
  private val configuration: ClientConfiguration = defaultClientConfiguration,
) : ShapeClient {
  override suspend fun getShape(): ShapeClient.GetShapeResponse {
    try {
      val response = configuration.client.`get`("shape") {
      }
      return when (response.status.value) {
        200 -> ShapeClient.GetShapeResponseSuccess(response.body<Shape>(), response.headers)
        else -> ShapeClient.GetShapeResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ShapeClient.GetShapeResponseUnknownFailure(500)
    }
  }

  override suspend fun getRoundShape(): ShapeClient.GetRoundShapeResponse {
    try {
      val response = configuration.client.`get`("round-shape") {
      }
      return when (response.status.value) {
        200 -> ShapeClient.GetRoundShapeResponseSuccess(response.body<RoundShape>(), response.headers)
        else -> ShapeClient.GetRoundShapeResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ShapeClient.GetRoundShapeResponseUnknownFailure(500)
    }
  }

  override suspend fun getInlineShape(): ShapeClient.GetInlineShapeResponse {
    try {
      val response = configuration.client.`get`("inline-shape") {
      }
      return when (response.status.value) {
        200 -> ShapeClient.GetInlineShapeResponseSuccess(response.body<Shape>(), response.headers)
        else -> ShapeClient.GetInlineShapeResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ShapeClient.GetInlineShapeResponseUnknownFailure(500)
    }
  }

  override suspend fun getError(): ShapeClient.GetErrorResponse {
    try {
      val response = configuration.client.`get`("error") {
      }
      return when (response.status.value) {
        200 -> ShapeClient.GetErrorResponseSuccess(response.body<GetErrorResponse>(), response.headers)
        else -> ShapeClient.GetErrorResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ShapeClient.GetErrorResponseUnknownFailure(500)
    }
  }
}
