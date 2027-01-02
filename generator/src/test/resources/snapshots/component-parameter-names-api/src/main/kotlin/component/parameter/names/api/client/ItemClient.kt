package component.parameter.names.api.client

import component.parameter.names.api.client.ClientConfiguration.Companion.defaultClientConfiguration
import io.ktor.client.request.`get`
import io.ktor.client.request.cookie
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
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.io.Buffer
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient
import kotlinx.serialization.builtins.serializer
import io.ktor.client.request.`header` as setHeader

public interface ItemClient {
  public suspend fun listItems(perPage: Long? = ClientConfiguration.PARAMETER_PER_PAGE_DEFAULT_VALUE, page: Long? = ClientConfiguration.PARAMETER_PAGE_DEFAULT_VALUE): ListItemsResponse

  public suspend fun listEvents(perPage: Long? = ClientConfiguration.PARAMETER_PUBLIC_EVENTS_PER_PAGE_DEFAULT_VALUE, status: Status? = null): ListEventsResponse

  public suspend fun listVariables(perPage: Long? = ClientConfiguration.PARAMETER_VARIABLES_PER_PAGE_DEFAULT_VALUE): ListVariablesResponse

  public suspend fun listAliases(perPage: Long? = ClientConfiguration.PARAMETER_PER_PAGE_DEFAULT_VALUE): ListAliasesResponse

  public suspend fun listNotifications(perPage: Long? = 50, status: String? = "all"): ListNotificationsResponse

  public suspend fun listSecured(xTraceId: String? = null, sessionId: String? = null): ListSecuredResponse

  public suspend fun listHyphens(perPage: Long? = ClientConfiguration.PARAMETER_PER_PAGE_HYPHEN_DEFAULT_VALUE): ListHyphensResponse

  @Serializable
  public enum class Status {
    @SerialName("queued")
    QUEUED,
    @SerialName("completed")
    COMPLETED,
    ;

    public fun serialName(): String = Status.serializer().descriptor.getElementName(this.ordinal)
  }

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

  @Serializable
  public sealed class ListEventsResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class ListEventsResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : ListEventsResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class ListEventsResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : ListEventsResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class ListVariablesResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class ListVariablesResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : ListVariablesResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class ListVariablesResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : ListVariablesResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class ListAliasesResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class ListAliasesResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : ListAliasesResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class ListAliasesResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : ListAliasesResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class ListNotificationsResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class ListNotificationsResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : ListNotificationsResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class ListNotificationsResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : ListNotificationsResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class ListSecuredResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class ListSecuredResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : ListSecuredResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class ListSecuredResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : ListSecuredResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class ListHyphensResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class ListHyphensResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : ListHyphensResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class ListHyphensResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : ListHyphensResponse(),
      OperationResponseUnknownFailure
}

public fun ItemClient(configuration: ClientConfiguration = defaultClientConfiguration): ItemClient = DefaultItemClient(configuration)

public class DefaultItemClient(
  private val configuration: ClientConfiguration = defaultClientConfiguration,
) : ItemClient {
  override suspend fun listItems(perPage: Long?, page: Long?): ItemClient.ListItemsResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.`get`("items") {
        url {
          if (perPage != null) {
            parameters.append("per_page", perPage.toString())
          }
          if (page != null) {
            parameters.append("page", page.toString())
          }
        }
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> ItemClient.ListItemsResponseSuccess(response.headers)
        else -> ItemClient.ListItemsResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ItemClient.ListItemsResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun listEvents(perPage: Long?, status: ItemClient.Status?): ItemClient.ListEventsResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.`get`("events") {
        url {
          if (perPage != null) {
            parameters.append("per_page", perPage.toString())
          }
          if (status != null) {
            parameters.append("status", status.serialName())
          }
        }
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> ItemClient.ListEventsResponseSuccess(response.headers)
        else -> ItemClient.ListEventsResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ItemClient.ListEventsResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun listVariables(perPage: Long?): ItemClient.ListVariablesResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.`get`("variables") {
        url {
          if (perPage != null) {
            parameters.append("per_page", perPage.toString())
          }
        }
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> ItemClient.ListVariablesResponseSuccess(response.headers)
        else -> ItemClient.ListVariablesResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ItemClient.ListVariablesResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun listAliases(perPage: Long?): ItemClient.ListAliasesResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.`get`("aliases") {
        url {
          if (perPage != null) {
            parameters.append("per_page", perPage.toString())
          }
        }
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> ItemClient.ListAliasesResponseSuccess(response.headers)
        else -> ItemClient.ListAliasesResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ItemClient.ListAliasesResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun listNotifications(perPage: Long?, status: String?): ItemClient.ListNotificationsResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.`get`("notifications") {
        url {
          if (perPage != null) {
            parameters.append("per_page", perPage.toString())
          }
          if (status != null) {
            parameters.append("status", status)
          }
        }
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> ItemClient.ListNotificationsResponseSuccess(response.headers)
        else -> ItemClient.ListNotificationsResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ItemClient.ListNotificationsResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun listSecured(xTraceId: String?, sessionId: String?): ItemClient.ListSecuredResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.`get`("secured") {
        if (xTraceId != null) {
          setHeader("X-Trace-Id", xTraceId)
        }
        if (sessionId != null) {
          cookie("session_id", sessionId)
        }
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> ItemClient.ListSecuredResponseSuccess(response.headers)
        else -> ItemClient.ListSecuredResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ItemClient.ListSecuredResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun listHyphens(perPage: Long?): ItemClient.ListHyphensResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.`get`("hyphens") {
        url {
          if (perPage != null) {
            parameters.append("per-page", perPage.toString())
          }
        }
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> ItemClient.ListHyphensResponseSuccess(response.headers)
        else -> ItemClient.ListHyphensResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ItemClient.ListHyphensResponseUnknownFailure(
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
