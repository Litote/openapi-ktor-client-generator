package ignored.elements.api.client

import ignored.elements.api.client.ClientConfiguration.Companion.defaultClientConfiguration
import io.ktor.client.request.`get`
import io.ktor.client.request.post
import io.ktor.client.request.put
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsChannel
import io.ktor.http.Headers
import io.ktor.http.charset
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

public interface UploadClient {
  public suspend fun listUploads(): ListUploadsResponse

  public suspend fun replaceUpload(): ReplaceUploadResponse

  public suspend fun createUpload(): CreateUploadResponse

  @Serializable
  public sealed class ListUploadsResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class ListUploadsResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : ListUploadsResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class ListUploadsResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : ListUploadsResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class ReplaceUploadResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class ReplaceUploadResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : ReplaceUploadResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class ReplaceUploadResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : ReplaceUploadResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class CreateUploadResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class CreateUploadResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : CreateUploadResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class CreateUploadResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : CreateUploadResponse(),
      OperationResponseUnknownFailure
}

public fun UploadClient(configuration: ClientConfiguration = defaultClientConfiguration): UploadClient = DefaultUploadClient(configuration)

public class DefaultUploadClient(
  private val configuration: ClientConfiguration = defaultClientConfiguration,
) : UploadClient {
  override suspend fun listUploads(): UploadClient.ListUploadsResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.`get`("uploads") {
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> UploadClient.ListUploadsResponseSuccess(response.headers)
        else -> UploadClient.ListUploadsResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return UploadClient.ListUploadsResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun replaceUpload(): UploadClient.ReplaceUploadResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.put("uploads") {
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> UploadClient.ReplaceUploadResponseSuccess(response.headers)
        else -> UploadClient.ReplaceUploadResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return UploadClient.ReplaceUploadResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun createUpload(): UploadClient.CreateUploadResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.post("uploads") {
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> UploadClient.CreateUploadResponseSuccess(response.headers)
        else -> UploadClient.CreateUploadResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return UploadClient.CreateUploadResponseUnknownFailure(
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
