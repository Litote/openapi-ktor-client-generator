package range.response.api.client

import io.ktor.client.call.body
import io.ktor.client.request.`get`
import io.ktor.client.request.delete
import io.ktor.client.request.post
import io.ktor.client.request.put
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsChannel
import io.ktor.http.Headers
import io.ktor.http.charset
import io.ktor.http.encodeURLPathPart
import io.ktor.utils.io.charsets.Charsets
import io.ktor.utils.io.core.readText
import io.ktor.utils.io.readAvailable
import kotlin.Any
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
import range.response.api.client.ClientConfiguration.Companion.defaultClientConfiguration
import range.response.api.model.Error
import range.response.api.model.NotFound
import range.response.api.model.Pet
import range.response.api.model.ServerError

public interface PetClient {
  public suspend fun archivePet(id: String): ArchivePetResponse

  public suspend fun deletePhoto(id: String): DeletePhotoResponse

  public suspend fun listPets(): ListPetsResponse

  public suspend fun getPet(id: String): GetPetResponse

  public suspend fun updatePet(id: String): UpdatePetResponse

  public suspend fun deletePet(id: String): DeletePetResponse

  public suspend fun getPetStatus(id: String): GetPetStatusResponse

  @Serializable
  public sealed class ArchivePetResponse : OperationResponse<Any?> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class ArchivePetResponseSuccess200(
    override val body: Pet,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : ArchivePetResponse(),
      OperationResponseSuccess<Any?>

  @Serializable
  public data class ArchivePetResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : ArchivePetResponse(),
      OperationResponseSuccess<Any?> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class ArchivePetResponseFailure304(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : ArchivePetResponse(),
      OperationResponseFailure<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class ArchivePetResponseFailure(
    override val body: NotFound,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : ArchivePetResponse(),
      OperationResponseFailure<NotFound>

  @Serializable
  public data class ArchivePetResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : ArchivePetResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class DeletePhotoResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class DeletePhotoResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : DeletePhotoResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit

    public val xTrace: String?
      get() = headers["X-Trace"]
  }

  @Serializable
  public data class DeletePhotoResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : DeletePhotoResponse(),
      OperationResponseUnknownFailure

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
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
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
  public data class GetPetResponseFailureDefault(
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
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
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
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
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
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : DeletePetResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class GetPetStatusResponse : OperationResponse<Any?> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetPetStatusResponseSuccess200(
    override val body: Pet,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetPetStatusResponse(),
      OperationResponseSuccess<Any?>

  @Serializable
  public data class GetPetStatusResponseFailure404(
    override val body: NotFound,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetPetStatusResponse(),
      OperationResponseFailure<NotFound>

  @Serializable
  public data class GetPetStatusResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetPetStatusResponse(),
      OperationResponseSuccess<Any?> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class GetPetStatusResponseFailure(
    override val body: Error,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetPetStatusResponse(),
      OperationResponseFailure<Error>

  @Serializable
  public data class GetPetStatusResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : GetPetStatusResponse(),
      OperationResponseUnknownFailure
}

public fun PetClient(configuration: ClientConfiguration = defaultClientConfiguration): PetClient = DefaultPetClient(configuration)

public class DefaultPetClient(
  private val configuration: ClientConfiguration = defaultClientConfiguration,
) : PetClient {
  override suspend fun archivePet(id: String): PetClient.ArchivePetResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.post("pets/{id}/archive".replace("/{id}", "/${id.encodeURLPathPart()}")) {
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> PetClient.ArchivePetResponseSuccess200(response.body<Pet>(), response.headers)
        204 -> PetClient.ArchivePetResponseSuccess(response.headers)
        304 -> PetClient.ArchivePetResponseFailure304(response.headers)
        404 -> PetClient.ArchivePetResponseFailure(response.body<NotFound>(), response.headers)
        else -> PetClient.ArchivePetResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return PetClient.ArchivePetResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun deletePhoto(id: String): PetClient.DeletePhotoResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.delete("pets/{id}/photo".replace("/{id}", "/${id.encodeURLPathPart()}")) {
      }
      receivedResponse = response
      return when (response.status.value) {
        204, 205 -> PetClient.DeletePhotoResponseSuccess(response.headers)
        else -> PetClient.DeletePhotoResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return PetClient.DeletePhotoResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun listPets(): PetClient.ListPetsResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.`get`("pets") {
      }
      receivedResponse = response
      return when (response.status.value) {
        in 200..299 -> PetClient.ListPetsResponseSuccess(response.body<List<Pet>>(), response.headers)
        else -> PetClient.ListPetsResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return PetClient.ListPetsResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun getPet(id: String): PetClient.GetPetResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.`get`("pets/{id}".replace("/{id}", "/${id.encodeURLPathPart()}")) {
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> PetClient.GetPetResponseSuccess(response.body<Pet>(), response.headers)
        404 -> PetClient.GetPetResponseFailure404(response.body<NotFound>(), response.headers)
        in 400..499 -> PetClient.GetPetResponseFailureDefault(response.body<Error>(), response.headers)
        in 500..599 -> PetClient.GetPetResponseFailure(response.body<ServerError>(), response.headers)
        in 200..299 -> PetClient.GetPetResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
        in 300..399 -> PetClient.GetPetResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
        else -> PetClient.GetPetResponseFailureDefault(response.body<Error>(), response.headers)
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

  override suspend fun updatePet(id: String): PetClient.UpdatePetResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.put("pets/{id}".replace("/{id}", "/${id.encodeURLPathPart()}")) {
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> PetClient.UpdatePetResponseSuccess(response.body<PetClient.UpdatePetResponse200Body>(), response.headers)
        in 400..499 -> PetClient.UpdatePetResponseFailure(response.body<PetClient.UpdatePetResponse4XXBody>(), response.headers)
        else -> PetClient.UpdatePetResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return PetClient.UpdatePetResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun deletePet(id: String): PetClient.DeletePetResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.delete("pets/{id}".replace("/{id}", "/${id.encodeURLPathPart()}")) {
      }
      receivedResponse = response
      return when (response.status.value) {
        in 200..299 -> PetClient.DeletePetResponseSuccess(response.headers)
        in 300..399 -> PetClient.DeletePetResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
        else -> PetClient.DeletePetResponseFailure(response.body<Error>(), response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return PetClient.DeletePetResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun getPetStatus(id: String): PetClient.GetPetStatusResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.`get`("pets/{id}/status".replace("/{id}", "/${id.encodeURLPathPart()}")) {
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> PetClient.GetPetStatusResponseSuccess200(response.body<Pet>(), response.headers)
        404 -> PetClient.GetPetStatusResponseFailure404(response.body<NotFound>(), response.headers)
        in 200..299 -> PetClient.GetPetStatusResponseSuccess(response.headers)
        in 300..399 -> PetClient.GetPetStatusResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
        else -> PetClient.GetPetStatusResponseFailure(response.body<Error>(), response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return PetClient.GetPetStatusResponseUnknownFailure(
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
