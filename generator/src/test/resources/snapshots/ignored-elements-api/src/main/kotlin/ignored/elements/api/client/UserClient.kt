package ignored.elements.api.client

import ignored.elements.api.client.ClientConfiguration.Companion.defaultClientConfiguration
import io.ktor.client.request.`get`
import io.ktor.client.request.cookie
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsChannel
import io.ktor.http.Headers
import io.ktor.http.charset
import io.ktor.http.encodeURLPathPart
import io.ktor.utils.io.charsets.Charsets
import io.ktor.utils.io.core.readText
import io.ktor.utils.io.readAvailable
import kotlin.Exception
import kotlin.Int
import kotlin.Long
import kotlin.String
import kotlin.Throwable
import kotlin.Unit
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.io.Buffer
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient
import kotlinx.serialization.builtins.serializer
import io.ktor.client.request.`header` as setHeader

public interface UserClient {
  public suspend fun getUser(
    id: String,
    idQuery: Long? = null,
    idHeader: String? = null,
    idHeader2: String? = null,
    idCookie: String? = null,
  ): GetUserResponse

  public suspend fun listItems(
    kind: Kind,
    kindQuery: KindQuery? = KindQuery.LARGE,
    userId: String? = null,
    userIdQuery: String? = null,
  ): ListItemsResponse

  @Serializable
  public enum class Kind {
    @SerialName("person")
    PERSON,
    @SerialName("robot")
    ROBOT,
    ;

    public fun serialName(): String = Kind.serializer().descriptor.getElementName(this.ordinal)
  }

  @Serializable
  public enum class KindQuery {
    @SerialName("small")
    SMALL,
    @SerialName("large")
    LARGE,
    ;

    public fun serialName(): String = KindQuery.serializer().descriptor.getElementName(this.ordinal)
  }

  @Serializable
  public sealed class GetUserResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetUserResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetUserResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class GetUserResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : GetUserResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class ListItemsResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class ListItemsResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : ListItemsResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class ListItemsResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : ListItemsResponse(),
      OperationResponseUnknownFailure
}

public fun UserClient(configuration: ClientConfiguration = defaultClientConfiguration): UserClient = DefaultUserClient(configuration)

public class DefaultUserClient(
  private val configuration: ClientConfiguration = defaultClientConfiguration,
) : UserClient {
  override suspend fun getUser(
    id: String,
    idQuery: Long?,
    idHeader: String?,
    idHeader2: String?,
    idCookie: String?,
  ): UserClient.GetUserResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.`get`("users/{id}".replace("/{id}", "/${id.encodeURLPathPart()}")) {
        if (idHeader2 != null) {
          setHeader("id", idHeader2)
        }
        if (idCookie != null) {
          cookie("id", idCookie)
        }
        url {
          if (idQuery != null) {
            parameters.append("id", idQuery.toString())
          }
          if (idHeader != null) {
            parameters.append("idHeader", idHeader)
          }
        }
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> UserClient.GetUserResponseSuccess(response.headers)
        else -> UserClient.GetUserResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return UserClient.GetUserResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun listItems(
    kind: UserClient.Kind,
    kindQuery: UserClient.KindQuery?,
    userId: String?,
    userIdQuery: String?,
  ): UserClient.ListItemsResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.`get`("users/{kind}/items".replace("/{kind}", "/${kind.serialName().encodeURLPathPart()}")) {
        url {
          if (kindQuery != null) {
            parameters.append("kind", kindQuery.serialName())
          }
          if (userId != null) {
            parameters.append("user_id", userId)
          }
          if (userIdQuery != null) {
            parameters.append("userId", userIdQuery)
          }
        }
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> UserClient.ListItemsResponseSuccess(response.headers)
        else -> UserClient.ListItemsResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return UserClient.ListItemsResponseUnknownFailure(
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
