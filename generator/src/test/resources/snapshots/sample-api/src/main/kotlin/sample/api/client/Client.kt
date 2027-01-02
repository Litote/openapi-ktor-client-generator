package sample.api.client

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
import kotlin.collections.List
import kotlin.collections.Set
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.io.Buffer
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient
import sample.api.client.ClientConfiguration.Companion.defaultClientConfiguration
import sample.api.model.Vehicle

public interface Client {
  /**
   * Get all vehicles
   */
  public suspend fun getVehicles(): GetVehiclesResponse

  @Serializable
  public sealed class GetVehiclesResponse : OperationResponse<List<Vehicle>> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetVehiclesResponseSuccess(
    override val body: List<Vehicle>,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetVehiclesResponse(),
      OperationResponseSuccess<List<Vehicle>>

  @Serializable
  public data class GetVehiclesResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : GetVehiclesResponse(),
      OperationResponseUnknownFailure
}

public fun Client(configuration: ClientConfiguration = defaultClientConfiguration): Client = DefaultClient(configuration)

public class DefaultClient(
  private val configuration: ClientConfiguration = defaultClientConfiguration,
) : Client {
  override suspend fun getVehicles(): Client.GetVehiclesResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.`get`("vehicles") {
        configuration.authenticate(this, API_KEY_HEADER_OR_API_KEY_QUERY_PARAM_SECURITY)
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> Client.GetVehiclesResponseSuccess(response.body<List<Vehicle>>(), response.headers)
        else -> Client.GetVehiclesResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return Client.GetVehiclesResponseUnknownFailure(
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

  private companion object {
    private val API_KEY_HEADER_OR_API_KEY_QUERY_PARAM_SECURITY:
        List<Set<ClientConfiguration.SecurityScheme>> =
        listOf(setOf(ClientConfiguration.SecurityScheme.API_KEY_HEADER), setOf(ClientConfiguration.SecurityScheme.API_KEY_QUERY_PARAM))
  }
}
