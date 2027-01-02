package schema.identifiers.api.client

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
import schema.identifiers.api.client.ClientConfiguration.Companion.defaultClientConfiguration
import schema.identifiers.api.model.Error
import schema.identifiers.api.model.Pet

public interface PetClient {
  public suspend fun getPet(): GetPetResponse

  @Serializable
  public sealed class GetPetResponse : OperationResponse<Pet> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetPetResponseSuccess(
    override val body: Pet,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetPetResponse(),
      OperationResponseSuccess<Pet>

  @Serializable
  public data class GetPetResponseFailure(
    override val body: Error,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetPetResponse(),
      OperationResponseFailure<Error>

  @Serializable
  public data class GetPetResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : GetPetResponse(),
      OperationResponseUnknownFailure
}

public fun PetClient(configuration: ClientConfiguration = defaultClientConfiguration): PetClient = DefaultPetClient(configuration)

public class DefaultPetClient(
  private val configuration: ClientConfiguration = defaultClientConfiguration,
) : PetClient {
  override suspend fun getPet(): PetClient.GetPetResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.`get`("pet") {
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> PetClient.GetPetResponseSuccess(response.body<Pet>(), response.headers)
        in 200..299 -> PetClient.GetPetResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
        in 300..399 -> PetClient.GetPetResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
        else -> PetClient.GetPetResponseFailure(response.body<Error>(), response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return PetClient.GetPetResponseUnknownFailure(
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
