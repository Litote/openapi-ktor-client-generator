package explicit.`null`.api.client

import explicit.`null`.api.client.ClientConfiguration.Companion.defaultClientConfiguration
import explicit.`null`.api.model.Item
import explicit.`null`.api.model.ItemUpdate
import io.ktor.client.call.body
import io.ktor.client.request.`get`
import io.ktor.client.request.patch
import io.ktor.client.request.setBody
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsChannel
import io.ktor.http.ContentType
import io.ktor.http.Headers
import io.ktor.http.charset
import io.ktor.http.contentType
import io.ktor.http.encodeURLPathPart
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

public interface ItemClient {
  public suspend fun getItem(id: String): GetItemResponse

  public suspend fun updateItem(request: ItemUpdate, id: String): UpdateItemResponse

  @Serializable
  public sealed class GetItemResponse : OperationResponse<Item> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetItemResponseSuccess(
    override val body: Item,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetItemResponse(),
      OperationResponseSuccess<Item>

  @Serializable
  public data class GetItemResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : GetItemResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class UpdateItemResponse : OperationResponse<Item> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class UpdateItemResponseSuccess(
    override val body: Item,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : UpdateItemResponse(),
      OperationResponseSuccess<Item>

  @Serializable
  public data class UpdateItemResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : UpdateItemResponse(),
      OperationResponseUnknownFailure
}

public fun ItemClient(configuration: ClientConfiguration = defaultClientConfiguration): ItemClient = DefaultItemClient(configuration)

public class DefaultItemClient(
  private val configuration: ClientConfiguration = defaultClientConfiguration,
) : ItemClient {
  override suspend fun getItem(id: String): ItemClient.GetItemResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.`get`("items/{id}".replace("/{id}", "/${id.encodeURLPathPart()}")) {
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> ItemClient.GetItemResponseSuccess(response.body<Item>(), response.headers)
        else -> ItemClient.GetItemResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ItemClient.GetItemResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun updateItem(request: ItemUpdate, id: String): ItemClient.UpdateItemResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.patch("items/{id}".replace("/{id}", "/${id.encodeURLPathPart()}")) {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> ItemClient.UpdateItemResponseSuccess(response.body<Item>(), response.headers)
        else -> ItemClient.UpdateItemResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ItemClient.UpdateItemResponseUnknownFailure(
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
