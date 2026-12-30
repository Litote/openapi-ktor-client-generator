package shared.one.of.api.client

import io.ktor.client.call.body
import io.ktor.client.request.post
import io.ktor.http.Headers
import kotlin.Int
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient
import shared.one.of.api.client.ClientConfiguration.Companion.defaultClientConfiguration
import shared.one.of.api.model.CreateDmResponse

public interface DmClient {
  public suspend fun createDm(): CreateDmResponse

  @Serializable
  public sealed class CreateDmResponse : OperationResponse<shared.one.of.api.model.CreateDmResponse> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class CreateDmResponseSuccess(
    override val body: shared.one.of.api.model.CreateDmResponse,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : CreateDmResponse(),
      OperationResponseSuccess<shared.one.of.api.model.CreateDmResponse>

  @Serializable
  public data class CreateDmResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : CreateDmResponse(),
      OperationResponseUnknownFailure
}

public fun DmClient(configuration: ClientConfiguration = defaultClientConfiguration): DmClient = DefaultDmClient(configuration)

public class DefaultDmClient(
  private val configuration: ClientConfiguration = defaultClientConfiguration,
) : DmClient {
  override suspend fun createDm(): DmClient.CreateDmResponse {
    try {
      val response = configuration.client.post("dms") {
      }
      return when (response.status.value) {
        200 -> DmClient.CreateDmResponseSuccess(response.body<CreateDmResponse>(), response.headers)
        else -> DmClient.CreateDmResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return DmClient.CreateDmResponseUnknownFailure(500)
    }
  }
}
