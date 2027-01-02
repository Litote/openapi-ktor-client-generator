package yaml.api.client

import io.ktor.client.call.body
import io.ktor.client.request.`get`
import io.ktor.client.request.post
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
import yaml.api.client.ClientConfiguration.Companion.defaultClientConfiguration
import yaml.api.model.Document

public interface DocumentsClient {
  /**
   * List all documents
   */
  public suspend fun listDocuments(): ListDocumentsResponse

  /**
   * Create a document
   */
  public suspend fun createDocument(request: Document): CreateDocumentResponse

  @Serializable
  public sealed class ListDocumentsResponse : OperationResponse<List<Document>> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class ListDocumentsResponseSuccess(
    override val body: List<Document>,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : ListDocumentsResponse(),
      OperationResponseSuccess<List<Document>>

  @Serializable
  public data class ListDocumentsResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : ListDocumentsResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class CreateDocumentResponse : OperationResponse<Document> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class CreateDocumentResponseSuccess(
    override val body: Document,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : CreateDocumentResponse(),
      OperationResponseSuccess<Document>

  @Serializable
  public data class CreateDocumentResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : CreateDocumentResponse(),
      OperationResponseUnknownFailure
}

public fun DocumentsClient(configuration: ClientConfiguration = defaultClientConfiguration): DocumentsClient = DefaultDocumentsClient(configuration)

public class DefaultDocumentsClient(
  private val configuration: ClientConfiguration = defaultClientConfiguration,
) : DocumentsClient {
  override suspend fun listDocuments(): DocumentsClient.ListDocumentsResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.`get`("documents") {
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> DocumentsClient.ListDocumentsResponseSuccess(response.body<List<Document>>(), response.headers)
        else -> DocumentsClient.ListDocumentsResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return DocumentsClient.ListDocumentsResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun createDocument(request: Document): DocumentsClient.CreateDocumentResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.post("documents") {
        setBody(request)
        contentType(ContentType("application", "yaml"))
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> DocumentsClient.CreateDocumentResponseSuccess(response.body<Document>(), response.headers)
        else -> DocumentsClient.CreateDocumentResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return DocumentsClient.CreateDocumentResponseUnknownFailure(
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
