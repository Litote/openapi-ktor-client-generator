package sample.api.client

import io.ktor.client.call.body
import io.ktor.client.request.`get`
import io.ktor.http.Headers
import kotlin.Int
import kotlin.collections.List
import kotlin.collections.Set
import kotlin.coroutines.cancellation.CancellationException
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
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetVehiclesResponse(),
      OperationResponseUnknownFailure
}

public fun Client(configuration: ClientConfiguration = defaultClientConfiguration): Client = DefaultClient(configuration)

public class DefaultClient(
  private val configuration: ClientConfiguration = defaultClientConfiguration,
) : Client {
  override suspend fun getVehicles(): Client.GetVehiclesResponse {
    try {
      val response = configuration.client.`get`("vehicles") {
        configuration.authenticate(this, API_KEY_HEADER_OR_API_KEY_QUERY_PARAM_SECURITY)
      }
      return when (response.status.value) {
        200 -> Client.GetVehiclesResponseSuccess(response.body<List<Vehicle>>(), response.headers)
        else -> Client.GetVehiclesResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return Client.GetVehiclesResponseUnknownFailure(500)
    }
  }

  private companion object {
    private val API_KEY_HEADER_OR_API_KEY_QUERY_PARAM_SECURITY:
        List<Set<ClientConfiguration.SecurityScheme>> =
        listOf(setOf(ClientConfiguration.SecurityScheme.API_KEY_HEADER), setOf(ClientConfiguration.SecurityScheme.API_KEY_QUERY_PARAM))
  }
}
