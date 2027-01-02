package rare.constructs.api.client

import io.ktor.client.call.body
import io.ktor.client.plugins.sse.ClientSSESession
import io.ktor.client.plugins.sse.sse
import io.ktor.client.request.`get`
import io.ktor.client.request.delete
import io.ktor.client.request.post
import io.ktor.client.request.request
import io.ktor.client.request.setBody
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsChannel
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.Headers
import io.ktor.http.HttpMethod
import io.ktor.http.ParametersBuilder
import io.ktor.http.charset
import io.ktor.http.contentType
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
import kotlin.collections.List
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.channelFlow
import kotlinx.io.Buffer
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.encodeToJsonElement
import kotlinx.serialization.json.jsonObject
import rare.constructs.api.client.ClientConfiguration.Companion.defaultClientConfiguration
import rare.constructs.api.model.BaseLevel
import rare.constructs.api.model.Filter
import rare.constructs.api.model.Owner
import rare.constructs.api.model.OwnerAddress
import rare.constructs.api.model.OwnerKind
import rare.constructs.api.model.Tree
import rare.constructs.api.model.Values

public interface RareClient {
  public suspend fun withoutResponses(): WithoutResponsesResponse

  public suspend fun withEmptyResponses(): WithEmptyResponsesResponse

  public suspend fun getReferenced(id: String): GetReferencedResponse

  public suspend fun deleteReferenced(id: String): DeleteReferencedResponse

  public suspend fun search(request: Filter): SearchResponse

  public suspend fun copyFile(name: String, to: String): CopyFileResponse

  public suspend fun mSearchFilesWithName(name: String): MSearchFilesWithNameResponse

  public suspend fun deepProperty(): DeepPropertyResponse

  public suspend fun deepDefinition(): DeepDefinitionResponse

  public suspend fun deepPath(to: String): DeepPathResponse

  public suspend fun deepBody(request: OwnerAddress): DeepBodyResponse

  public suspend fun values(): ValuesResponse

  public suspend fun code(code: String? = null, level: BaseLevel? = null): CodeResponse

  public suspend fun events(
    incomingParameter: String? = null,
    blockParameter: String? = null,
    serverSentEventParameter: String? = null,
    block: suspend ClientSSESession.() -> Unit,
  )

  /**
   *
   * Returns the server-sent events of the stream, decoded according to their `event` field. The request is sent when the flow is collected. An error (a response that is not a 2xx event stream, an event that cannot be decoded) is thrown by the collection, not passed to `exceptionLogger`.
   */
  public fun events(
    incomingParameter: String? = null,
    blockParameter: String? = null,
    serverSentEventParameter: String? = null,
  ): Flow<EventsEvent>

  public suspend fun filters(filter: Filter? = null): FiltersResponse

  @Serializable
  public sealed class WithoutResponsesResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class WithoutResponsesResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : WithoutResponsesResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class WithoutResponsesResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : WithoutResponsesResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class WithEmptyResponsesResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class WithEmptyResponsesResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : WithEmptyResponsesResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class WithEmptyResponsesResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : WithEmptyResponsesResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class GetReferencedResponse : OperationResponse<Owner> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetReferencedResponseSuccess(
    override val body: Owner,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetReferencedResponse(),
      OperationResponseSuccess<Owner>

  @Serializable
  public data class GetReferencedResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : GetReferencedResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class DeleteReferencedResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class DeleteReferencedResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : DeleteReferencedResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class DeleteReferencedResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : DeleteReferencedResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class SearchResponse : OperationResponse<List<Owner>> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class SearchResponseSuccess(
    override val body: List<Owner>,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : SearchResponse(),
      OperationResponseSuccess<List<Owner>>

  @Serializable
  public data class SearchResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : SearchResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class CopyFileResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class CopyFileResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : CopyFileResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class CopyFileResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : CopyFileResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class MSearchFilesWithNameResponse : OperationResponse<Owner> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class MSearchFilesWithNameResponseSuccess(
    override val body: Owner,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : MSearchFilesWithNameResponse(),
      OperationResponseSuccess<Owner>

  @Serializable
  public data class MSearchFilesWithNameResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : MSearchFilesWithNameResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class DeepPropertyResponse : OperationResponse<OwnerAddress> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class DeepPropertyResponseSuccess(
    override val body: OwnerAddress,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : DeepPropertyResponse(),
      OperationResponseSuccess<OwnerAddress>

  @Serializable
  public data class DeepPropertyResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : DeepPropertyResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class DeepDefinitionResponse : OperationResponse<Tree> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class DeepDefinitionResponseSuccess(
    override val body: Tree,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : DeepDefinitionResponse(),
      OperationResponseSuccess<Tree>

  @Serializable
  public data class DeepDefinitionResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : DeepDefinitionResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class DeepPathResponse : OperationResponse<OwnerAddress> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class DeepPathResponseSuccess(
    override val body: OwnerAddress,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : DeepPathResponse(),
      OperationResponseSuccess<OwnerAddress>

  @Serializable
  public data class DeepPathResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : DeepPathResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class DeepBodyResponse : OperationResponse<OwnerKind> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class DeepBodyResponseSuccess(
    override val body: OwnerKind,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : DeepBodyResponse(),
      OperationResponseSuccess<OwnerKind>

  @Serializable
  public data class DeepBodyResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : DeepBodyResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class ValuesResponse : OperationResponse<Values> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class ValuesResponseSuccess(
    override val body: Values,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : ValuesResponse(),
      OperationResponseSuccess<Values>

  @Serializable
  public data class ValuesResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : ValuesResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class CodeResponse : OperationResponse<String> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class CodeResponseSuccess(
    override val body: String,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : CodeResponse(),
      OperationResponseSuccess<String>

  @Serializable
  public data class CodeResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : CodeResponse(),
      OperationResponseUnknownFailure

  /**
   * A server-sent event of [events].
   */
  public sealed interface EventsEvent {
    public val event: String?

    public val id: String?

    public val retry: Long?

    public data class UnknownEvent(
      public val `data`: String,
      override val id: String? = null,
      override val retry: Long? = null,
    ) : EventsEvent {
      override val event: String?
        get() = "unknown"
    }

    public data class UserCreated(
      public val `data`: String,
      override val id: String? = null,
      override val retry: Long? = null,
    ) : EventsEvent {
      override val event: String?
        get() = "user.created"
    }

    public data class UserCreated_2(
      public val `data`: String,
      override val id: String? = null,
      override val retry: Long? = null,
    ) : EventsEvent {
      override val event: String?
        get() = "user_created"
    }

    public data class Event(
      public val `data`: String,
      override val id: String? = null,
      override val retry: Long? = null,
    ) : EventsEvent {
      override val event: String?
        get() = "*"
    }

    public data class Unknown(
      public val `data`: String?,
      override val event: String? = null,
      override val id: String? = null,
      override val retry: Long? = null,
    ) : EventsEvent
  }

  @Serializable
  public sealed class FiltersResponse : OperationResponse<Owner> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class FiltersResponseSuccess(
    override val body: Owner,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : FiltersResponse(),
      OperationResponseSuccess<Owner>

  @Serializable
  public data class FiltersResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : FiltersResponse(),
      OperationResponseUnknownFailure
}

public fun RareClient(configuration: ClientConfiguration = defaultClientConfiguration): RareClient = DefaultRareClient(configuration)

public class DefaultRareClient(
  private val configuration: ClientConfiguration = defaultClientConfiguration,
) : RareClient {
  override suspend fun withoutResponses(): RareClient.WithoutResponsesResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.`get`("responses/none") {
      }
      receivedResponse = response
      return when (response.status.value) {
        in 200..299 -> RareClient.WithoutResponsesResponseSuccess(response.headers)
        else -> RareClient.WithoutResponsesResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return RareClient.WithoutResponsesResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun withEmptyResponses(): RareClient.WithEmptyResponsesResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.`get`("responses/empty") {
      }
      receivedResponse = response
      return when (response.status.value) {
        in 200..299 -> RareClient.WithEmptyResponsesResponseSuccess(response.headers)
        else -> RareClient.WithEmptyResponsesResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return RareClient.WithEmptyResponsesResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun getReferenced(id: String): RareClient.GetReferencedResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.`get`("referenced/{id}".replace("/{id}", "/${id.encodeURLPathPart()}")) {
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> RareClient.GetReferencedResponseSuccess(response.body<Owner>(), response.headers)
        else -> RareClient.GetReferencedResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return RareClient.GetReferencedResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun deleteReferenced(id: String): RareClient.DeleteReferencedResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.delete("referenced/{id}".replace("/{id}", "/${id.encodeURLPathPart()}")) {
      }
      receivedResponse = response
      return when (response.status.value) {
        204 -> RareClient.DeleteReferencedResponseSuccess(response.headers)
        else -> RareClient.DeleteReferencedResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return RareClient.DeleteReferencedResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun search(request: Filter): RareClient.SearchResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.request("search") {
        this.method = HttpMethod.parse("QUERY")
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> RareClient.SearchResponseSuccess(response.body<List<Owner>>(), response.headers)
        else -> RareClient.SearchResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return RareClient.SearchResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun copyFile(name: String, to: String): RareClient.CopyFileResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.request("files/{name}".replace("/{name}", "/${name.encodeURLPathPart()}")) {
        this.method = HttpMethod.parse("COPY")
        url {
          parameters.append("to", to)
        }
      }
      receivedResponse = response
      return when (response.status.value) {
        204 -> RareClient.CopyFileResponseSuccess(response.headers)
        else -> RareClient.CopyFileResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return RareClient.CopyFileResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun mSearchFilesWithName(name: String): RareClient.MSearchFilesWithNameResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.request("files/{name}".replace("/{name}", "/${name.encodeURLPathPart()}")) {
        this.method = HttpMethod.parse("M-SEARCH")
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> RareClient.MSearchFilesWithNameResponseSuccess(response.body<Owner>(), response.headers)
        else -> RareClient.MSearchFilesWithNameResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return RareClient.MSearchFilesWithNameResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun deepProperty(): RareClient.DeepPropertyResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.`get`("deep") {
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> RareClient.DeepPropertyResponseSuccess(response.body<OwnerAddress>(), response.headers)
        else -> RareClient.DeepPropertyResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return RareClient.DeepPropertyResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun deepDefinition(): RareClient.DeepDefinitionResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.`get`("deep/defs") {
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> RareClient.DeepDefinitionResponseSuccess(response.body<Tree>(), response.headers)
        else -> RareClient.DeepDefinitionResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return RareClient.DeepDefinitionResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun deepPath(to: String): RareClient.DeepPathResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.`get`("deep/path") {
        url {
          parameters.append("to", to)
        }
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> RareClient.DeepPathResponseSuccess(response.body<OwnerAddress>(), response.headers)
        else -> RareClient.DeepPathResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return RareClient.DeepPathResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun deepBody(request: OwnerAddress): RareClient.DeepBodyResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.post("deep/body") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> RareClient.DeepBodyResponseSuccess(response.body<OwnerKind>(), response.headers)
        else -> RareClient.DeepBodyResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return RareClient.DeepBodyResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun values(): RareClient.ValuesResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.`get`("values") {
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> RareClient.ValuesResponseSuccess(response.body<Values>(), response.headers)
        else -> RareClient.ValuesResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return RareClient.ValuesResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun code(code: String?, level: BaseLevel?): RareClient.CodeResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.`get`("values/code") {
        url {
          if (code != null) {
            parameters.append("code", code)
          }
          if (level != null) {
            parameters.append("level", level.serialName())
          }
        }
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> RareClient.CodeResponseSuccess(decodeJsonString<String>(response), response.headers)
        else -> RareClient.CodeResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return RareClient.CodeResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun events(
    incomingParameter: String?,
    blockParameter: String?,
    serverSentEventParameter: String?,
    block: suspend ClientSSESession.() -> Unit,
  ) {
    try {
      configuration.client.sse(urlString = "events", request = {
        url {
          if (incomingParameter != null) {
            parameters.append("incoming", incomingParameter)
          }
          if (blockParameter != null) {
            parameters.append("block", blockParameter)
          }
          if (serverSentEventParameter != null) {
            parameters.append("serverSentEvent", serverSentEventParameter)
          }
        }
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

  override fun events(
    incomingParameter: String?,
    blockParameter: String?,
    serverSentEventParameter: String?,
  ): Flow<RareClient.EventsEvent> = channelFlow {
    configuration.client.sse(urlString = "events", request = {
      url {
        if (incomingParameter != null) {
          parameters.append("incoming", incomingParameter)
        }
        if (blockParameter != null) {
          parameters.append("block", blockParameter)
        }
        if (serverSentEventParameter != null) {
          parameters.append("serverSentEvent", serverSentEventParameter)
        }
      }
    }
    ) {
      incoming.collect { serverSentEvent ->
        send(when (serverSentEvent.event) {
              "unknown" -> RareClient.EventsEvent.UnknownEvent(serverSentEvent.`data`.orEmpty(), serverSentEvent.id, serverSentEvent.retry)
              "user.created" -> RareClient.EventsEvent.UserCreated(serverSentEvent.`data`.orEmpty(), serverSentEvent.id, serverSentEvent.retry)
              "user_created" -> RareClient.EventsEvent.UserCreated_2(serverSentEvent.`data`.orEmpty(), serverSentEvent.id, serverSentEvent.retry)
              "*" -> RareClient.EventsEvent.Event(serverSentEvent.`data`.orEmpty(), serverSentEvent.id, serverSentEvent.retry)
              else -> RareClient.EventsEvent.Unknown(serverSentEvent.`data`, serverSentEvent.event, serverSentEvent.id, serverSentEvent.retry)
            })
      }
    }
  }

  override suspend fun filters(filter: Filter?): RareClient.FiltersResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.`get`("filters") {
        url {
          if (filter != null) {
            parameters.appendExplodedObject(configuration.json.encodeToJsonElement(filter).jsonObject)
          }
        }
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> RareClient.FiltersResponseSuccess(response.body<Owner>(), response.headers)
        else -> RareClient.FiltersResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return RareClient.FiltersResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  private fun ParametersBuilder.appendExplodedObject(`value`: JsonObject) {
    value.forEach { (key, element) -> appendAll(key, element.toParameterValues()) }
  }

  private fun JsonElement.toParameterValues(): List<String> = when (this) {
    is JsonNull -> emptyList()
    is JsonPrimitive -> listOf(content)
    is JsonArray -> flatMap { it.toParameterValues() }
    is JsonObject -> listOf(toString())
  }

  private suspend inline fun <reified T : String?> decodeJsonString(response: HttpResponse): T {
    val text = response.bodyAsText()
    val isJson = text.trimStart().startsWith('"') || (null is T && text.trim() == "null")
    return if (isJson) configuration.json.decodeFromString<T>(text) else text as T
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
