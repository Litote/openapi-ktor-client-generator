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

public interface Default2Client {
  public suspend fun inDefault(): InDefaultResponse

  @Serializable
  public sealed class InDefaultResponse : OperationResponse<Pet> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class InDefaultResponseSuccess(
    override val body: Pet,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : InDefaultResponse(),
      OperationResponseSuccess<Pet>

  @Serializable
  public data class InDefaultResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : InDefaultResponse(),
      OperationResponseUnknownFailure
}

public fun Default2Client(configuration: ClientConfiguration = defaultClientConfiguration): Default2Client = DefaultDefault2Client(configuration)

public class DefaultDefault2Client(
  private val configuration: ClientConfiguration = defaultClientConfiguration,
) : Default2Client {
  override suspend fun inDefault(): Default2Client.InDefaultResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.`get`("default") {
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> Default2Client.InDefaultResponseSuccess(response.body<Pet>(), response.headers)
        else -> Default2Client.InDefaultResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return Default2Client.InDefaultResponseUnknownFailure(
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
