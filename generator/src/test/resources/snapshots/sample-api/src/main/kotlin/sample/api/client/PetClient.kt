package sample.api.client

import io.ktor.client.call.body
import io.ktor.client.request.`get`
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
import kotlin.Nothing
import kotlin.String
import kotlin.Throwable
import kotlin.Unit
import kotlin.collections.List
import kotlin.collections.Set
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.io.Buffer
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient
import kotlinx.serialization.builtins.serializer
import sample.api.client.ClientConfiguration.Companion.defaultClientConfiguration
import sample.api.model.Pet

public interface PetClient {
  /**
   * Finds Pets by status
   */
  public suspend fun getPetFindByStatusMultipleExamples(
    status: List<GetPetFindByStatusMultipleExamplesStatus>,
    test: String? = null,
    testInt: Long? = null,
  ): GetPetFindByStatusMultipleExamplesResponse

  /**
   * Finds Pets by status
   */
  public suspend fun getPetFindByStatusSingleExample(status: List<GetPetFindByStatusSingleExampleStatus>): GetPetFindByStatusSingleExampleResponse

  /**
   * Add a new pet to the store
   */
  public suspend fun addPet(request: Pet): AddPetResponse

  @Serializable
  public enum class GetPetFindByStatusMultipleExamplesStatus {
    @SerialName("available")
    AVAILABLE,
    @SerialName("pending")
    PENDING,
    @SerialName("sold")
    SOLD,
    ;

    public fun serialName(): String = GetPetFindByStatusMultipleExamplesStatus.serializer().descriptor.getElementName(this.ordinal)
  }

  @Serializable
  public enum class GetPetFindByStatusSingleExampleStatus {
    @SerialName("available")
    AVAILABLE,
    @SerialName("pending")
    PENDING,
    @SerialName("sold")
    SOLD,
    ;

    public fun serialName(): String = GetPetFindByStatusSingleExampleStatus.serializer().descriptor.getElementName(this.ordinal)
  }

  @Serializable
  public sealed class GetPetFindByStatusMultipleExamplesResponse : OperationResponse<List<Pet>> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetPetFindByStatusMultipleExamplesResponseSuccess(
    override val body: List<Pet>,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetPetFindByStatusMultipleExamplesResponse(),
      OperationResponseSuccess<List<Pet>>

  @Serializable
  public data class GetPetFindByStatusMultipleExamplesResponseFailure(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetPetFindByStatusMultipleExamplesResponse(),
      OperationResponseFailure<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class GetPetFindByStatusMultipleExamplesResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : GetPetFindByStatusMultipleExamplesResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class GetPetFindByStatusSingleExampleResponse : OperationResponse<List<Pet>> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetPetFindByStatusSingleExampleResponseSuccess(
    override val body: List<Pet>,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetPetFindByStatusSingleExampleResponse(),
      OperationResponseSuccess<List<Pet>>

  @Serializable
  public data class GetPetFindByStatusSingleExampleResponseFailure(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetPetFindByStatusSingleExampleResponse(),
      OperationResponseFailure<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class GetPetFindByStatusSingleExampleResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : GetPetFindByStatusSingleExampleResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class AddPetResponse : OperationResponse<Nothing> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class AddPetResponseFailure(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : AddPetResponse(),
      OperationResponseFailure<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class AddPetResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : AddPetResponse(),
      OperationResponseUnknownFailure
}

public fun PetClient(configuration: ClientConfiguration = defaultClientConfiguration): PetClient = DefaultPetClient(configuration)

public class DefaultPetClient(
  private val configuration: ClientConfiguration = defaultClientConfiguration,
) : PetClient {
  override suspend fun getPetFindByStatusMultipleExamples(
    status: List<PetClient.GetPetFindByStatusMultipleExamplesStatus>,
    test: String?,
    testInt: Long?,
  ): PetClient.GetPetFindByStatusMultipleExamplesResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.`get`("pet/findByStatus/MultipleExamples") {
        url {
          parameters.appendAll("status", status.map { it.serialName() })
          if (test != null) {
            parameters.append("test", test)
          }
          if (testInt != null) {
            parameters.append("testInt", testInt.toString())
          }
        }
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> PetClient.GetPetFindByStatusMultipleExamplesResponseSuccess(response.body<List<Pet>>(), response.headers)
        400 -> PetClient.GetPetFindByStatusMultipleExamplesResponseFailure(response.headers)
        else -> PetClient.GetPetFindByStatusMultipleExamplesResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return PetClient.GetPetFindByStatusMultipleExamplesResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun getPetFindByStatusSingleExample(status: List<PetClient.GetPetFindByStatusSingleExampleStatus>): PetClient.GetPetFindByStatusSingleExampleResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.`get`("pet/findByStatus/singleExample") {
        url {
          parameters.appendAll("status", status.map { it.serialName() })
        }
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> PetClient.GetPetFindByStatusSingleExampleResponseSuccess(response.body<List<Pet>>(), response.headers)
        400 -> PetClient.GetPetFindByStatusSingleExampleResponseFailure(response.headers)
        else -> PetClient.GetPetFindByStatusSingleExampleResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return PetClient.GetPetFindByStatusSingleExampleResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun addPet(request: Pet): PetClient.AddPetResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.post("pet") {
        configuration.authenticate(this, API_KEY_HEADER_OR_API_KEY_QUERY_PARAM_SECURITY)
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      receivedResponse = response
      return when (response.status.value) {
        405 -> PetClient.AddPetResponseFailure(response.headers)
        else -> PetClient.AddPetResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return PetClient.AddPetResponseUnknownFailure(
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
