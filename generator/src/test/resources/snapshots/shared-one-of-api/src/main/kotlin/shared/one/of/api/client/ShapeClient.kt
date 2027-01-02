package shared.one.of.api.client

import io.ktor.client.call.body
import io.ktor.client.request.`get`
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
import kotlin.Exception
import kotlin.Int
import kotlin.Long
import kotlin.String
import kotlin.Throwable
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.io.Buffer
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient
import shared.one.of.api.client.ClientConfiguration.Companion.defaultClientConfiguration
import shared.one.of.api.model.GetErrorResponse
import shared.one.of.api.model.GetInlineShapeResponse
import shared.one.of.api.model.Owner
import shared.one.of.api.model.ReplaceInlineShapeRequest
import shared.one.of.api.model.RoundShape
import shared.one.of.api.model.Shape

public interface ShapeClient {
  public suspend fun getShape(): GetShapeResponse

  public suspend fun getRoundShape(): GetRoundShapeResponse

  public suspend fun getInlineShape(): GetInlineShapeResponse

  public suspend fun replaceInlineShape(request: ReplaceInlineShapeRequest): ReplaceInlineShapeResponse

  public suspend fun getError(): GetErrorResponse

  public suspend fun getOwner(): GetOwnerResponse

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
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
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
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : GetRoundShapeResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class GetInlineShapeResponse : OperationResponse<shared.one.of.api.model.GetInlineShapeResponse> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetInlineShapeResponseSuccess(
    override val body: shared.one.of.api.model.GetInlineShapeResponse,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetInlineShapeResponse(),
      OperationResponseSuccess<shared.one.of.api.model.GetInlineShapeResponse>

  @Serializable
  public data class GetInlineShapeResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : GetInlineShapeResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class ReplaceInlineShapeResponse : OperationResponse<Shape> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class ReplaceInlineShapeResponseSuccess(
    override val body: Shape,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : ReplaceInlineShapeResponse(),
      OperationResponseSuccess<Shape>

  @Serializable
  public data class ReplaceInlineShapeResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : ReplaceInlineShapeResponse(),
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
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : GetErrorResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class GetOwnerResponse : OperationResponse<Owner> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetOwnerResponseSuccess(
    override val body: Owner,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetOwnerResponse(),
      OperationResponseSuccess<Owner>

  @Serializable
  public data class GetOwnerResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : GetOwnerResponse(),
      OperationResponseUnknownFailure
}

public fun ShapeClient(configuration: ClientConfiguration = defaultClientConfiguration): ShapeClient = DefaultShapeClient(configuration)

public class DefaultShapeClient(
  private val configuration: ClientConfiguration = defaultClientConfiguration,
) : ShapeClient {
  override suspend fun getShape(): ShapeClient.GetShapeResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.`get`("shape") {
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> ShapeClient.GetShapeResponseSuccess(response.body<Shape>(), response.headers)
        else -> ShapeClient.GetShapeResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ShapeClient.GetShapeResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun getRoundShape(): ShapeClient.GetRoundShapeResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.`get`("round-shape") {
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> ShapeClient.GetRoundShapeResponseSuccess(response.body<RoundShape>(), response.headers)
        else -> ShapeClient.GetRoundShapeResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ShapeClient.GetRoundShapeResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun getInlineShape(): ShapeClient.GetInlineShapeResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.`get`("inline-shape") {
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> ShapeClient.GetInlineShapeResponseSuccess(response.body<GetInlineShapeResponse>(), response.headers)
        else -> ShapeClient.GetInlineShapeResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ShapeClient.GetInlineShapeResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun replaceInlineShape(request: ReplaceInlineShapeRequest): ShapeClient.ReplaceInlineShapeResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.put("inline-shape") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> ShapeClient.ReplaceInlineShapeResponseSuccess(response.body<Shape>(), response.headers)
        else -> ShapeClient.ReplaceInlineShapeResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ShapeClient.ReplaceInlineShapeResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun getError(): ShapeClient.GetErrorResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.`get`("error") {
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> ShapeClient.GetErrorResponseSuccess(response.body<GetErrorResponse>(), response.headers)
        else -> ShapeClient.GetErrorResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ShapeClient.GetErrorResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun getOwner(): ShapeClient.GetOwnerResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.`get`("owner") {
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> ShapeClient.GetOwnerResponseSuccess(response.body<Owner>(), response.headers)
        else -> ShapeClient.GetOwnerResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ShapeClient.GetOwnerResponseUnknownFailure(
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
