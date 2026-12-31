package json.strings.api.client

import io.ktor.client.call.body
import io.ktor.client.request.`get`
import io.ktor.client.request.accept
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.Headers
import io.ktor.http.contentType
import json.strings.api.client.ClientConfiguration.Companion.defaultClientConfiguration
import kotlin.Int
import kotlin.String
import kotlin.Unit
import kotlin.coroutines.cancellation.CancellationException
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
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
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
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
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
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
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
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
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
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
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
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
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
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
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
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : SetRawResponse(),
      OperationResponseUnknownFailure
}

public fun TextClient(configuration: ClientConfiguration = defaultClientConfiguration): TextClient = DefaultTextClient(configuration)

public class DefaultTextClient(
  private val configuration: ClientConfiguration = defaultClientConfiguration,
) : TextClient {
  override suspend fun getGreeting(): TextClient.GetGreetingResponse {
    try {
      val response = configuration.client.`get`("greeting") {
      }
      return when (response.status.value) {
        200 -> TextClient.GetGreetingResponseSuccess(decodeJsonString<String>(response), response.headers)
        404 -> TextClient.GetGreetingResponseFailure(decodeJsonString<String>(response), response.headers)
        else -> TextClient.GetGreetingResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return TextClient.GetGreetingResponseUnknownFailure(500)
    }
  }

  override suspend fun setGreeting(request: String): TextClient.SetGreetingResponse {
    try {
      val response = configuration.client.put("greeting") {
        setBody(configuration.json.encodeToString(request))
        contentType(ContentType.Application.Json)
      }
      return when (response.status.value) {
        204 -> TextClient.SetGreetingResponseSuccess(response.headers)
        else -> TextClient.SetGreetingResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return TextClient.SetGreetingResponseUnknownFailure(500)
    }
  }

  override suspend fun getNote(): TextClient.GetNoteResponse {
    try {
      val response = configuration.client.`get`("note") {
      }
      return when (response.status.value) {
        200 -> TextClient.GetNoteResponseSuccess(decodeJsonString<String?>(response), response.headers)
        else -> TextClient.GetNoteResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return TextClient.GetNoteResponseUnknownFailure(500)
    }
  }

  override suspend fun setNote(request: String?): TextClient.SetNoteResponse {
    try {
      val response = configuration.client.put("note") {
        if (request != null) {
          setBody(configuration.json.encodeToString(request))
          contentType(ContentType.parse("application/merge-patch+json"))
        }
      }
      return when (response.status.value) {
        204 -> TextClient.SetNoteResponseSuccess(response.headers)
        else -> TextClient.SetNoteResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return TextClient.SetNoteResponseUnknownFailure(500)
    }
  }

  override suspend fun getMotto(): TextClient.GetMottoResponse {
    try {
      val response = configuration.client.`get`("motto") {
      }
      return when (response.status.value) {
        200 -> TextClient.GetMottoResponseSuccess(decodeJsonString<String>(response), response.headers)
        else -> TextClient.GetMottoResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return TextClient.GetMottoResponseUnknownFailure(500)
    }
  }

  override suspend fun setMotto(request: String, requestContentType: TextClient.SetMottoRequestContentType): TextClient.SetMottoResponse {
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
      return when (response.status.value) {
        204 -> TextClient.SetMottoResponseSuccess(response.headers)
        else -> TextClient.SetMottoResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return TextClient.SetMottoResponseUnknownFailure(500)
    }
  }

  override suspend fun getRaw(): TextClient.GetRawResponse {
    try {
      val response = configuration.client.`get`("raw") {
        accept(ContentType.parse("text/plain"))
      }
      return when (response.status.value) {
        200 -> TextClient.GetRawResponseSuccess(response.body<String>(), response.headers)
        else -> TextClient.GetRawResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return TextClient.GetRawResponseUnknownFailure(500)
    }
  }

  override suspend fun setRaw(request: String): TextClient.SetRawResponse {
    try {
      val response = configuration.client.put("raw") {
        setBody(request)
        contentType(ContentType.parse("text/plain"))
      }
      return when (response.status.value) {
        204 -> TextClient.SetRawResponseSuccess(response.headers)
        else -> TextClient.SetRawResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return TextClient.SetRawResponseUnknownFailure(500)
    }
  }

  private suspend inline fun <reified T : String?> decodeJsonString(response: HttpResponse): T {
    val text = response.bodyAsText()
    val isJson = text.trimStart().startsWith('"') || (null is T && text.trim() == "null")
    return if (isJson) configuration.json.decodeFromString<T>(text) else text as T
  }
}
