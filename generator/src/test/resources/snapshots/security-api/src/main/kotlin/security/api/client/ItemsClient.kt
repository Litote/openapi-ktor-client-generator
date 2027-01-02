package security.api.client

import io.ktor.client.call.body
import io.ktor.client.plugins.sse.ClientSSESession
import io.ktor.client.plugins.sse.sse
import io.ktor.client.request.`get`
import io.ktor.client.request.post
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
import kotlin.Unit
import kotlin.collections.List
import kotlin.collections.Set
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.io.Buffer
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient
import security.api.client.ClientConfiguration.Companion.defaultClientConfiguration
import io.ktor.client.request.`header` as setHeader

public interface ItemsClient {
  /**
   * Inherits the root security
   */
  public suspend fun listItems(): ListItemsResponse

  /**
   * An API key in a header and a cookie, or HTTP Basic
   */
  public suspend fun createItem(): CreateItemResponse

  /**
   * No authentication
   */
  public suspend fun getPublic(): GetPublicResponse

  /**
   * Optional OAuth 2 authentication
   */
  public suspend fun getOptional(): GetOptionalResponse

  /**
   * OpenID Connect or an API key in the query
   */
  public suspend fun getOidc(): GetOidcResponse

  /**
   * Unsupported HTTP Digest authentication
   */
  public suspend fun getDigest(): GetDigestResponse

  /**
   * A scheme whose name clashes with a ClientConfiguration parameter
   */
  public suspend fun getClient(): GetClientResponse

  /**
   * An Authorization header parameter, and the root security
   */
  public suspend fun getWithHeader(authorization: String? = null): GetWithHeaderResponse

  /**
   * Server-sent events with the root security
   */
  public suspend fun streamEvents(block: suspend ClientSSESession.() -> Unit)

  @Serializable
  public sealed class ListItemsResponse : OperationResponse<List<String>> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class ListItemsResponseSuccess(
    override val body: List<String>,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : ListItemsResponse(),
      OperationResponseSuccess<List<String>>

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

  @Serializable
  public sealed class CreateItemResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class CreateItemResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : CreateItemResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class CreateItemResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : CreateItemResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class GetPublicResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetPublicResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetPublicResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class GetPublicResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : GetPublicResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class GetOptionalResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetOptionalResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetOptionalResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class GetOptionalResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : GetOptionalResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class GetOidcResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetOidcResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetOidcResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class GetOidcResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : GetOidcResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class GetDigestResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetDigestResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetDigestResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class GetDigestResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : GetDigestResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class GetClientResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetClientResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetClientResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class GetClientResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : GetClientResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class GetWithHeaderResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetWithHeaderResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetWithHeaderResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class GetWithHeaderResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : GetWithHeaderResponse(),
      OperationResponseUnknownFailure
}

public fun ItemsClient(configuration: ClientConfiguration = defaultClientConfiguration): ItemsClient = DefaultItemsClient(configuration)

public class DefaultItemsClient(
  private val configuration: ClientConfiguration = defaultClientConfiguration,
) : ItemsClient {
  override suspend fun listItems(): ItemsClient.ListItemsResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.`get`("items") {
        configuration.authenticate(this, BEARER_SECURITY)
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> ItemsClient.ListItemsResponseSuccess(response.body<List<String>>(), response.headers)
        else -> ItemsClient.ListItemsResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ItemsClient.ListItemsResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun createItem(): ItemsClient.CreateItemResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.post("items") {
        configuration.authenticate(this, API_KEY_HEADER_AND_SESSION_OR_BASIC_SECURITY)
      }
      receivedResponse = response
      return when (response.status.value) {
        204 -> ItemsClient.CreateItemResponseSuccess(response.headers)
        else -> ItemsClient.CreateItemResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ItemsClient.CreateItemResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun getPublic(): ItemsClient.GetPublicResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.`get`("public") {
      }
      receivedResponse = response
      return when (response.status.value) {
        204 -> ItemsClient.GetPublicResponseSuccess(response.headers)
        else -> ItemsClient.GetPublicResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ItemsClient.GetPublicResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun getOptional(): ItemsClient.GetOptionalResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.`get`("optional") {
        configuration.authenticate(this, PETSTORE_AUTH_SECURITY)
      }
      receivedResponse = response
      return when (response.status.value) {
        204 -> ItemsClient.GetOptionalResponseSuccess(response.headers)
        else -> ItemsClient.GetOptionalResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ItemsClient.GetOptionalResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun getOidc(): ItemsClient.GetOidcResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.`get`("oidc") {
        configuration.authenticate(this, OIDC_OR_API_KEY_QUERY_SECURITY)
      }
      receivedResponse = response
      return when (response.status.value) {
        204 -> ItemsClient.GetOidcResponseSuccess(response.headers)
        else -> ItemsClient.GetOidcResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ItemsClient.GetOidcResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun getDigest(): ItemsClient.GetDigestResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.`get`("digest") {
      }
      receivedResponse = response
      return when (response.status.value) {
        204 -> ItemsClient.GetDigestResponseSuccess(response.headers)
        else -> ItemsClient.GetDigestResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ItemsClient.GetDigestResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun getClient(): ItemsClient.GetClientResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.`get`("client") {
        configuration.authenticate(this, CLIENT_CREDENTIAL_SECURITY)
      }
      receivedResponse = response
      return when (response.status.value) {
        204 -> ItemsClient.GetClientResponseSuccess(response.headers)
        else -> ItemsClient.GetClientResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ItemsClient.GetClientResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun getWithHeader(authorization: String?): ItemsClient.GetWithHeaderResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.`get`("header") {
        if (authorization != null) {
          setHeader("Authorization", authorization)
        }
        configuration.authenticate(this, BEARER_SECURITY)
      }
      receivedResponse = response
      return when (response.status.value) {
        204 -> ItemsClient.GetWithHeaderResponseSuccess(response.headers)
        else -> ItemsClient.GetWithHeaderResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ItemsClient.GetWithHeaderResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun streamEvents(block: suspend ClientSSESession.() -> Unit) {
    try {
      configuration.client.sse(urlString = "events", request = {
        configuration.authenticate(this, BEARER_SECURITY)
      }
      ) {
        block()
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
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
    private val BEARER_SECURITY: List<Set<ClientConfiguration.SecurityScheme>> =
        listOf(setOf(ClientConfiguration.SecurityScheme.BEARER))

    private val API_KEY_HEADER_AND_SESSION_OR_BASIC_SECURITY:
        List<Set<ClientConfiguration.SecurityScheme>> =
        listOf(setOf(ClientConfiguration.SecurityScheme.API_KEY_HEADER, ClientConfiguration.SecurityScheme.SESSION), setOf(ClientConfiguration.SecurityScheme.BASIC))

    private val PETSTORE_AUTH_SECURITY: List<Set<ClientConfiguration.SecurityScheme>> =
        listOf(setOf(ClientConfiguration.SecurityScheme.PETSTORE_AUTH))

    private val OIDC_OR_API_KEY_QUERY_SECURITY: List<Set<ClientConfiguration.SecurityScheme>> =
        listOf(setOf(ClientConfiguration.SecurityScheme.OIDC), setOf(ClientConfiguration.SecurityScheme.API_KEY_QUERY))

    private val CLIENT_CREDENTIAL_SECURITY: List<Set<ClientConfiguration.SecurityScheme>> =
        listOf(setOf(ClientConfiguration.SecurityScheme.CLIENT_CREDENTIAL))
  }
}
