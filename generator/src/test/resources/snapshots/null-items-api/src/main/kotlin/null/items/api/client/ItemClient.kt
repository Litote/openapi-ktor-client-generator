package `null`.items.api.client

import `null`.items.api.client.ClientConfiguration.Companion.defaultClientConfiguration
import `null`.items.api.model.Board
import `null`.items.api.model.Event
import `null`.items.api.model.Level
import `null`.items.api.model.Team
import io.ktor.client.call.body
import io.ktor.client.request.`get`
import io.ktor.client.request.forms.FormDataContent
import io.ktor.client.request.post
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.Headers
import io.ktor.http.Parameters
import io.ktor.http.contentType
import io.ktor.http.encodeURLPathPart
import kotlin.Int
import kotlin.Long
import kotlin.String
import kotlin.Unit
import kotlin.collections.List
import kotlin.collections.Map
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient
import kotlinx.serialization.builtins.serializer
import io.ktor.client.request.`header` as setHeader

public interface ItemClient {
  public suspend fun getTeams(): GetTeamsResponse

  public suspend fun setTeams(request: List<Team?>): SetTeamsResponse

  public suspend fun getMembers(): GetMembersResponse

  public suspend fun setMembers(request: Map<String, Team?>): SetMembersResponse

  public suspend fun getEvents(): GetEventsResponse

  public suspend fun setEvents(request: List<Event?>): SetEventsResponse

  public suspend fun getBoard(): GetBoardResponse

  public suspend fun setBoard(request: Board): SetBoardResponse

  public suspend fun search(
    form: SearchForm,
    ids: List<Long>,
    levels: List<Level>? = null,
    ranks: List<Level>? = null,
    days: List<Days>? = null,
    xIds: List<Long>? = null,
  ): SearchResponse

  @Serializable
  public enum class Days {
    @SerialName("mon")
    MON,
    @SerialName("tue")
    TUE,
    ;

    public fun serialName(): String = Days.serializer().descriptor.getElementName(this.ordinal)
  }

  @Serializable
  public sealed class GetTeamsResponse : OperationResponse<List<Team?>> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetTeamsResponseSuccess(
    override val body: List<Team?>,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetTeamsResponse(),
      OperationResponseSuccess<List<Team?>>

  @Serializable
  public data class GetTeamsResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetTeamsResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class SetTeamsResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class SetTeamsResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : SetTeamsResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class SetTeamsResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : SetTeamsResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class GetMembersResponse : OperationResponse<Map<String, Team?>> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetMembersResponseSuccess(
    override val body: Map<String, Team?>,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetMembersResponse(),
      OperationResponseSuccess<Map<String, Team?>>

  @Serializable
  public data class GetMembersResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetMembersResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class SetMembersResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class SetMembersResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : SetMembersResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class SetMembersResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : SetMembersResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class GetEventsResponse : OperationResponse<List<Event?>> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetEventsResponseSuccess(
    override val body: List<Event?>,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetEventsResponse(),
      OperationResponseSuccess<List<Event?>>

  @Serializable
  public data class GetEventsResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetEventsResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class SetEventsResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class SetEventsResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : SetEventsResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class SetEventsResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : SetEventsResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class GetBoardResponse : OperationResponse<Board> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetBoardResponseSuccess(
    override val body: Board,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetBoardResponse(),
      OperationResponseSuccess<Board>

  @Serializable
  public data class GetBoardResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetBoardResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class SetBoardResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class SetBoardResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : SetBoardResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class SetBoardResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : SetBoardResponse(),
      OperationResponseUnknownFailure

  public data class SearchForm(
    public val levels: List<Level>? = null,
    public val counts: List<Long>? = null,
  )

  @Serializable
  public sealed class SearchResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class SearchResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : SearchResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class SearchResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : SearchResponse(),
      OperationResponseUnknownFailure
}

public fun ItemClient(configuration: ClientConfiguration = defaultClientConfiguration): ItemClient = DefaultItemClient(configuration)

public class DefaultItemClient(
  private val configuration: ClientConfiguration = defaultClientConfiguration,
) : ItemClient {
  override suspend fun getTeams(): ItemClient.GetTeamsResponse {
    try {
      val response = configuration.client.`get`("teams") {
      }
      return when (response.status.value) {
        200 -> ItemClient.GetTeamsResponseSuccess(response.body<List<Team?>>(), response.headers)
        else -> ItemClient.GetTeamsResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ItemClient.GetTeamsResponseUnknownFailure(500)
    }
  }

  override suspend fun setTeams(request: List<Team?>): ItemClient.SetTeamsResponse {
    try {
      val response = configuration.client.put("teams") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      return when (response.status.value) {
        204 -> ItemClient.SetTeamsResponseSuccess(response.headers)
        else -> ItemClient.SetTeamsResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ItemClient.SetTeamsResponseUnknownFailure(500)
    }
  }

  override suspend fun getMembers(): ItemClient.GetMembersResponse {
    try {
      val response = configuration.client.`get`("members") {
      }
      return when (response.status.value) {
        200 -> ItemClient.GetMembersResponseSuccess(response.body<Map<String, Team?>>(), response.headers)
        else -> ItemClient.GetMembersResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ItemClient.GetMembersResponseUnknownFailure(500)
    }
  }

  override suspend fun setMembers(request: Map<String, Team?>): ItemClient.SetMembersResponse {
    try {
      val response = configuration.client.put("members") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      return when (response.status.value) {
        204 -> ItemClient.SetMembersResponseSuccess(response.headers)
        else -> ItemClient.SetMembersResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ItemClient.SetMembersResponseUnknownFailure(500)
    }
  }

  override suspend fun getEvents(): ItemClient.GetEventsResponse {
    try {
      val response = configuration.client.`get`("events") {
      }
      return when (response.status.value) {
        200 -> ItemClient.GetEventsResponseSuccess(response.body<List<Event?>>(), response.headers)
        else -> ItemClient.GetEventsResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ItemClient.GetEventsResponseUnknownFailure(500)
    }
  }

  override suspend fun setEvents(request: List<Event?>): ItemClient.SetEventsResponse {
    try {
      val response = configuration.client.put("events") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      return when (response.status.value) {
        204 -> ItemClient.SetEventsResponseSuccess(response.headers)
        else -> ItemClient.SetEventsResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ItemClient.SetEventsResponseUnknownFailure(500)
    }
  }

  override suspend fun getBoard(): ItemClient.GetBoardResponse {
    try {
      val response = configuration.client.`get`("board") {
      }
      return when (response.status.value) {
        200 -> ItemClient.GetBoardResponseSuccess(response.body<Board>(), response.headers)
        else -> ItemClient.GetBoardResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ItemClient.GetBoardResponseUnknownFailure(500)
    }
  }

  override suspend fun setBoard(request: Board): ItemClient.SetBoardResponse {
    try {
      val response = configuration.client.put("board") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      return when (response.status.value) {
        204 -> ItemClient.SetBoardResponseSuccess(response.headers)
        else -> ItemClient.SetBoardResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ItemClient.SetBoardResponseUnknownFailure(500)
    }
  }

  override suspend fun search(
    form: ItemClient.SearchForm,
    ids: List<Long>,
    levels: List<Level>?,
    ranks: List<Level>?,
    days: List<ItemClient.Days>?,
    xIds: List<Long>?,
  ): ItemClient.SearchResponse {
    try {
      val response = configuration.client.post("search/{ids}".replace("/{ids}", "/${ids.joinToString(",").encodeURLPathPart()}")) {
        if (xIds != null) {
          setHeader("X-Ids", xIds.joinToString(","))
        }
        url {
          if (levels != null) {
            parameters.appendAll("levels", levels.map { it.serialName() })
          }
          if (ranks != null) {
            parameters.append("ranks", ranks.joinToString(",") { it.serialName() })
          }
          if (days != null) {
            parameters.appendAll("days", days.map { it.serialName() })
          }
        }
        setBody(FormDataContent(Parameters.build {
        form.levels?.let { value ->
          value.forEach { item -> append("levels", item.serialName()) }
        }
        form.counts?.let { value ->
          value.forEach { item -> append("counts", item.toString()) }
        }
        }))
      }
      return when (response.status.value) {
        204 -> ItemClient.SearchResponseSuccess(response.headers)
        else -> ItemClient.SearchResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ItemClient.SearchResponseUnknownFailure(500)
    }
  }
}
