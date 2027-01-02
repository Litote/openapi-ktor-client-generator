package subtype.selection.api.client

import io.ktor.client.call.body
import io.ktor.client.request.`get`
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
import subtype.selection.api.client.ClientConfiguration.Companion.defaultClientConfiguration
import subtype.selection.api.model.Animal
import subtype.selection.api.model.ConversationEntry
import subtype.selection.api.model.ConversationItem
import subtype.selection.api.model.CreateFilterRequest
import subtype.selection.api.model.CreateStatusRequest
import subtype.selection.api.model.Note
import subtype.selection.api.model.Playable
import subtype.selection.api.model.SetAttachmentsRequest
import subtype.selection.api.model.SetCellsRequest
import subtype.selection.api.model.SetLabelsRequest
import subtype.selection.api.model.Tool

public interface ShapeClient {
  public suspend fun createStatus(request: CreateStatusRequest): CreateStatusResponse

  public suspend fun createFilter(request: CreateFilterRequest): CreateFilterResponse

  public suspend fun setLabels(request: SetLabelsRequest): SetLabelsResponse

  public suspend fun setAttachments(request: SetAttachmentsRequest): SetAttachmentsResponse

  public suspend fun setCells(request: SetCellsRequest): SetCellsResponse

  public suspend fun getTool(): GetToolResponse

  public suspend fun setTool(request: Tool): SetToolResponse

  public suspend fun getConversationItem(): GetConversationItemResponse

  public suspend fun setConversationItem(request: ConversationItem): SetConversationItemResponse

  public suspend fun getConversationEntry(): GetConversationEntryResponse

  public suspend fun setConversationEntry(request: ConversationEntry): SetConversationEntryResponse

  public suspend fun getAnimal(): GetAnimalResponse

  public suspend fun setAnimal(request: Animal): SetAnimalResponse

  public suspend fun getPlayable(): GetPlayableResponse

  public suspend fun setPlayable(request: Playable): SetPlayableResponse

  public suspend fun getNote(): GetNoteResponse

  public suspend fun setNote(request: Note): SetNoteResponse

  @Serializable
  public sealed class CreateStatusResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class CreateStatusResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : CreateStatusResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class CreateStatusResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : CreateStatusResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class CreateFilterResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class CreateFilterResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : CreateFilterResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class CreateFilterResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : CreateFilterResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class SetLabelsResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class SetLabelsResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : SetLabelsResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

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
  public sealed class SetAttachmentsResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class SetAttachmentsResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : SetAttachmentsResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class SetAttachmentsResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : SetAttachmentsResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class SetCellsResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class SetCellsResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : SetCellsResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class SetCellsResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : SetCellsResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class GetToolResponse : OperationResponse<Tool> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetToolResponseSuccess(
    override val body: Tool,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetToolResponse(),
      OperationResponseSuccess<Tool>

  @Serializable
  public data class GetToolResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : GetToolResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class SetToolResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class SetToolResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : SetToolResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class SetToolResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : SetToolResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class GetConversationItemResponse : OperationResponse<ConversationItem> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetConversationItemResponseSuccess(
    override val body: ConversationItem,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetConversationItemResponse(),
      OperationResponseSuccess<ConversationItem>

  @Serializable
  public data class GetConversationItemResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : GetConversationItemResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class SetConversationItemResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class SetConversationItemResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : SetConversationItemResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class SetConversationItemResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : SetConversationItemResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class GetConversationEntryResponse : OperationResponse<ConversationEntry> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetConversationEntryResponseSuccess(
    override val body: ConversationEntry,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetConversationEntryResponse(),
      OperationResponseSuccess<ConversationEntry>

  @Serializable
  public data class GetConversationEntryResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : GetConversationEntryResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class SetConversationEntryResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class SetConversationEntryResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : SetConversationEntryResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class SetConversationEntryResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : SetConversationEntryResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class GetAnimalResponse : OperationResponse<Animal> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetAnimalResponseSuccess(
    override val body: Animal,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetAnimalResponse(),
      OperationResponseSuccess<Animal>

  @Serializable
  public data class GetAnimalResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : GetAnimalResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class SetAnimalResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class SetAnimalResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : SetAnimalResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class SetAnimalResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : SetAnimalResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class GetPlayableResponse : OperationResponse<Playable> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetPlayableResponseSuccess(
    override val body: Playable,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetPlayableResponse(),
      OperationResponseSuccess<Playable>

  @Serializable
  public data class GetPlayableResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : GetPlayableResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class SetPlayableResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class SetPlayableResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : SetPlayableResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class SetPlayableResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : SetPlayableResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class GetNoteResponse : OperationResponse<Note> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetNoteResponseSuccess(
    override val body: Note,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetNoteResponse(),
      OperationResponseSuccess<Note>

  @Serializable
  public data class GetNoteResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : GetNoteResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class SetNoteResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class SetNoteResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : SetNoteResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class SetNoteResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : SetNoteResponse(),
      OperationResponseUnknownFailure
}

public fun ShapeClient(configuration: ClientConfiguration = defaultClientConfiguration): ShapeClient = DefaultShapeClient(configuration)

public class DefaultShapeClient(
  private val configuration: ClientConfiguration = defaultClientConfiguration,
) : ShapeClient {
  override suspend fun createStatus(request: CreateStatusRequest): ShapeClient.CreateStatusResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.post("statuses") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> ShapeClient.CreateStatusResponseSuccess(response.headers)
        else -> ShapeClient.CreateStatusResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ShapeClient.CreateStatusResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun createFilter(request: CreateFilterRequest): ShapeClient.CreateFilterResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.post("filters") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> ShapeClient.CreateFilterResponseSuccess(response.headers)
        else -> ShapeClient.CreateFilterResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ShapeClient.CreateFilterResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun setLabels(request: SetLabelsRequest): ShapeClient.SetLabelsResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.put("labels") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> ShapeClient.SetLabelsResponseSuccess(response.headers)
        else -> ShapeClient.SetLabelsResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ShapeClient.SetLabelsResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun setAttachments(request: SetAttachmentsRequest): ShapeClient.SetAttachmentsResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.put("attachments") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> ShapeClient.SetAttachmentsResponseSuccess(response.headers)
        else -> ShapeClient.SetAttachmentsResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ShapeClient.SetAttachmentsResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun setCells(request: SetCellsRequest): ShapeClient.SetCellsResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.put("cells") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> ShapeClient.SetCellsResponseSuccess(response.headers)
        else -> ShapeClient.SetCellsResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ShapeClient.SetCellsResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun getTool(): ShapeClient.GetToolResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.`get`("tool") {
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> ShapeClient.GetToolResponseSuccess(response.body<Tool>(), response.headers)
        else -> ShapeClient.GetToolResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ShapeClient.GetToolResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun setTool(request: Tool): ShapeClient.SetToolResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.put("tool") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      receivedResponse = response
      return when (response.status.value) {
        204 -> ShapeClient.SetToolResponseSuccess(response.headers)
        else -> ShapeClient.SetToolResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ShapeClient.SetToolResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun getConversationItem(): ShapeClient.GetConversationItemResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.`get`("conversation-items") {
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> ShapeClient.GetConversationItemResponseSuccess(response.body<ConversationItem>(), response.headers)
        else -> ShapeClient.GetConversationItemResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ShapeClient.GetConversationItemResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun setConversationItem(request: ConversationItem): ShapeClient.SetConversationItemResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.put("conversation-items") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      receivedResponse = response
      return when (response.status.value) {
        204 -> ShapeClient.SetConversationItemResponseSuccess(response.headers)
        else -> ShapeClient.SetConversationItemResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ShapeClient.SetConversationItemResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun getConversationEntry(): ShapeClient.GetConversationEntryResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.`get`("conversation-entries") {
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> ShapeClient.GetConversationEntryResponseSuccess(response.body<ConversationEntry>(), response.headers)
        else -> ShapeClient.GetConversationEntryResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ShapeClient.GetConversationEntryResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun setConversationEntry(request: ConversationEntry): ShapeClient.SetConversationEntryResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.put("conversation-entries") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      receivedResponse = response
      return when (response.status.value) {
        204 -> ShapeClient.SetConversationEntryResponseSuccess(response.headers)
        else -> ShapeClient.SetConversationEntryResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ShapeClient.SetConversationEntryResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun getAnimal(): ShapeClient.GetAnimalResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.`get`("animals") {
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> ShapeClient.GetAnimalResponseSuccess(response.body<Animal>(), response.headers)
        else -> ShapeClient.GetAnimalResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ShapeClient.GetAnimalResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun setAnimal(request: Animal): ShapeClient.SetAnimalResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.put("animals") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      receivedResponse = response
      return when (response.status.value) {
        204 -> ShapeClient.SetAnimalResponseSuccess(response.headers)
        else -> ShapeClient.SetAnimalResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ShapeClient.SetAnimalResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun getPlayable(): ShapeClient.GetPlayableResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.`get`("playable") {
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> ShapeClient.GetPlayableResponseSuccess(response.body<Playable>(), response.headers)
        else -> ShapeClient.GetPlayableResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ShapeClient.GetPlayableResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun setPlayable(request: Playable): ShapeClient.SetPlayableResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.put("playable") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      receivedResponse = response
      return when (response.status.value) {
        204 -> ShapeClient.SetPlayableResponseSuccess(response.headers)
        else -> ShapeClient.SetPlayableResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ShapeClient.SetPlayableResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun getNote(): ShapeClient.GetNoteResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.`get`("notes") {
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> ShapeClient.GetNoteResponseSuccess(response.body<Note>(), response.headers)
        else -> ShapeClient.GetNoteResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ShapeClient.GetNoteResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun setNote(request: Note): ShapeClient.SetNoteResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.put("notes") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      receivedResponse = response
      return when (response.status.value) {
        204 -> ShapeClient.SetNoteResponseSuccess(response.headers)
        else -> ShapeClient.SetNoteResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ShapeClient.SetNoteResponseUnknownFailure(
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
