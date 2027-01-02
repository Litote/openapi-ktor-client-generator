package ignored.elements.api.client

import ignored.elements.api.client.ClientConfiguration.Companion.defaultClientConfiguration
import io.ktor.client.call.body
import io.ktor.client.request.accept
import io.ktor.client.request.head
import io.ktor.client.request.options
import io.ktor.client.request.prepareRequest
import io.ktor.client.request.request
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsChannel
import io.ktor.http.ContentType
import io.ktor.http.Headers
import io.ktor.http.HttpMethod
import io.ktor.http.charset
import io.ktor.http.encodeURLPathPart
import io.ktor.utils.io.ByteReadChannel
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
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.io.Buffer
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient
import io.ktor.client.request.`header` as setHeader

public interface RouteClient {
  public suspend fun getRouteOptions(id: String): GetRouteOptionsResponse

  public suspend fun checkRoute(id: String): CheckRouteResponse

  public suspend fun traceRoute(
    id: String,
    method: String? = null,
    xTrace: String? = null,
  ): TraceRouteResponse

  public suspend fun traceRoutes(): TraceRoutesResponse

  public suspend fun <T> traceRoutesStreaming(block: suspend (TraceRoutesStreamingResponse) -> T): T

  @Serializable
  public sealed class GetRouteOptionsResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetRouteOptionsResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetRouteOptionsResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class GetRouteOptionsResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : GetRouteOptionsResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class CheckRouteResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class CheckRouteResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : CheckRouteResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class CheckRouteResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : CheckRouteResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class TraceRouteResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class TraceRouteResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : TraceRouteResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class TraceRouteResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : TraceRouteResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class TraceRoutesResponse : OperationResponse<ByteArray> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class TraceRoutesResponseSuccess(
    override val body: ByteArray,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : TraceRoutesResponse(),
      OperationResponseSuccess<ByteArray>

  @Serializable
  public data class TraceRoutesResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : TraceRoutesResponse(),
      OperationResponseUnknownFailure

  public sealed class TraceRoutesStreamingResponse : OperationResponse<ByteReadChannel> {
    abstract override val headers: Headers
  }

  public class TraceRoutesStreamingResponseSuccess(
    override val body: ByteReadChannel,
    override val headers: Headers = Headers.Empty,
  ) : TraceRoutesStreamingResponse(),
      OperationResponseSuccess<ByteReadChannel>

  public class TraceRoutesStreamingResponseUnknownFailure(
    override val statusCode: Int?,
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    override val cause: Throwable? = null,
  ) : TraceRoutesStreamingResponse(),
      OperationResponseUnknownFailure
}

public fun RouteClient(configuration: ClientConfiguration = defaultClientConfiguration): RouteClient = DefaultRouteClient(configuration)

public class DefaultRouteClient(
  private val configuration: ClientConfiguration = defaultClientConfiguration,
) : RouteClient {
  override suspend fun getRouteOptions(id: String): RouteClient.GetRouteOptionsResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.options("routes/{id}".replace("/{id}", "/${id.encodeURLPathPart()}")) {
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> RouteClient.GetRouteOptionsResponseSuccess(response.headers)
        else -> RouteClient.GetRouteOptionsResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return RouteClient.GetRouteOptionsResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun checkRoute(id: String): RouteClient.CheckRouteResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.head("routes/{id}".replace("/{id}", "/${id.encodeURLPathPart()}")) {
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> RouteClient.CheckRouteResponseSuccess(response.headers)
        else -> RouteClient.CheckRouteResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return RouteClient.CheckRouteResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun traceRoute(
    id: String,
    method: String?,
    xTrace: String?,
  ): RouteClient.TraceRouteResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.request("routes/{id}".replace("/{id}", "/${id.encodeURLPathPart()}")) {
        this.method = HttpMethod.parse("TRACE")
        if (xTrace != null) {
          setHeader("X-Trace", xTrace)
        }
        url {
          if (method != null) {
            parameters.append("method", method)
          }
        }
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> RouteClient.TraceRouteResponseSuccess(response.headers)
        else -> RouteClient.TraceRouteResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return RouteClient.TraceRouteResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun traceRoutes(): RouteClient.TraceRoutesResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.request("routes") {
        this.method = HttpMethod.parse("TRACE")
        accept(ContentType.parse("message/http"))
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> RouteClient.TraceRoutesResponseSuccess(response.body<ByteArray>(), response.headers)
        else -> RouteClient.TraceRoutesResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return RouteClient.TraceRoutesResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun <T> traceRoutesStreaming(block: suspend (RouteClient.TraceRoutesStreamingResponse) -> T): T {
    var receivedResponse: HttpResponse? = null
    var blockInvoked = false
    try {
      return configuration.client.prepareRequest("routes") {
        this.method = HttpMethod.parse("TRACE")
        accept(ContentType.parse("message/http"))
      }.execute { response ->
        receivedResponse = response
        val result: RouteClient.TraceRoutesStreamingResponse = when (response.status.value) {
          200 -> RouteClient.TraceRoutesStreamingResponseSuccess(response.bodyAsChannel(), response.headers)
          else -> RouteClient.TraceRoutesStreamingResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response, 1_048_576L))
        }
        blockInvoked = true
        block(result)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      if (blockInvoked) throw e
      configuration.exceptionLogger(e)
      return block(RouteClient.TraceRoutesStreamingResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = null,
        cause = e,
      ))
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
