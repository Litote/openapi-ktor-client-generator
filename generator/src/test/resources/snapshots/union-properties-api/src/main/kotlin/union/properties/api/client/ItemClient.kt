package union.properties.api.client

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
import kotlin.Unit
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.io.Buffer
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient
import union.properties.api.client.ClientConfiguration.Companion.defaultClientConfiguration
import union.properties.api.model.Asset
import union.properties.api.model.Contact
import union.properties.api.model.Holder
import union.properties.api.model.IndexedResult
import union.properties.api.model.Report
import union.properties.api.model.SearchResult

public interface ItemClient {
  public suspend fun getSearchResult(): GetSearchResultResponse

  public suspend fun setSearchResult(request: SearchResult): SetSearchResultResponse

  public suspend fun getIndexedResult(): GetIndexedResultResponse

  public suspend fun setIndexedResult(request: IndexedResult): SetIndexedResultResponse

  public suspend fun getAsset(): GetAssetResponse

  public suspend fun setAsset(request: Asset): SetAssetResponse

  public suspend fun getContact(): GetContactResponse

  public suspend fun setContact(request: Contact): SetContactResponse

  public suspend fun getReport(): GetReportResponse

  public suspend fun setReport(request: Report): SetReportResponse

  public suspend fun getHolder(): GetHolderResponse

  public suspend fun setHolder(request: Holder): SetHolderResponse

  @Serializable
  public sealed class GetSearchResultResponse : OperationResponse<SearchResult> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetSearchResultResponseSuccess(
    override val body: SearchResult,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetSearchResultResponse(),
      OperationResponseSuccess<SearchResult>

  @Serializable
  public data class GetSearchResultResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : GetSearchResultResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class SetSearchResultResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class SetSearchResultResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : SetSearchResultResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class SetSearchResultResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : SetSearchResultResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class GetIndexedResultResponse : OperationResponse<IndexedResult> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetIndexedResultResponseSuccess(
    override val body: IndexedResult,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetIndexedResultResponse(),
      OperationResponseSuccess<IndexedResult>

  @Serializable
  public data class GetIndexedResultResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : GetIndexedResultResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class SetIndexedResultResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class SetIndexedResultResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : SetIndexedResultResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class SetIndexedResultResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : SetIndexedResultResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class GetAssetResponse : OperationResponse<Asset> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetAssetResponseSuccess(
    override val body: Asset,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetAssetResponse(),
      OperationResponseSuccess<Asset>

  @Serializable
  public data class GetAssetResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : GetAssetResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class SetAssetResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class SetAssetResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : SetAssetResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class SetAssetResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : SetAssetResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class GetContactResponse : OperationResponse<Contact> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetContactResponseSuccess(
    override val body: Contact,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetContactResponse(),
      OperationResponseSuccess<Contact>

  @Serializable
  public data class GetContactResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : GetContactResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class SetContactResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class SetContactResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : SetContactResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class SetContactResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : SetContactResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class GetReportResponse : OperationResponse<Report> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetReportResponseSuccess(
    override val body: Report,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetReportResponse(),
      OperationResponseSuccess<Report>

  @Serializable
  public data class GetReportResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : GetReportResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class SetReportResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class SetReportResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : SetReportResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class SetReportResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : SetReportResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class GetHolderResponse : OperationResponse<Holder> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetHolderResponseSuccess(
    override val body: Holder,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetHolderResponse(),
      OperationResponseSuccess<Holder>

  @Serializable
  public data class GetHolderResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : GetHolderResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class SetHolderResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class SetHolderResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : SetHolderResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class SetHolderResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : SetHolderResponse(),
      OperationResponseUnknownFailure
}

public fun ItemClient(configuration: ClientConfiguration = defaultClientConfiguration): ItemClient = DefaultItemClient(configuration)

public class DefaultItemClient(
  private val configuration: ClientConfiguration = defaultClientConfiguration,
) : ItemClient {
  override suspend fun getSearchResult(): ItemClient.GetSearchResultResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.`get`("searchresult") {
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> ItemClient.GetSearchResultResponseSuccess(response.body<SearchResult>(), response.headers)
        else -> ItemClient.GetSearchResultResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ItemClient.GetSearchResultResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun setSearchResult(request: SearchResult): ItemClient.SetSearchResultResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.put("searchresult") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      receivedResponse = response
      return when (response.status.value) {
        204 -> ItemClient.SetSearchResultResponseSuccess(response.headers)
        else -> ItemClient.SetSearchResultResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ItemClient.SetSearchResultResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun getIndexedResult(): ItemClient.GetIndexedResultResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.`get`("indexedresult") {
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> ItemClient.GetIndexedResultResponseSuccess(response.body<IndexedResult>(), response.headers)
        else -> ItemClient.GetIndexedResultResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ItemClient.GetIndexedResultResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun setIndexedResult(request: IndexedResult): ItemClient.SetIndexedResultResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.put("indexedresult") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      receivedResponse = response
      return when (response.status.value) {
        204 -> ItemClient.SetIndexedResultResponseSuccess(response.headers)
        else -> ItemClient.SetIndexedResultResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ItemClient.SetIndexedResultResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun getAsset(): ItemClient.GetAssetResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.`get`("asset") {
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> ItemClient.GetAssetResponseSuccess(response.body<Asset>(), response.headers)
        else -> ItemClient.GetAssetResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ItemClient.GetAssetResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun setAsset(request: Asset): ItemClient.SetAssetResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.put("asset") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      receivedResponse = response
      return when (response.status.value) {
        204 -> ItemClient.SetAssetResponseSuccess(response.headers)
        else -> ItemClient.SetAssetResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ItemClient.SetAssetResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun getContact(): ItemClient.GetContactResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.`get`("contact") {
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> ItemClient.GetContactResponseSuccess(response.body<Contact>(), response.headers)
        else -> ItemClient.GetContactResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ItemClient.GetContactResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun setContact(request: Contact): ItemClient.SetContactResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.put("contact") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      receivedResponse = response
      return when (response.status.value) {
        204 -> ItemClient.SetContactResponseSuccess(response.headers)
        else -> ItemClient.SetContactResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ItemClient.SetContactResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun getReport(): ItemClient.GetReportResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.`get`("report") {
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> ItemClient.GetReportResponseSuccess(response.body<Report>(), response.headers)
        else -> ItemClient.GetReportResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ItemClient.GetReportResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun setReport(request: Report): ItemClient.SetReportResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.put("report") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      receivedResponse = response
      return when (response.status.value) {
        204 -> ItemClient.SetReportResponseSuccess(response.headers)
        else -> ItemClient.SetReportResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ItemClient.SetReportResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun getHolder(): ItemClient.GetHolderResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.`get`("holder") {
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> ItemClient.GetHolderResponseSuccess(response.body<Holder>(), response.headers)
        else -> ItemClient.GetHolderResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ItemClient.GetHolderResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun setHolder(request: Holder): ItemClient.SetHolderResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.put("holder") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      receivedResponse = response
      return when (response.status.value) {
        204 -> ItemClient.SetHolderResponseSuccess(response.headers)
        else -> ItemClient.SetHolderResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ItemClient.SetHolderResponseUnknownFailure(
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
