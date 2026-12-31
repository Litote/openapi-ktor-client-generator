package raw.bodies.api.client

import io.ktor.client.request.forms.MultiPartFormDataContent
import io.ktor.client.request.forms.formData
import io.ktor.client.request.patch
import io.ktor.client.request.post
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.Headers
import io.ktor.http.HttpHeaders
import io.ktor.http.contentType
import kotlin.ByteArray
import kotlin.Int
import kotlin.String
import kotlin.Unit
import kotlin.collections.List
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient
import raw.bodies.api.client.ClientConfiguration.Companion.defaultClientConfiguration
import raw.bodies.api.model.Document

public interface FileClient {
  public suspend fun replaceFile(request: ByteArray? = null): ReplaceFileResponse

  public suspend fun uploadFile(request: ByteArray): UploadFileResponse

  public suspend fun uploadAnyImage(request: ByteArray): UploadAnyImageResponse

  public suspend fun uploadImage(request: ByteArray, requestContentType: UploadImageRequestContentType = UploadImageRequestContentType.IMAGE_PNG): UploadImageResponse

  public suspend fun importXml(request: ByteArray): ImportXmlResponse

  public suspend fun replaceNote(request: String): ReplaceNoteResponse

  public suspend fun createNote(request: String): CreateNoteResponse

  public suspend fun updateNote(request: String, requestContentType: UpdateNoteRequestContentType = UpdateNoteRequestContentType.TEXT_PLAIN): UpdateNoteResponse

  public suspend fun replaceDocument(request: Document): ReplaceDocumentResponse

  public suspend fun createDocument(request: Document): CreateDocumentResponse

  public suspend fun mergeDocument(request: Document): MergeDocumentResponse

  public suspend fun createMixedForm(form: CreateMixedFormForm): CreateMixedFormResponse

  @Serializable
  public sealed class ReplaceFileResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class ReplaceFileResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : ReplaceFileResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class ReplaceFileResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : ReplaceFileResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class UploadFileResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class UploadFileResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : UploadFileResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class UploadFileResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : UploadFileResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class UploadAnyImageResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class UploadAnyImageResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : UploadAnyImageResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class UploadAnyImageResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : UploadAnyImageResponse(),
      OperationResponseUnknownFailure

  public enum class UploadImageRequestContentType(
    public val mediaType: String,
  ) {
    IMAGE_PNG("image/png"),
    IMAGE_JPEG("image/jpeg"),
    ;
  }

  @Serializable
  public sealed class UploadImageResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class UploadImageResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : UploadImageResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class UploadImageResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : UploadImageResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class ImportXmlResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class ImportXmlResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : ImportXmlResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class ImportXmlResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : ImportXmlResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class ReplaceNoteResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class ReplaceNoteResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : ReplaceNoteResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class ReplaceNoteResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : ReplaceNoteResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class CreateNoteResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class CreateNoteResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : CreateNoteResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class CreateNoteResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : CreateNoteResponse(),
      OperationResponseUnknownFailure

  public enum class UpdateNoteRequestContentType(
    public val mediaType: String,
  ) {
    TEXT_PLAIN("text/plain"),
    TEXT_X_MARKDOWN("text/x-markdown"),
    ;
  }

  @Serializable
  public sealed class UpdateNoteResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class UpdateNoteResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : UpdateNoteResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class UpdateNoteResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : UpdateNoteResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class ReplaceDocumentResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class ReplaceDocumentResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : ReplaceDocumentResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class ReplaceDocumentResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : ReplaceDocumentResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class CreateDocumentResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class CreateDocumentResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : CreateDocumentResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class CreateDocumentResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : CreateDocumentResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class MergeDocumentResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class MergeDocumentResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : MergeDocumentResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class MergeDocumentResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : MergeDocumentResponse(),
      OperationResponseUnknownFailure

  public data class CreateMixedFormForm(
    public val `file`: CreateMixedFormFormFile? = null,
    public val pages: List<CreateMixedFormFormFile>,
    public val thumbnails: List<CreateMixedFormFormFile>? = null,
  )

  public data class CreateMixedFormFormFile(
    public val bytes: ByteArray,
    public val contentType: ContentType,
    public val filename: String = "upload",
  )

  @Serializable
  public sealed class CreateMixedFormResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class CreateMixedFormResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : CreateMixedFormResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class CreateMixedFormResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : CreateMixedFormResponse(),
      OperationResponseUnknownFailure
}

public fun FileClient(configuration: ClientConfiguration = defaultClientConfiguration): FileClient = DefaultFileClient(configuration)

public class DefaultFileClient(
  private val configuration: ClientConfiguration = defaultClientConfiguration,
) : FileClient {
  override suspend fun replaceFile(request: ByteArray?): FileClient.ReplaceFileResponse {
    try {
      val response = configuration.client.put("files") {
        if (request != null) {
          setBody(request)
          contentType(ContentType.parse("application/octet-stream"))
        }
      }
      return when (response.status.value) {
        200 -> FileClient.ReplaceFileResponseSuccess(response.headers)
        else -> FileClient.ReplaceFileResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return FileClient.ReplaceFileResponseUnknownFailure(500)
    }
  }

  override suspend fun uploadFile(request: ByteArray): FileClient.UploadFileResponse {
    try {
      val response = configuration.client.post("files") {
        setBody(request)
        contentType(ContentType.parse("application/octet-stream"))
      }
      return when (response.status.value) {
        200 -> FileClient.UploadFileResponseSuccess(response.headers)
        else -> FileClient.UploadFileResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return FileClient.UploadFileResponseUnknownFailure(500)
    }
  }

  override suspend fun uploadAnyImage(request: ByteArray): FileClient.UploadAnyImageResponse {
    try {
      val response = configuration.client.put("images") {
        setBody(request)
      }
      return when (response.status.value) {
        200 -> FileClient.UploadAnyImageResponseSuccess(response.headers)
        else -> FileClient.UploadAnyImageResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return FileClient.UploadAnyImageResponseUnknownFailure(500)
    }
  }

  override suspend fun uploadImage(request: ByteArray, requestContentType: FileClient.UploadImageRequestContentType): FileClient.UploadImageResponse {
    try {
      val response = configuration.client.post("images") {
        when (requestContentType) {
          FileClient.UploadImageRequestContentType.IMAGE_PNG -> {
            setBody(request)
            contentType(ContentType.parse("image/png"))
          }
          FileClient.UploadImageRequestContentType.IMAGE_JPEG -> {
            setBody(request)
            contentType(ContentType.parse("image/jpeg"))
          }
        }
      }
      return when (response.status.value) {
        200 -> FileClient.UploadImageResponseSuccess(response.headers)
        else -> FileClient.UploadImageResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return FileClient.UploadImageResponseUnknownFailure(500)
    }
  }

  override suspend fun importXml(request: ByteArray): FileClient.ImportXmlResponse {
    try {
      val response = configuration.client.post("exports") {
        setBody(request)
        contentType(ContentType.parse("application/xml"))
      }
      return when (response.status.value) {
        200 -> FileClient.ImportXmlResponseSuccess(response.headers)
        else -> FileClient.ImportXmlResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return FileClient.ImportXmlResponseUnknownFailure(500)
    }
  }

  override suspend fun replaceNote(request: String): FileClient.ReplaceNoteResponse {
    try {
      val response = configuration.client.put("notes") {
        setBody(request)
        contentType(ContentType.parse("text/markdown"))
      }
      return when (response.status.value) {
        200 -> FileClient.ReplaceNoteResponseSuccess(response.headers)
        else -> FileClient.ReplaceNoteResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return FileClient.ReplaceNoteResponseUnknownFailure(500)
    }
  }

  override suspend fun createNote(request: String): FileClient.CreateNoteResponse {
    try {
      val response = configuration.client.post("notes") {
        setBody(request)
        contentType(ContentType.parse("text/plain"))
      }
      return when (response.status.value) {
        200 -> FileClient.CreateNoteResponseSuccess(response.headers)
        else -> FileClient.CreateNoteResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return FileClient.CreateNoteResponseUnknownFailure(500)
    }
  }

  override suspend fun updateNote(request: String, requestContentType: FileClient.UpdateNoteRequestContentType): FileClient.UpdateNoteResponse {
    try {
      val response = configuration.client.patch("notes") {
        when (requestContentType) {
          FileClient.UpdateNoteRequestContentType.TEXT_PLAIN -> {
            setBody(request)
            contentType(ContentType.parse("text/plain"))
          }
          FileClient.UpdateNoteRequestContentType.TEXT_X_MARKDOWN -> {
            setBody(request)
            contentType(ContentType.parse("text/x-markdown"))
          }
        }
      }
      return when (response.status.value) {
        200 -> FileClient.UpdateNoteResponseSuccess(response.headers)
        else -> FileClient.UpdateNoteResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return FileClient.UpdateNoteResponseUnknownFailure(500)
    }
  }

  override suspend fun replaceDocument(request: Document): FileClient.ReplaceDocumentResponse {
    try {
      val response = configuration.client.put("documents") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      return when (response.status.value) {
        200 -> FileClient.ReplaceDocumentResponseSuccess(response.headers)
        else -> FileClient.ReplaceDocumentResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return FileClient.ReplaceDocumentResponseUnknownFailure(500)
    }
  }

  override suspend fun createDocument(request: Document): FileClient.CreateDocumentResponse {
    try {
      val response = configuration.client.post("documents") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      return when (response.status.value) {
        200 -> FileClient.CreateDocumentResponseSuccess(response.headers)
        else -> FileClient.CreateDocumentResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return FileClient.CreateDocumentResponseUnknownFailure(500)
    }
  }

  override suspend fun mergeDocument(request: Document): FileClient.MergeDocumentResponse {
    try {
      val response = configuration.client.patch("documents") {
        setBody(request)
        contentType(ContentType.parse("application/merge-patch+json"))
      }
      return when (response.status.value) {
        200 -> FileClient.MergeDocumentResponseSuccess(response.headers)
        else -> FileClient.MergeDocumentResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return FileClient.MergeDocumentResponseUnknownFailure(500)
    }
  }

  override suspend fun createMixedForm(form: FileClient.CreateMixedFormForm): FileClient.CreateMixedFormResponse {
    try {
      val response = configuration.client.post("mixed-forms") {
        setBody(MultiPartFormDataContent(formData {
        form.file?.let { value ->
          append("file", value.bytes, Headers.build {
            append(HttpHeaders.ContentType, value.contentType.toString())
            append(HttpHeaders.ContentDisposition, "form-data; name=\"file\"; filename=\"" + value.filename.replace("\\", "\\\\").replace("\"", "\\\"") + "\"")
          })
        }
        form.pages.forEach { item ->
          append("pages", item.bytes, Headers.build {
            append(HttpHeaders.ContentType, item.contentType.toString())
            append(HttpHeaders.ContentDisposition, "form-data; name=\"pages\"; filename=\"" + item.filename.replace("\\", "\\\\").replace("\"", "\\\"") + "\"")
          })
        }
        form.thumbnails?.let { value ->
          value.forEach { item ->
            append("thumbnails", item.bytes, Headers.build {
              append(HttpHeaders.ContentType, item.contentType.toString())
              append(HttpHeaders.ContentDisposition, "form-data; name=\"thumbnails\"; filename=\"" + item.filename.replace("\\", "\\\\").replace("\"", "\\\"") + "\"")
            })
          }
        }
        }))
      }
      return when (response.status.value) {
        200 -> FileClient.CreateMixedFormResponseSuccess(response.headers)
        else -> FileClient.CreateMixedFormResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return FileClient.CreateMixedFormResponseUnknownFailure(500)
    }
  }
}
