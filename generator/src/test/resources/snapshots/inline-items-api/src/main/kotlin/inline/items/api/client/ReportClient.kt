package `inline`.items.api.client

import `inline`.items.api.client.ClientConfiguration.Companion.defaultClientConfiguration
import `inline`.items.api.model.Author
import `inline`.items.api.model.Choice
import `inline`.items.api.model.Drawing
import `inline`.items.api.model.Report
import `inline`.items.api.model.RowList
import io.ktor.client.call.body
import io.ktor.client.request.`get`
import io.ktor.client.request.forms.FormDataContent
import io.ktor.client.request.post
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsChannel
import io.ktor.http.ContentType
import io.ktor.http.Headers
import io.ktor.http.Parameters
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
import kotlin.collections.List
import kotlin.collections.Map
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.io.Buffer
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.encodeToJsonElement

public interface ReportClient {
  public suspend fun listReports(): ListReportsResponse

  public suspend fun createReports(request: List<CreateReportsRequestItem>): CreateReportsResponse

  public suspend fun indexReports(): IndexReportsResponse

  public suspend fun indexReport(request: Map<String, IndexReportRequestItem>): IndexReportResponse

  public suspend fun mainReport(): MainReportResponse

  public suspend fun setMainReport(request: Report): SetMainReportResponse

  public suspend fun listRows(): ListRowsResponse

  public suspend fun setRows(request: List<RowList>): SetRowsResponse

  public suspend fun getChoice(): GetChoiceResponse

  public suspend fun setChoice(request: Choice): SetChoiceResponse

  public suspend fun sendForm(form: SendFormForm): SendFormResponse

  public suspend fun search(filters: List<Filters>? = null): SearchResponse

  public suspend fun getDrawing(): GetDrawingResponse

  public suspend fun setDrawing(request: Drawing): SetDrawingResponse

  @Serializable
  public data class Filters(
    public val `field`: String,
  )

  @Serializable
  public data class ListReportsResponse200Item(
    public val author: Author? = null,
    public val id: String,
  )

  @Serializable
  public data class ListReportsResponse400Item(
    public val message: String,
  )

  @Serializable
  public sealed class ListReportsResponse : OperationResponse<List<ListReportsResponse200Item>> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class ListReportsResponseSuccess(
    override val body: List<ListReportsResponse200Item>,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : ListReportsResponse(),
      OperationResponseSuccess<List<ListReportsResponse200Item>>

  @Serializable
  public data class ListReportsResponseFailure(
    override val body: List<ListReportsResponse400Item>,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : ListReportsResponse(),
      OperationResponseFailure<List<ListReportsResponse400Item>>

  @Serializable
  public data class ListReportsResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : ListReportsResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public data class CreateReportsRequestItem(
    public val tags: List<Tags>? = null,
    public val title: String,
  ) {
    @Serializable
    public data class Tags(
      public val name: String,
    )
  }

  @Serializable
  public sealed class CreateReportsResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class CreateReportsResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : CreateReportsResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class CreateReportsResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : CreateReportsResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public data class IndexReportsResponseItem(
    public val id: String,
  )

  @Serializable
  public sealed class IndexReportsResponse : OperationResponse<Map<String, List<IndexReportsResponseItem>>> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class IndexReportsResponseSuccess(
    override val body: Map<String, List<IndexReportsResponseItem>>,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : IndexReportsResponse(),
      OperationResponseSuccess<Map<String, List<IndexReportsResponseItem>>>

  @Serializable
  public data class IndexReportsResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : IndexReportsResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public data class IndexReportRequestItem(
    public val id: String,
  )

  @Serializable
  public sealed class IndexReportResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class IndexReportResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : IndexReportResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class IndexReportResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : IndexReportResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class MainReportResponse : OperationResponse<Report> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class MainReportResponseSuccess(
    override val body: Report,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : MainReportResponse(),
      OperationResponseSuccess<Report>

  @Serializable
  public data class MainReportResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : MainReportResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class SetMainReportResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class SetMainReportResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : SetMainReportResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class SetMainReportResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : SetMainReportResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class ListRowsResponse : OperationResponse<List<RowList>> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class ListRowsResponseSuccess(
    override val body: List<RowList>,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : ListRowsResponse(),
      OperationResponseSuccess<List<RowList>>

  @Serializable
  public data class ListRowsResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : ListRowsResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class SetRowsResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class SetRowsResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : SetRowsResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class SetRowsResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : SetRowsResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class GetChoiceResponse : OperationResponse<Choice> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetChoiceResponseSuccess(
    override val body: Choice,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetChoiceResponse(),
      OperationResponseSuccess<Choice>

  @Serializable
  public data class GetChoiceResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : GetChoiceResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class SetChoiceResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class SetChoiceResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : SetChoiceResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class SetChoiceResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : SetChoiceResponse(),
      OperationResponseUnknownFailure

  public data class SendFormForm(
    public val lines: List<JsonElement>,
  )

  @Serializable
  public sealed class SendFormResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class SendFormResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : SendFormResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class SendFormResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : SendFormResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class SearchResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class SearchResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : SearchResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class SearchResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : SearchResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class GetDrawingResponse : OperationResponse<Drawing> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetDrawingResponseSuccess(
    override val body: Drawing,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetDrawingResponse(),
      OperationResponseSuccess<Drawing>

  @Serializable
  public data class GetDrawingResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : GetDrawingResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class SetDrawingResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class SetDrawingResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : SetDrawingResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class SetDrawingResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : SetDrawingResponse(),
      OperationResponseUnknownFailure
}

public fun ReportClient(configuration: ClientConfiguration = defaultClientConfiguration): ReportClient = DefaultReportClient(configuration)

public class DefaultReportClient(
  private val configuration: ClientConfiguration = defaultClientConfiguration,
) : ReportClient {
  override suspend fun listReports(): ReportClient.ListReportsResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.`get`("reports") {
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> ReportClient.ListReportsResponseSuccess(response.body<List<ReportClient.ListReportsResponse200Item>>(), response.headers)
        400 -> ReportClient.ListReportsResponseFailure(response.body<List<ReportClient.ListReportsResponse400Item>>(), response.headers)
        else -> ReportClient.ListReportsResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ReportClient.ListReportsResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun createReports(request: List<ReportClient.CreateReportsRequestItem>): ReportClient.CreateReportsResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.post("reports") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      receivedResponse = response
      return when (response.status.value) {
        204 -> ReportClient.CreateReportsResponseSuccess(response.headers)
        else -> ReportClient.CreateReportsResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ReportClient.CreateReportsResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun indexReports(): ReportClient.IndexReportsResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.`get`("reports/index") {
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> ReportClient.IndexReportsResponseSuccess(response.body<Map<String, List<ReportClient.IndexReportsResponseItem>>>(), response.headers)
        else -> ReportClient.IndexReportsResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ReportClient.IndexReportsResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun indexReport(request: Map<String, ReportClient.IndexReportRequestItem>): ReportClient.IndexReportResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.put("reports/index") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      receivedResponse = response
      return when (response.status.value) {
        204 -> ReportClient.IndexReportResponseSuccess(response.headers)
        else -> ReportClient.IndexReportResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ReportClient.IndexReportResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun mainReport(): ReportClient.MainReportResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.`get`("reports/main") {
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> ReportClient.MainReportResponseSuccess(response.body<Report>(), response.headers)
        else -> ReportClient.MainReportResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ReportClient.MainReportResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun setMainReport(request: Report): ReportClient.SetMainReportResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.put("reports/main") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      receivedResponse = response
      return when (response.status.value) {
        204 -> ReportClient.SetMainReportResponseSuccess(response.headers)
        else -> ReportClient.SetMainReportResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ReportClient.SetMainReportResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun listRows(): ReportClient.ListRowsResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.`get`("reports/rows") {
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> ReportClient.ListRowsResponseSuccess(response.body<List<RowList>>(), response.headers)
        else -> ReportClient.ListRowsResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ReportClient.ListRowsResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun setRows(request: List<RowList>): ReportClient.SetRowsResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.put("reports/rows") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      receivedResponse = response
      return when (response.status.value) {
        204 -> ReportClient.SetRowsResponseSuccess(response.headers)
        else -> ReportClient.SetRowsResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ReportClient.SetRowsResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun getChoice(): ReportClient.GetChoiceResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.`get`("reports/choice") {
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> ReportClient.GetChoiceResponseSuccess(response.body<Choice>(), response.headers)
        else -> ReportClient.GetChoiceResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ReportClient.GetChoiceResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun setChoice(request: Choice): ReportClient.SetChoiceResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.put("reports/choice") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      receivedResponse = response
      return when (response.status.value) {
        204 -> ReportClient.SetChoiceResponseSuccess(response.headers)
        else -> ReportClient.SetChoiceResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ReportClient.SetChoiceResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun sendForm(form: ReportClient.SendFormForm): ReportClient.SendFormResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.post("reports/form") {
        setBody(FormDataContent(Parameters.build {
        appendAll("lines", configuration.json.encodeToJsonElement(form.lines).toParameterValues())
        }))
      }
      receivedResponse = response
      return when (response.status.value) {
        204 -> ReportClient.SendFormResponseSuccess(response.headers)
        else -> ReportClient.SendFormResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ReportClient.SendFormResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun search(filters: List<ReportClient.Filters>?): ReportClient.SearchResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.`get`("reports/search") {
        url {
          if (filters != null) {
            parameters.appendAll("filters", configuration.json.encodeToJsonElement(filters).toParameterValues())
          }
        }
      }
      receivedResponse = response
      return when (response.status.value) {
        204 -> ReportClient.SearchResponseSuccess(response.headers)
        else -> ReportClient.SearchResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ReportClient.SearchResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun getDrawing(): ReportClient.GetDrawingResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.`get`("reports/drawing") {
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> ReportClient.GetDrawingResponseSuccess(response.body<Drawing>(), response.headers)
        else -> ReportClient.GetDrawingResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ReportClient.GetDrawingResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun setDrawing(request: Drawing): ReportClient.SetDrawingResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.put("reports/drawing") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      receivedResponse = response
      return when (response.status.value) {
        204 -> ReportClient.SetDrawingResponseSuccess(response.headers)
        else -> ReportClient.SetDrawingResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ReportClient.SetDrawingResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  private fun JsonElement.toParameterValues(): List<String> = when (this) {
    is JsonNull -> emptyList()
    is JsonPrimitive -> listOf(content)
    is JsonArray -> flatMap { it.toParameterValues() }
    is JsonObject -> listOf(toString())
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
