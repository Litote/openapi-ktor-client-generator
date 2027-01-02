package nested.one.of.api.client

import io.ktor.client.call.body
import io.ktor.client.request.`get`
import io.ktor.client.request.forms.FormDataContent
import io.ktor.client.request.post
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsChannel
import io.ktor.http.ContentType
import io.ktor.http.Headers
import io.ktor.http.Parameters
import io.ktor.http.charset
import io.ktor.http.contentType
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
import kotlinx.io.Buffer
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.encodeToJsonElement
import nested.one.of.api.client.ClientConfiguration.Companion.defaultClientConfiguration
import nested.one.of.api.model.GetInlineResponseBodyValue
import nested.one.of.api.model.GetMembersResponseBody
import nested.one.of.api.model.Issue
import nested.one.of.api.model.IssueEvent
import nested.one.of.api.model.Owner
import nested.one.of.api.model.SetInlineRequestValue
import nested.one.of.api.model.SetMembersRequest

public interface IssueClient {
  public suspend fun getIssue(): GetIssueResponse

  public suspend fun setIssue(request: Issue): SetIssueResponse

  public suspend fun getOwner(): GetOwnerResponse

  public suspend fun setOwner(request: Owner): SetOwnerResponse

  public suspend fun getEvent(): GetEventResponse

  public suspend fun setEvent(request: IssueEvent): SetEventResponse

  public suspend fun getMembers(): GetMembersResponse

  public suspend fun setMembers(request: List<SetMembersRequest>): SetMembersResponse

  public suspend fun getInline(): GetInlineResponse

  public suspend fun setInline(request: SetInlineRequest): SetInlineResponse

  public suspend fun submit(form: SubmitForm): SubmitResponse

  @Serializable
  public sealed class GetIssueResponse : OperationResponse<Issue> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetIssueResponseSuccess(
    override val body: Issue,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetIssueResponse(),
      OperationResponseSuccess<Issue>

  @Serializable
  public data class GetIssueResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : GetIssueResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class SetIssueResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class SetIssueResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : SetIssueResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class SetIssueResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : SetIssueResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class GetOwnerResponse : OperationResponse<Owner> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetOwnerResponseSuccess(
    override val body: Owner,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetOwnerResponse(),
      OperationResponseSuccess<Owner>

  @Serializable
  public data class GetOwnerResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : GetOwnerResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class SetOwnerResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class SetOwnerResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : SetOwnerResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class SetOwnerResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : SetOwnerResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class GetEventResponse : OperationResponse<IssueEvent> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetEventResponseSuccess(
    override val body: IssueEvent,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetEventResponse(),
      OperationResponseSuccess<IssueEvent>

  @Serializable
  public data class GetEventResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : GetEventResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class SetEventResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class SetEventResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : SetEventResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class SetEventResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : SetEventResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class GetMembersResponse : OperationResponse<List<GetMembersResponseBody>> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetMembersResponseSuccess(
    override val body: List<GetMembersResponseBody>,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetMembersResponse(),
      OperationResponseSuccess<List<GetMembersResponseBody>>

  @Serializable
  public data class GetMembersResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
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
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : SetMembersResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public data class GetInlineResponseBody(
    public val `value`: GetInlineResponseBodyValue,
  )

  @Serializable
  public sealed class GetInlineResponse : OperationResponse<GetInlineResponseBody> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetInlineResponseSuccess(
    override val body: GetInlineResponseBody,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetInlineResponse(),
      OperationResponseSuccess<GetInlineResponseBody>

  @Serializable
  public data class GetInlineResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : GetInlineResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public data class SetInlineRequest(
    public val `value`: SetInlineRequestValue,
  )

  @Serializable
  public sealed class SetInlineResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class SetInlineResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : SetInlineResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class SetInlineResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : SetInlineResponse(),
      OperationResponseUnknownFailure

  public data class SubmitForm(
    public val `value`: JsonElement,
  )

  @Serializable
  public sealed class SubmitResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class SubmitResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : SubmitResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class SubmitResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : SubmitResponse(),
      OperationResponseUnknownFailure
}

public fun IssueClient(configuration: ClientConfiguration = defaultClientConfiguration): IssueClient = DefaultIssueClient(configuration)

public class DefaultIssueClient(
  private val configuration: ClientConfiguration = defaultClientConfiguration,
) : IssueClient {
  override suspend fun getIssue(): IssueClient.GetIssueResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.`get`("issue") {
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> IssueClient.GetIssueResponseSuccess(response.body<Issue>(), response.headers)
        else -> IssueClient.GetIssueResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return IssueClient.GetIssueResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun setIssue(request: Issue): IssueClient.SetIssueResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.put("issue") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      receivedResponse = response
      return when (response.status.value) {
        204 -> IssueClient.SetIssueResponseSuccess(response.headers)
        else -> IssueClient.SetIssueResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return IssueClient.SetIssueResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun getOwner(): IssueClient.GetOwnerResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.`get`("owner") {
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> IssueClient.GetOwnerResponseSuccess(response.body<Owner>(), response.headers)
        else -> IssueClient.GetOwnerResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return IssueClient.GetOwnerResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun setOwner(request: Owner): IssueClient.SetOwnerResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.put("owner") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      receivedResponse = response
      return when (response.status.value) {
        204 -> IssueClient.SetOwnerResponseSuccess(response.headers)
        else -> IssueClient.SetOwnerResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return IssueClient.SetOwnerResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun getEvent(): IssueClient.GetEventResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.`get`("event") {
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> IssueClient.GetEventResponseSuccess(response.body<IssueEvent>(), response.headers)
        else -> IssueClient.GetEventResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return IssueClient.GetEventResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun setEvent(request: IssueEvent): IssueClient.SetEventResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.put("event") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      receivedResponse = response
      return when (response.status.value) {
        204 -> IssueClient.SetEventResponseSuccess(response.headers)
        else -> IssueClient.SetEventResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return IssueClient.SetEventResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun getMembers(): IssueClient.GetMembersResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.`get`("members") {
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> IssueClient.GetMembersResponseSuccess(response.body<List<GetMembersResponseBody>>(), response.headers)
        else -> IssueClient.GetMembersResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return IssueClient.GetMembersResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun setMembers(request: List<SetMembersRequest>): IssueClient.SetMembersResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.put("members") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      receivedResponse = response
      return when (response.status.value) {
        204 -> IssueClient.SetMembersResponseSuccess(response.headers)
        else -> IssueClient.SetMembersResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return IssueClient.SetMembersResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun getInline(): IssueClient.GetInlineResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.`get`("inline") {
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> IssueClient.GetInlineResponseSuccess(response.body<IssueClient.GetInlineResponseBody>(), response.headers)
        else -> IssueClient.GetInlineResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return IssueClient.GetInlineResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun setInline(request: IssueClient.SetInlineRequest): IssueClient.SetInlineResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.put("inline") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      receivedResponse = response
      return when (response.status.value) {
        204 -> IssueClient.SetInlineResponseSuccess(response.headers)
        else -> IssueClient.SetInlineResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return IssueClient.SetInlineResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun submit(form: IssueClient.SubmitForm): IssueClient.SubmitResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.post("form") {
        setBody(FormDataContent(Parameters.build {
        appendAll("value", configuration.json.encodeToJsonElement(form.value).toParameterValues())
        }))
      }
      receivedResponse = response
      return when (response.status.value) {
        204 -> IssueClient.SubmitResponseSuccess(response.headers)
        else -> IssueClient.SubmitResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return IssueClient.SubmitResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  private fun JsonElement.toParameterValues(): List<String> = when (this) {
    is JsonNull -> emptyList()
    is JsonPrimitive -> listOf(content)
    is JsonArray -> flatMap { it.toParameterValues() }
    is JsonObject -> listOf(toString())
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
