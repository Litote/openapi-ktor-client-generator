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

public interface UserClient {
  public suspend fun users0(): Users0Response

  public suspend fun both(): BothResponse

  public suspend fun users1(): Users1Response

  public suspend fun users2(): Users2Response

  public suspend fun users3(): Users3Response

  @Serializable
  public sealed class Users0Response : OperationResponse<Pet> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class Users0ResponseSuccess(
    override val body: Pet,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : Users0Response(),
      OperationResponseSuccess<Pet>

  @Serializable
  public data class Users0ResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : Users0Response(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class BothResponse : OperationResponse<Pet> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class BothResponseSuccess(
    override val body: Pet,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : BothResponse(),
      OperationResponseSuccess<Pet>

  @Serializable
  public data class BothResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : BothResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class Users1Response : OperationResponse<Pet> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class Users1ResponseSuccess(
    override val body: Pet,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : Users1Response(),
      OperationResponseSuccess<Pet>

  @Serializable
  public data class Users1ResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : Users1Response(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class Users2Response : OperationResponse<Pet> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class Users2ResponseSuccess(
    override val body: Pet,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : Users2Response(),
      OperationResponseSuccess<Pet>

  @Serializable
  public data class Users2ResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : Users2Response(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class Users3Response : OperationResponse<Pet> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class Users3ResponseSuccess(
    override val body: Pet,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : Users3Response(),
      OperationResponseSuccess<Pet>

  @Serializable
  public data class Users3ResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : Users3Response(),
      OperationResponseUnknownFailure
}

public fun UserClient(configuration: ClientConfiguration = defaultClientConfiguration): UserClient = DefaultUserClient(configuration)

public class DefaultUserClient(
  private val configuration: ClientConfiguration = defaultClientConfiguration,
) : UserClient {
  override suspend fun users0(): UserClient.Users0Response {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.`get`("users0") {
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> UserClient.Users0ResponseSuccess(response.body<Pet>(), response.headers)
        else -> UserClient.Users0ResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return UserClient.Users0ResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun both(): UserClient.BothResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.`get`("both") {
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> UserClient.BothResponseSuccess(response.body<Pet>(), response.headers)
        else -> UserClient.BothResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return UserClient.BothResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun users1(): UserClient.Users1Response {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.`get`("users1") {
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> UserClient.Users1ResponseSuccess(response.body<Pet>(), response.headers)
        else -> UserClient.Users1ResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return UserClient.Users1ResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun users2(): UserClient.Users2Response {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.`get`("users2") {
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> UserClient.Users2ResponseSuccess(response.body<Pet>(), response.headers)
        else -> UserClient.Users2ResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return UserClient.Users2ResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun users3(): UserClient.Users3Response {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.`get`("users3") {
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> UserClient.Users3ResponseSuccess(response.body<Pet>(), response.headers)
        else -> UserClient.Users3ResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return UserClient.Users3ResponseUnknownFailure(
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
