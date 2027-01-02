package several.types.api.client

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
import kotlin.collections.List
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.io.Buffer
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient
import kotlinx.serialization.json.JsonElement
import several.types.api.client.ClientConfiguration.Companion.defaultClientConfiguration
import several.types.api.model.Values

public interface ValueClient {
  public suspend fun getValues(): GetValuesResponse

  public suspend fun setValues(request: Values): SetValuesResponse

  @Serializable
  public sealed class GetValuesResponse : OperationResponse<Values> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetValuesResponseSuccess(
    override val body: Values,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetValuesResponse(),
      OperationResponseSuccess<Values>

  @Serializable
  public data class GetValuesResponseFailure(
    override val body: List<JsonElement>,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetValuesResponse(),
      OperationResponseFailure<List<JsonElement>>

  @Serializable
  public data class GetValuesResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : GetValuesResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class SetValuesResponse : OperationResponse<List<JsonElement>> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class SetValuesResponseSuccess(
    override val body: List<JsonElement>,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : SetValuesResponse(),
      OperationResponseSuccess<List<JsonElement>>

  @Serializable
  public data class SetValuesResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : SetValuesResponse(),
      OperationResponseUnknownFailure
}

public fun ValueClient(configuration: ClientConfiguration = defaultClientConfiguration): ValueClient = DefaultValueClient(configuration)

public class DefaultValueClient(
  private val configuration: ClientConfiguration = defaultClientConfiguration,
) : ValueClient {
  override suspend fun getValues(): ValueClient.GetValuesResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.`get`("values") {
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> ValueClient.GetValuesResponseSuccess(response.body<Values>(), response.headers)
        in 200..299 -> ValueClient.GetValuesResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
        in 300..399 -> ValueClient.GetValuesResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
        else -> ValueClient.GetValuesResponseFailure(response.body<List<JsonElement>>(), response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ValueClient.GetValuesResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun setValues(request: Values): ValueClient.SetValuesResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.put("values") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> ValueClient.SetValuesResponseSuccess(response.body<List<JsonElement>>(), response.headers)
        else -> ValueClient.SetValuesResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ValueClient.SetValuesResponseUnknownFailure(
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
