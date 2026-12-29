package component.parameter.names.api.client

import component.parameter.names.api.client.ClientConfiguration.Companion.defaultClientConfiguration
import io.ktor.client.request.`get`
import io.ktor.client.request.cookie
import io.ktor.http.Headers
import kotlin.Int
import kotlin.Long
import kotlin.String
import kotlin.Unit
import kotlin.coroutines.cancellation.CancellationException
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
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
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
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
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
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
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
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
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
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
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
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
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
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : ListHyphensResponse(),
      OperationResponseUnknownFailure
}

public fun ItemClient(configuration: ClientConfiguration = defaultClientConfiguration): ItemClient = DefaultItemClient(configuration)

public class DefaultItemClient(
  private val configuration: ClientConfiguration = defaultClientConfiguration,
) : ItemClient {
  override suspend fun listItems(perPage: Long?, page: Long?): ItemClient.ListItemsResponse {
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
      return when (response.status.value) {
        200 -> ItemClient.ListItemsResponseSuccess(response.headers)
        else -> ItemClient.ListItemsResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ItemClient.ListItemsResponseUnknownFailure(500)
    }
  }

  override suspend fun listEvents(perPage: Long?, status: ItemClient.Status?): ItemClient.ListEventsResponse {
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
      return when (response.status.value) {
        200 -> ItemClient.ListEventsResponseSuccess(response.headers)
        else -> ItemClient.ListEventsResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ItemClient.ListEventsResponseUnknownFailure(500)
    }
  }

  override suspend fun listVariables(perPage: Long?): ItemClient.ListVariablesResponse {
    try {
      val response = configuration.client.`get`("variables") {
        url {
          if (perPage != null) {
            parameters.append("per_page", perPage.toString())
          }
        }
      }
      return when (response.status.value) {
        200 -> ItemClient.ListVariablesResponseSuccess(response.headers)
        else -> ItemClient.ListVariablesResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ItemClient.ListVariablesResponseUnknownFailure(500)
    }
  }

  override suspend fun listAliases(perPage: Long?): ItemClient.ListAliasesResponse {
    try {
      val response = configuration.client.`get`("aliases") {
        url {
          if (perPage != null) {
            parameters.append("per_page", perPage.toString())
          }
        }
      }
      return when (response.status.value) {
        200 -> ItemClient.ListAliasesResponseSuccess(response.headers)
        else -> ItemClient.ListAliasesResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ItemClient.ListAliasesResponseUnknownFailure(500)
    }
  }

  override suspend fun listNotifications(perPage: Long?, status: String?): ItemClient.ListNotificationsResponse {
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
      return when (response.status.value) {
        200 -> ItemClient.ListNotificationsResponseSuccess(response.headers)
        else -> ItemClient.ListNotificationsResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ItemClient.ListNotificationsResponseUnknownFailure(500)
    }
  }

  override suspend fun listSecured(xTraceId: String?, sessionId: String?): ItemClient.ListSecuredResponse {
    try {
      val response = configuration.client.`get`("secured") {
        if (xTraceId != null) {
          setHeader("X-Trace-Id", xTraceId)
        }
        if (sessionId != null) {
          cookie("session_id", sessionId)
        }
      }
      return when (response.status.value) {
        200 -> ItemClient.ListSecuredResponseSuccess(response.headers)
        else -> ItemClient.ListSecuredResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ItemClient.ListSecuredResponseUnknownFailure(500)
    }
  }

  override suspend fun listHyphens(perPage: Long?): ItemClient.ListHyphensResponse {
    try {
      val response = configuration.client.`get`("hyphens") {
        url {
          if (perPage != null) {
            parameters.append("per-page", perPage.toString())
          }
        }
      }
      return when (response.status.value) {
        200 -> ItemClient.ListHyphensResponseSuccess(response.headers)
        else -> ItemClient.ListHyphensResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ItemClient.ListHyphensResponseUnknownFailure(500)
    }
  }
}
