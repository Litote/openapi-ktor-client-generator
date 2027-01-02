package `inline`.variants.api.client

import `inline`.variants.api.client.ClientConfiguration.Companion.defaultClientConfiguration
import `inline`.variants.api.model.DeleteLabelsRequest
import `inline`.variants.api.model.Event
import `inline`.variants.api.model.MoveLabelRequest
import `inline`.variants.api.model.MoveLabelResponse
import `inline`.variants.api.model.SendClosedRequest
import `inline`.variants.api.model.SetLabelsRequest
import `inline`.variants.api.model.SetLabelsResponse
import `inline`.variants.api.model.Settings
import `inline`.variants.api.model.`IssuesAdd-labelsRequest`
import io.ktor.client.call.body
import io.ktor.client.request.`get`
import io.ktor.client.request.delete
import io.ktor.client.request.post
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsChannel
import io.ktor.http.ContentType
import io.ktor.http.Headers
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
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.io.Buffer
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient
import kotlinx.serialization.json.JsonElement

public interface LabelClient {
  public suspend fun setLabels(request: SetLabelsRequest): SetLabelsResponse

  public suspend fun issuesAddLabels(request: `IssuesAdd-labelsRequest`): IssuesAddLabelsResponse

  public suspend fun deleteLabels(request: DeleteLabelsRequest): DeleteLabelsResponse

  public suspend fun createCampaign(request: CreateCampaignRequest): CreateCampaignResponse

  public suspend fun sendFree(request: JsonElement): SendFreeResponse

  public suspend fun getUnion(): GetUnionResponse

  public suspend fun getNullable(): GetNullableResponse

  public suspend fun moveLabel(request: MoveLabelRequest): MoveLabelResponse

  public suspend fun sendClosed(request: SendClosedRequest): SendClosedResponse

  @Serializable
  public sealed class SetLabelsResponse : OperationResponse<`inline`.variants.api.model.SetLabelsResponse> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class SetLabelsResponseSuccess(
    override val body: `inline`.variants.api.model.SetLabelsResponse,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : SetLabelsResponse(),
      OperationResponseSuccess<`inline`.variants.api.model.SetLabelsResponse>

  @Serializable
  public data class SetLabelsResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : SetLabelsResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class IssuesAddLabelsResponse : OperationResponse<Event> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class IssuesAddLabelsResponseSuccess(
    override val body: Event,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : IssuesAddLabelsResponse(),
      OperationResponseSuccess<Event>

  @Serializable
  public data class IssuesAddLabelsResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : IssuesAddLabelsResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class DeleteLabelsResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class DeleteLabelsResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : DeleteLabelsResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class DeleteLabelsResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : DeleteLabelsResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public data class CreateCampaignRequest(
    public val alerts: Long? = null,
    public val name: String,
    public val query: String? = null,
  )

  @Serializable
  public sealed class CreateCampaignResponse : OperationResponse<Settings> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class CreateCampaignResponseSuccess(
    override val body: Settings,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : CreateCampaignResponse(),
      OperationResponseSuccess<Settings>

  @Serializable
  public data class CreateCampaignResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : CreateCampaignResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class SendFreeResponse : OperationResponse<JsonElement> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class SendFreeResponseSuccess(
    override val body: JsonElement,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : SendFreeResponse(),
      OperationResponseSuccess<JsonElement>

  @Serializable
  public data class SendFreeResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : SendFreeResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class GetUnionResponse : OperationResponse<JsonElement> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetUnionResponseSuccess(
    override val body: JsonElement,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetUnionResponse(),
      OperationResponseSuccess<JsonElement>

  @Serializable
  public data class GetUnionResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : GetUnionResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class GetNullableResponse : OperationResponse<JsonElement> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetNullableResponseSuccess(
    override val body: JsonElement,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetNullableResponse(),
      OperationResponseSuccess<JsonElement>

  @Serializable
  public data class GetNullableResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : GetNullableResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class MoveLabelResponse : OperationResponse<`inline`.variants.api.model.MoveLabelResponse> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class MoveLabelResponseSuccess(
    override val body: `inline`.variants.api.model.MoveLabelResponse,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : MoveLabelResponse(),
      OperationResponseSuccess<`inline`.variants.api.model.MoveLabelResponse>

  @Serializable
  public data class MoveLabelResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : MoveLabelResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class SendClosedResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class SendClosedResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : SendClosedResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class SendClosedResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : SendClosedResponse(),
      OperationResponseUnknownFailure
}

public fun LabelClient(configuration: ClientConfiguration = defaultClientConfiguration): LabelClient = DefaultLabelClient(configuration)

public class DefaultLabelClient(
  private val configuration: ClientConfiguration = defaultClientConfiguration,
) : LabelClient {
  override suspend fun setLabels(request: SetLabelsRequest): LabelClient.SetLabelsResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.put("labels") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> LabelClient.SetLabelsResponseSuccess(response.body<SetLabelsResponse>(), response.headers)
        else -> LabelClient.SetLabelsResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return LabelClient.SetLabelsResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun issuesAddLabels(request: `IssuesAdd-labelsRequest`): LabelClient.IssuesAddLabelsResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.post("labels") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> LabelClient.IssuesAddLabelsResponseSuccess(response.body<Event>(), response.headers)
        else -> LabelClient.IssuesAddLabelsResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return LabelClient.IssuesAddLabelsResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun deleteLabels(request: DeleteLabelsRequest): LabelClient.DeleteLabelsResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.delete("labels") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      receivedResponse = response
      return when (response.status.value) {
        204 -> LabelClient.DeleteLabelsResponseSuccess(response.headers)
        else -> LabelClient.DeleteLabelsResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return LabelClient.DeleteLabelsResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun createCampaign(request: LabelClient.CreateCampaignRequest): LabelClient.CreateCampaignResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.post("campaigns") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> LabelClient.CreateCampaignResponseSuccess(response.body<Settings>(), response.headers)
        else -> LabelClient.CreateCampaignResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return LabelClient.CreateCampaignResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun sendFree(request: JsonElement): LabelClient.SendFreeResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.post("free") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> LabelClient.SendFreeResponseSuccess(response.body<JsonElement>(), response.headers)
        else -> LabelClient.SendFreeResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return LabelClient.SendFreeResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun getUnion(): LabelClient.GetUnionResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.`get`("union") {
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> LabelClient.GetUnionResponseSuccess(response.body<JsonElement>(), response.headers)
        else -> LabelClient.GetUnionResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return LabelClient.GetUnionResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun getNullable(): LabelClient.GetNullableResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.`get`("nullable") {
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> LabelClient.GetNullableResponseSuccess(response.body<JsonElement>(), response.headers)
        else -> LabelClient.GetNullableResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return LabelClient.GetNullableResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun moveLabel(request: MoveLabelRequest): LabelClient.MoveLabelResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.post("move") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> LabelClient.MoveLabelResponseSuccess(response.body<MoveLabelResponse>(), response.headers)
        else -> LabelClient.MoveLabelResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return LabelClient.MoveLabelResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun sendClosed(request: SendClosedRequest): LabelClient.SendClosedResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.post("closed") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      receivedResponse = response
      return when (response.status.value) {
        204 -> LabelClient.SendClosedResponseSuccess(response.headers)
        else -> LabelClient.SendClosedResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return LabelClient.SendClosedResponseUnknownFailure(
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
