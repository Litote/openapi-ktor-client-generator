package range.response.api.client

import io.ktor.client.call.body
import io.ktor.client.request.`get`
import io.ktor.client.request.delete
import io.ktor.client.request.put
import io.ktor.http.Headers
import io.ktor.http.encodeURLPathPart
import kotlin.Int
import kotlin.String
import kotlin.Unit
import kotlin.collections.List
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient
import range.response.api.client.ClientConfiguration.Companion.defaultClientConfiguration
import range.response.api.model.Error
import range.response.api.model.NotFound
import range.response.api.model.Pet
import range.response.api.model.ServerError

public interface PetClient {
  public suspend fun listPets(): ListPetsResponse

  public suspend fun getPet(id: String): GetPetResponse

  public suspend fun updatePet(id: String): UpdatePetResponse

  public suspend fun deletePet(id: String): DeletePetResponse

  @Serializable
  public sealed class ListPetsResponse : OperationResponse<List<Pet>> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class ListPetsResponseSuccess(
    override val body: List<Pet>,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : ListPetsResponse(),
      OperationResponseSuccess<List<Pet>>

  @Serializable
  public data class ListPetsResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : ListPetsResponse(),
      OperationResponseUnknownFailure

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
  public data class GetPetResponseFailure404(
    override val body: NotFound,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetPetResponse(),
      OperationResponseFailure<NotFound>

  @Serializable
  public data class GetPetResponseFailure4XX(
    override val body: Error,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetPetResponse(),
      OperationResponseFailure<Error>

  @Serializable
  public data class GetPetResponseFailure(
    override val body: ServerError,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetPetResponse(),
      OperationResponseFailure<ServerError> {
    public val retryAfter: Int?
      get() = headers["Retry-After"]?.toIntOrNull()
  }

  @Serializable
  public data class GetPetResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetPetResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public data class UpdatePetResponse200Body(
    public val id: String? = null,
  )

  @Serializable
  public data class UpdatePetResponse4XXBody(
    public val reason: String? = null,
  )

  @Serializable
  public sealed class UpdatePetResponse : OperationResponse<UpdatePetResponse200Body> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class UpdatePetResponseSuccess(
    override val body: UpdatePetResponse200Body,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : UpdatePetResponse(),
      OperationResponseSuccess<UpdatePetResponse200Body>

  @Serializable
  public data class UpdatePetResponseFailure(
    override val body: UpdatePetResponse4XXBody,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : UpdatePetResponse(),
      OperationResponseFailure<UpdatePetResponse4XXBody>

  @Serializable
  public data class UpdatePetResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : UpdatePetResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class DeletePetResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class DeletePetResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : DeletePetResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class DeletePetResponseFailure(
    override val body: Error,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : DeletePetResponse(),
      OperationResponseFailure<Error>

  @Serializable
  public data class DeletePetResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : DeletePetResponse(),
      OperationResponseUnknownFailure
}

public fun PetClient(configuration: ClientConfiguration = defaultClientConfiguration): PetClient = DefaultPetClient(configuration)

public class DefaultPetClient(
  private val configuration: ClientConfiguration = defaultClientConfiguration,
) : PetClient {
  override suspend fun listPets(): PetClient.ListPetsResponse {
    try {
      val response = configuration.client.`get`("pets") {
      }
      return when (response.status.value) {
        in 200..299 -> PetClient.ListPetsResponseSuccess(response.body<List<Pet>>(), response.headers)
        else -> PetClient.ListPetsResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return PetClient.ListPetsResponseUnknownFailure(500)
    }
  }

  override suspend fun getPet(id: String): PetClient.GetPetResponse {
    try {
      val response = configuration.client.`get`("pets/{id}".replace("/{id}", "/${id.encodeURLPathPart()}")) {
      }
      return when (response.status.value) {
        200 -> PetClient.GetPetResponseSuccess(response.body<Pet>(), response.headers)
        404 -> PetClient.GetPetResponseFailure404(response.body<NotFound>(), response.headers)
        in 400..499 -> PetClient.GetPetResponseFailure4XX(response.body<Error>(), response.headers)
        in 500..599 -> PetClient.GetPetResponseFailure(response.body<ServerError>(), response.headers)
        in 200..299 -> PetClient.GetPetResponseUnknownFailure(response.status.value, response.headers)
        else -> PetClient.GetPetResponseFailure4XX(response.body<Error>(), response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return PetClient.GetPetResponseUnknownFailure(500)
    }
  }

  override suspend fun updatePet(id: String): PetClient.UpdatePetResponse {
    try {
      val response = configuration.client.put("pets/{id}".replace("/{id}", "/${id.encodeURLPathPart()}")) {
      }
      return when (response.status.value) {
        200 -> PetClient.UpdatePetResponseSuccess(response.body<PetClient.UpdatePetResponse200Body>(), response.headers)
        in 400..499 -> PetClient.UpdatePetResponseFailure(response.body<PetClient.UpdatePetResponse4XXBody>(), response.headers)
        else -> PetClient.UpdatePetResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return PetClient.UpdatePetResponseUnknownFailure(500)
    }
  }

  override suspend fun deletePet(id: String): PetClient.DeletePetResponse {
    try {
      val response = configuration.client.delete("pets/{id}".replace("/{id}", "/${id.encodeURLPathPart()}")) {
      }
      return when (response.status.value) {
        in 200..299 -> PetClient.DeletePetResponseSuccess(response.headers)
        else -> PetClient.DeletePetResponseFailure(response.body<Error>(), response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return PetClient.DeletePetResponseUnknownFailure(500)
    }
  }
}
