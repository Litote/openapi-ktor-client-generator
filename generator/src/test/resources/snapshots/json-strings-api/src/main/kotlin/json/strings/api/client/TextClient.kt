package json.strings.api.client

import io.ktor.client.call.body
import io.ktor.client.request.`get`
import io.ktor.client.request.accept
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsChannel
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.Headers
import io.ktor.http.charset
import io.ktor.http.contentType
import io.ktor.utils.io.charsets.Charsets
import io.ktor.utils.io.core.readText
import io.ktor.utils.io.readAvailable
import json.strings.api.client.ClientConfiguration.Companion.defaultClientConfiguration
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

public interface TextClient {
  public suspend fun getGreeting(): GetGreetingResponse

  public suspend fun setGreeting(request: String): SetGreetingResponse

  public suspend fun getNote(): GetNoteResponse

  public suspend fun setNote(request: String? = null): SetNoteResponse

  public suspend fun getMotto(): GetMottoResponse

  public suspend fun setMotto(request: String, requestContentType: SetMottoRequestContentType = SetMottoRequestContentType.APPLICATION_JSON): SetMottoResponse

  public suspend fun getRaw(): GetRawResponse

  public suspend fun setRaw(request: String): SetRawResponse

  @Serializable
  public sealed class GetGreetingResponse : OperationResponse<String> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetGreetingResponseSuccess(
    override val body: String,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetGreetingResponse(),
      OperationResponseSuccess<String>

  @Serializable
  public data class GetGreetingResponseFailure(
    override val body: String,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetGreetingResponse(),
      OperationResponseFailure<String>

  @Serializable
  public data class GetGreetingResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : GetGreetingResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class SetGreetingResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class SetGreetingResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : SetGreetingResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class SetGreetingResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : SetGreetingResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class GetNoteResponse : OperationResponse<String?> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetNoteResponseSuccess(
    override val body: String?,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetNoteResponse(),
      OperationResponseSuccess<String?>

  @Serializable
  public data class GetNoteResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : GetNoteResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class SetNoteResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class SetNoteResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : SetNoteResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class SetNoteResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : SetNoteResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class GetMottoResponse : OperationResponse<String> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetMottoResponseSuccess(
    override val body: String,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetMottoResponse(),
      OperationResponseSuccess<String>

  @Serializable
  public data class GetMottoResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : GetMottoResponse(),
      OperationResponseUnknownFailure

  public enum class SetMottoRequestContentType(
    public val mediaType: String,
  ) {
    APPLICATION_JSON("application/json"),
    APPLICATION_YAML("application/yaml"),
    ;
  }

  @Serializable
  public sealed class SetMottoResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class SetMottoResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : SetMottoResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class SetMottoResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : SetMottoResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class GetRawResponse : OperationResponse<String> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetRawResponseSuccess(
    override val body: String,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetRawResponse(),
      OperationResponseSuccess<String>

  @Serializable
  public data class GetRawResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : GetRawResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class SetRawResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class SetRawResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : SetRawResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class SetRawResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : SetRawResponse(),
      OperationResponseUnknownFailure
}

public fun TextClient(configuration: ClientConfiguration = defaultClientConfiguration): TextClient = DefaultTextClient(configuration)

public class DefaultTextClient(
  private val configuration: ClientConfiguration = defaultClientConfiguration,
) : TextClient {
  override suspend fun getGreeting(): TextClient.GetGreetingResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.`get`("greeting") {
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> TextClient.GetGreetingResponseSuccess(decodeJsonString<String>(response), response.headers)
        404 -> TextClient.GetGreetingResponseFailure(decodeJsonString<String>(response), response.headers)
        else -> TextClient.GetGreetingResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return TextClient.GetGreetingResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun setGreeting(request: String): TextClient.SetGreetingResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.put("greeting") {
        setBody(configuration.json.encodeToString(request))
        contentType(ContentType.Application.Json)
      }
      receivedResponse = response
      return when (response.status.value) {
        204 -> TextClient.SetGreetingResponseSuccess(response.headers)
        else -> TextClient.SetGreetingResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return TextClient.SetGreetingResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun getNote(): TextClient.GetNoteResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.`get`("note") {
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> TextClient.GetNoteResponseSuccess(decodeJsonString<String?>(response), response.headers)
        else -> TextClient.GetNoteResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return TextClient.GetNoteResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun setNote(request: String?): TextClient.SetNoteResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.put("note") {
        if (request != null) {
          setBody(configuration.json.encodeToString(request))
          contentType(ContentType.parse("application/merge-patch+json"))
        }
      }
      receivedResponse = response
      return when (response.status.value) {
        204 -> TextClient.SetNoteResponseSuccess(response.headers)
        else -> TextClient.SetNoteResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return TextClient.SetNoteResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun getMotto(): TextClient.GetMottoResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.`get`("motto") {
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> TextClient.GetMottoResponseSuccess(decodeJsonString<String>(response), response.headers)
        else -> TextClient.GetMottoResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return TextClient.GetMottoResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun setMotto(request: String, requestContentType: TextClient.SetMottoRequestContentType): TextClient.SetMottoResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.put("motto") {
        when (requestContentType) {
          TextClient.SetMottoRequestContentType.APPLICATION_JSON -> {
            setBody(configuration.json.encodeToString(request))
            contentType(ContentType.parse("application/json"))
          }
          TextClient.SetMottoRequestContentType.APPLICATION_YAML -> {
            setBody(configuration.json.encodeToString(request))
            contentType(ContentType.parse("application/yaml"))
          }
        }
      }
      receivedResponse = response
      return when (response.status.value) {
        204 -> TextClient.SetMottoResponseSuccess(response.headers)
        else -> TextClient.SetMottoResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return TextClient.SetMottoResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun getRaw(): TextClient.GetRawResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.`get`("raw") {
        accept(ContentType.parse("text/plain"))
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> TextClient.GetRawResponseSuccess(response.body<String>(), response.headers)
        else -> TextClient.GetRawResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return TextClient.GetRawResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun setRaw(request: String): TextClient.SetRawResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.put("raw") {
        setBody(request)
        contentType(ContentType.parse("text/plain"))
      }
      receivedResponse = response
      return when (response.status.value) {
        204 -> TextClient.SetRawResponseSuccess(response.headers)
        else -> TextClient.SetRawResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return TextClient.SetRawResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  private suspend inline fun <reified T : String?> decodeJsonString(response: HttpResponse): T {
    val text = response.bodyAsText()
    val isJson = text.trimStart().startsWith('"') || (null is T && text.trim() == "null")
    return if (isJson) configuration.json.decodeFromString<T>(text) else text as T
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
