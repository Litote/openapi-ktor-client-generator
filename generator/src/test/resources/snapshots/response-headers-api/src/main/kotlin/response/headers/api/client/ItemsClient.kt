package response.headers.api.client

import io.ktor.client.call.body
import io.ktor.client.request.`get`
import io.ktor.client.request.delete
import io.ktor.client.request.post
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
import kotlin.Boolean
import kotlin.Double
import kotlin.Exception
import kotlin.Int
import kotlin.Long
import kotlin.String
import kotlin.Throwable
import kotlin.Unit
import kotlin.collections.List
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.io.Buffer
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient
import response.headers.api.client.ClientConfiguration.Companion.defaultClientConfiguration
import response.headers.api.model.Item

public interface ItemsClient {
  public suspend fun listItems(): ListItemsResponse

  public suspend fun createItem(request: Item): CreateItemResponse

  public suspend fun deleteItem(id: String): DeleteItemResponse

  @Serializable
  public sealed class ListItemsResponse : OperationResponse<List<Item>> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class ListItemsResponseSuccess(
    override val body: List<Item>,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : ListItemsResponse(),
      OperationResponseSuccess<List<Item>> {
    public val bodyHeader: String?
      get() = headers["Body"]

    /**
     * Pagination links
     */
    public val link: String?
      get() = headers["Link"]

    public val xBigCounter: Long?
      get() = headers["X-Big-Counter"]?.toLongOrNull()

    public val xCached: Boolean?
      get() = headers["X-Cached"]?.toBooleanStrictOrNull()

    public val xExpiresAt: String?
      get() = headers["X-Expires-At"]

    public val xMode: String?
      get() = headers["X-Mode"]

    public val xScore: Double?
      get() = headers["X-Score"]?.toDoubleOrNull()

    public val xTags: String?
      get() = headers["X-Tags"]

    /**
     * Total number of items
     */
    public val xTotalCount: Int?
      get() = headers["X-Total-Count"]?.toIntOrNull()
  }

  @Serializable
  public data class ListItemsResponseFailure(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : ListItemsResponse(),
      OperationResponseFailure<Unit> {
    override val body: Unit
      get() = Unit

    public val retryAfter: Int?
      get() = headers["Retry-After"]?.toIntOrNull()
  }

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

  @Serializable
  public sealed class CreateItemResponse : OperationResponse<Item> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class CreateItemResponseSuccess(
    override val body: Item,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : CreateItemResponse(),
      OperationResponseSuccess<Item> {
    public val eTag: String?
      get() = headers["ETag"]

    public val location: String?
      get() = headers["Location"]
  }

  @Serializable
  public data class CreateItemResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : CreateItemResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class DeleteItemResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class DeleteItemResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : DeleteItemResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit

    public val headersHeader: String?
      get() = headers["Headers"]

    public val statusCodeHeader: String?
      get() = headers["Status-Code"]
  }

  @Serializable
  public data class DeleteItemResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : DeleteItemResponse(),
      OperationResponseUnknownFailure
}

public fun ItemsClient(configuration: ClientConfiguration = defaultClientConfiguration): ItemsClient = DefaultItemsClient(configuration)

public class DefaultItemsClient(
  private val configuration: ClientConfiguration = defaultClientConfiguration,
) : ItemsClient {
  override suspend fun listItems(): ItemsClient.ListItemsResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.`get`("items") {
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> ItemsClient.ListItemsResponseSuccess(response.body<List<Item>>(), response.headers)
        429 -> ItemsClient.ListItemsResponseFailure(response.headers)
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

  override suspend fun createItem(request: Item): ItemsClient.CreateItemResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.post("items") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      receivedResponse = response
      return when (response.status.value) {
        201, 202 -> ItemsClient.CreateItemResponseSuccess(response.body<Item>(), response.headers)
        else -> ItemsClient.CreateItemResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ItemsClient.CreateItemResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun deleteItem(id: String): ItemsClient.DeleteItemResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.delete("items/{id}".replace("/{id}", "/${id.encodeURLPathPart()}")) {
      }
      receivedResponse = response
      return when (response.status.value) {
        204 -> ItemsClient.DeleteItemResponseSuccess(response.headers)
        else -> ItemsClient.DeleteItemResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ItemsClient.DeleteItemResponseUnknownFailure(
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
