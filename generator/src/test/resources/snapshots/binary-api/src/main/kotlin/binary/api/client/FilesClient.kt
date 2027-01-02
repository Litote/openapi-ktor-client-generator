package binary.api.client

import binary.api.client.ClientConfiguration.Companion.defaultClientConfiguration
import binary.api.model.Document
import binary.api.model.Error
import io.ktor.client.call.body
import io.ktor.client.request.`get`
import io.ktor.client.request.accept
import io.ktor.client.request.prepareGet
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsChannel
import io.ktor.http.ContentType
import io.ktor.http.Headers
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
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.io.Buffer
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient

public interface FilesClient {
  public suspend fun downloadFile(id: String): DownloadFileResponse

  public suspend fun <T> downloadFileStreaming(id: String, block: suspend (DownloadFileStreamingResponse) -> T): T

  public suspend fun getImage(id: String): GetImageResponse

  public suspend fun <T> getImageStreaming(id: String, block: suspend (GetImageStreamingResponse) -> T): T

  public suspend fun getReport(): GetReportResponse

  public suspend fun exportCsv(): ExportCsvResponse

  public suspend fun download(): DownloadResponse

  public suspend fun <T> downloadStreaming(block: suspend (DownloadStreamingResponse) -> T): T

  public suspend fun getDocument(id: String): GetDocumentResponse

  @Serializable
  public sealed class DownloadFileResponse : OperationResponse<ByteArray> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class DownloadFileResponseSuccess(
    override val body: ByteArray,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : DownloadFileResponse(),
      OperationResponseSuccess<ByteArray>

  @Serializable
  public data class DownloadFileResponseFailure(
    override val body: Error,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : DownloadFileResponse(),
      OperationResponseFailure<Error>

  @Serializable
  public data class DownloadFileResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : DownloadFileResponse(),
      OperationResponseUnknownFailure

  public sealed class DownloadFileStreamingResponse : OperationResponse<ByteReadChannel> {
    abstract override val headers: Headers
  }

  public class DownloadFileStreamingResponseSuccess(
    override val body: ByteReadChannel,
    override val headers: Headers = Headers.Empty,
  ) : DownloadFileStreamingResponse(),
      OperationResponseSuccess<ByteReadChannel>

  public class DownloadFileStreamingResponseFailure(
    override val body: Error,
    override val headers: Headers = Headers.Empty,
  ) : DownloadFileStreamingResponse(),
      OperationResponseFailure<Error>

  public class DownloadFileStreamingResponseUnknownFailure(
    override val statusCode: Int?,
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    override val cause: Throwable? = null,
  ) : DownloadFileStreamingResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class GetImageResponse : OperationResponse<ByteArray> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetImageResponseSuccess(
    override val body: ByteArray,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetImageResponse(),
      OperationResponseSuccess<ByteArray>

  @Serializable
  public data class GetImageResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : GetImageResponse(),
      OperationResponseUnknownFailure

  public sealed class GetImageStreamingResponse : OperationResponse<ByteReadChannel> {
    abstract override val headers: Headers
  }

  public class GetImageStreamingResponseSuccess(
    override val body: ByteReadChannel,
    override val headers: Headers = Headers.Empty,
  ) : GetImageStreamingResponse(),
      OperationResponseSuccess<ByteReadChannel>

  public class GetImageStreamingResponseUnknownFailure(
    override val statusCode: Int?,
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    override val cause: Throwable? = null,
  ) : GetImageStreamingResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class GetReportResponse : OperationResponse<String> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetReportResponseSuccess(
    override val body: String,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetReportResponse(),
      OperationResponseSuccess<String>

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
  public sealed class ExportCsvResponse : OperationResponse<String> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class ExportCsvResponseSuccess(
    override val body: String,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : ExportCsvResponse(),
      OperationResponseSuccess<String>

  @Serializable
  public data class ExportCsvResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : ExportCsvResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class DownloadResponse : OperationResponse<ByteArray> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class DownloadResponseSuccess(
    override val body: ByteArray,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : DownloadResponse(),
      OperationResponseSuccess<ByteArray>

  @Serializable
  public data class DownloadResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : DownloadResponse(),
      OperationResponseUnknownFailure

  public sealed class DownloadStreamingResponse : OperationResponse<ByteReadChannel> {
    abstract override val headers: Headers
  }

  public class DownloadStreamingResponseSuccess(
    override val body: ByteReadChannel,
    override val headers: Headers = Headers.Empty,
  ) : DownloadStreamingResponse(),
      OperationResponseSuccess<ByteReadChannel>

  public class DownloadStreamingResponseUnknownFailure(
    override val statusCode: Int?,
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    override val cause: Throwable? = null,
  ) : DownloadStreamingResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class GetDocumentResponse : OperationResponse<Document> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetDocumentResponseSuccess(
    override val body: Document,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetDocumentResponse(),
      OperationResponseSuccess<Document>

  @Serializable
  public data class GetDocumentResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : GetDocumentResponse(),
      OperationResponseUnknownFailure
}

public fun FilesClient(configuration: ClientConfiguration = defaultClientConfiguration): FilesClient = DefaultFilesClient(configuration)

public class DefaultFilesClient(
  private val configuration: ClientConfiguration = defaultClientConfiguration,
) : FilesClient {
  override suspend fun downloadFile(id: String): FilesClient.DownloadFileResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.`get`("files/{id}".replace("/{id}", "/${id.encodeURLPathPart()}")) {
        accept(ContentType.parse("application/octet-stream"))
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> FilesClient.DownloadFileResponseSuccess(response.body<ByteArray>(), response.headers)
        404 -> FilesClient.DownloadFileResponseFailure(response.body<Error>(), response.headers)
        else -> FilesClient.DownloadFileResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return FilesClient.DownloadFileResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun <T> downloadFileStreaming(id: String, block: suspend (FilesClient.DownloadFileStreamingResponse) -> T): T {
    var receivedResponse: HttpResponse? = null
    var blockInvoked = false
    try {
      return configuration.client.prepareGet("files/{id}".replace("/{id}", "/${id.encodeURLPathPart()}")) {
        accept(ContentType.parse("application/octet-stream"))
      }.execute { response ->
        receivedResponse = response
        val result: FilesClient.DownloadFileStreamingResponse = when (response.status.value) {
          200 -> FilesClient.DownloadFileStreamingResponseSuccess(response.bodyAsChannel(), response.headers)
          404 -> FilesClient.DownloadFileStreamingResponseFailure(response.body<Error>(), response.headers)
          else -> FilesClient.DownloadFileStreamingResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response, 1_048_576L))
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
      return block(FilesClient.DownloadFileStreamingResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = null,
        cause = e,
      ))
    }
  }

  override suspend fun getImage(id: String): FilesClient.GetImageResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.`get`("images/{id}".replace("/{id}", "/${id.encodeURLPathPart()}")) {
        accept(ContentType.parse("image/png"))
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> FilesClient.GetImageResponseSuccess(response.body<ByteArray>(), response.headers)
        else -> FilesClient.GetImageResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return FilesClient.GetImageResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun <T> getImageStreaming(id: String, block: suspend (FilesClient.GetImageStreamingResponse) -> T): T {
    var receivedResponse: HttpResponse? = null
    var blockInvoked = false
    try {
      return configuration.client.prepareGet("images/{id}".replace("/{id}", "/${id.encodeURLPathPart()}")) {
        accept(ContentType.parse("image/png"))
      }.execute { response ->
        receivedResponse = response
        val result: FilesClient.GetImageStreamingResponse = when (response.status.value) {
          200 -> FilesClient.GetImageStreamingResponseSuccess(response.bodyAsChannel(), response.headers)
          else -> FilesClient.GetImageStreamingResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response, 1_048_576L))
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
      return block(FilesClient.GetImageStreamingResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = null,
        cause = e,
      ))
    }
  }

  override suspend fun getReport(): FilesClient.GetReportResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.`get`("report") {
        accept(ContentType.parse("text/plain"))
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> FilesClient.GetReportResponseSuccess(response.body<String>(), response.headers)
        else -> FilesClient.GetReportResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return FilesClient.GetReportResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun exportCsv(): FilesClient.ExportCsvResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.`get`("export") {
        accept(ContentType.parse("text/csv"))
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> FilesClient.ExportCsvResponseSuccess(response.body<String>(), response.headers)
        else -> FilesClient.ExportCsvResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return FilesClient.ExportCsvResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun download(): FilesClient.DownloadResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.`get`("download") {
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> FilesClient.DownloadResponseSuccess(response.body<ByteArray>(), response.headers)
        else -> FilesClient.DownloadResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return FilesClient.DownloadResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun <T> downloadStreaming(block: suspend (FilesClient.DownloadStreamingResponse) -> T): T {
    var receivedResponse: HttpResponse? = null
    var blockInvoked = false
    try {
      return configuration.client.prepareGet("download") {
      }.execute { response ->
        receivedResponse = response
        val result: FilesClient.DownloadStreamingResponse = when (response.status.value) {
          200 -> FilesClient.DownloadStreamingResponseSuccess(response.bodyAsChannel(), response.headers)
          else -> FilesClient.DownloadStreamingResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response, 1_048_576L))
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
      return block(FilesClient.DownloadStreamingResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = null,
        cause = e,
      ))
    }
  }

  override suspend fun getDocument(id: String): FilesClient.GetDocumentResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.`get`("documents/{id}".replace("/{id}", "/${id.encodeURLPathPart()}")) {
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> FilesClient.GetDocumentResponseSuccess(response.body<Document>(), response.headers)
        else -> FilesClient.GetDocumentResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return FilesClient.GetDocumentResponseUnknownFailure(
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
