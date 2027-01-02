package ignored.elements.api.client

import ignored.elements.api.client.ClientConfiguration.Companion.defaultClientConfiguration
import ignored.elements.api.model.ClosedSettings
import ignored.elements.api.model.Settings
import io.ktor.client.call.body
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
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.io.Buffer
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient

public interface SettingClient {
  public suspend fun createSettings(request: Settings): CreateSettingsResponse

  @Serializable
  public sealed class CreateSettingsResponse : OperationResponse<ClosedSettings> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class CreateSettingsResponseSuccess(
    override val body: ClosedSettings,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : CreateSettingsResponse(),
      OperationResponseSuccess<ClosedSettings>

  @Serializable
  public data class CreateSettingsResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : CreateSettingsResponse(),
      OperationResponseUnknownFailure
}

public fun SettingClient(configuration: ClientConfiguration = defaultClientConfiguration): SettingClient = DefaultSettingClient(configuration)

public class DefaultSettingClient(
  private val configuration: ClientConfiguration = defaultClientConfiguration,
) : SettingClient {
  override suspend fun createSettings(request: Settings): SettingClient.CreateSettingsResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.post("settings") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> SettingClient.CreateSettingsResponseSuccess(response.body<ClosedSettings>(), response.headers)
        else -> SettingClient.CreateSettingsResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return SettingClient.CreateSettingsResponseUnknownFailure(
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
