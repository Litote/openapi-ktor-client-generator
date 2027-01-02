package clashing.names.api.client

import clashing.names.api.client.ClientConfiguration.Companion.defaultClientConfiguration
import clashing.names.api.model.Pet
import io.ktor.client.call.body
import io.ktor.client.request.`get`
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
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.io.Buffer
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient

public interface 日本Client {
  public suspend fun inJapanese(): InJapaneseResponse

  @Serializable
  public sealed class InJapaneseResponse : OperationResponse<Pet> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class InJapaneseResponseSuccess(
    override val body: Pet,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : InJapaneseResponse(),
      OperationResponseSuccess<Pet>

  @Serializable
  public data class InJapaneseResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : InJapaneseResponse(),
      OperationResponseUnknownFailure
}

public fun 日本Client(configuration: ClientConfiguration = defaultClientConfiguration): 日本Client = Default日本Client(configuration)

public class Default日本Client(
  private val configuration: ClientConfiguration = defaultClientConfiguration,
) : 日本Client {
  override suspend fun inJapanese(): 日本Client.InJapaneseResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.`get`("japanese") {
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> 日本Client.InJapaneseResponseSuccess(response.body<Pet>(), response.headers)
        else -> 日本Client.InJapaneseResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return 日本Client.InJapaneseResponseUnknownFailure(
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
