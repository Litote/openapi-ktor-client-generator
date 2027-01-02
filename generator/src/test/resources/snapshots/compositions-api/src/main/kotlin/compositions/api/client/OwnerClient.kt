package compositions.api.client

import compositions.api.client.ClientConfiguration.Companion.defaultClientConfiguration
import compositions.api.model.Level
import compositions.api.model.Owner
import io.ktor.client.call.body
import io.ktor.client.request.forms.FormDataContent
import io.ktor.client.request.post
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
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.io.Buffer
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient

public interface OwnerClient {
  public suspend fun createOwner(
    request: Owner,
    level: Level? = null,
    levels: List<Level>? = null,
  ): CreateOwnerResponse

  public suspend fun sendForm(form: SendFormForm): SendFormResponse

  @Serializable
  public sealed class CreateOwnerResponse : OperationResponse<Owner> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class CreateOwnerResponseSuccess(
    override val body: Owner,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : CreateOwnerResponse(),
      OperationResponseSuccess<Owner>

  @Serializable
  public data class CreateOwnerResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : CreateOwnerResponse(),
      OperationResponseUnknownFailure

  public data class SendFormForm(
    public val level: Level,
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
}

public fun OwnerClient(configuration: ClientConfiguration = defaultClientConfiguration): OwnerClient = DefaultOwnerClient(configuration)

public class DefaultOwnerClient(
  private val configuration: ClientConfiguration = defaultClientConfiguration,
) : OwnerClient {
  override suspend fun createOwner(
    request: Owner,
    level: Level?,
    levels: List<Level>?,
  ): OwnerClient.CreateOwnerResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.post("owners") {
        url {
          if (level != null) {
            parameters.append("level", level.serialName())
          }
          if (levels != null) {
            parameters.appendAll("levels", levels.map { it.serialName() })
          }
        }
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> OwnerClient.CreateOwnerResponseSuccess(response.body<Owner>(), response.headers)
        else -> OwnerClient.CreateOwnerResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return OwnerClient.CreateOwnerResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun sendForm(form: OwnerClient.SendFormForm): OwnerClient.SendFormResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.post("forms") {
        setBody(FormDataContent(Parameters.build {
        append("level", form.level.serialName())
        }))
      }
      receivedResponse = response
      return when (response.status.value) {
        204 -> OwnerClient.SendFormResponseSuccess(response.headers)
        else -> OwnerClient.SendFormResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return OwnerClient.SendFormResponseUnknownFailure(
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
