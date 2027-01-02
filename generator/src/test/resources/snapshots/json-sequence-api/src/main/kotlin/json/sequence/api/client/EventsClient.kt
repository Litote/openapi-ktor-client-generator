package json.sequence.api.client

import io.ktor.client.call.body
import io.ktor.client.request.`get`
import io.ktor.client.request.accept
import io.ktor.client.request.post
import io.ktor.client.request.prepareGet
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsChannel
import io.ktor.http.ContentType
import io.ktor.http.Headers
import io.ktor.http.charset
import io.ktor.http.content.ChannelWriterContent
import io.ktor.http.content.TextContent
import io.ktor.http.contentType
import io.ktor.utils.io.ByteReadChannel
import io.ktor.utils.io.charsets.Charsets
import io.ktor.utils.io.core.readText
import io.ktor.utils.io.readAvailable
import io.ktor.utils.io.readLine
import io.ktor.utils.io.writeStringUtf8
import json.sequence.api.client.ClientConfiguration.Companion.defaultClientConfiguration
import json.sequence.api.model.Error
import json.sequence.api.model.Event
import kotlin.Exception
import kotlin.Int
import kotlin.Long
import kotlin.String
import kotlin.Throwable
import kotlin.Unit
import kotlin.collections.List
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.toList
import kotlinx.io.Buffer
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient

public interface EventsClient {
  /**
   * Stream the events as NDJSON
   */
  public suspend fun listEvents(since: Long? = null): ListEventsResponse

  /**
   * Stream the events as NDJSON
   */
  public suspend fun <T> listEventsStreaming(since: Long? = null, block: suspend (ListEventsStreamingResponse) -> T): T

  /**
   * Import events sent as NDJSON
   */
  public suspend fun importEvents(request: List<Event>): ImportEventsResponse

  /**
   * Import events sent as NDJSON
   *
   * Sends each item of [request] as soon as it is emitted. The flow is collected again if the request is sent again (retry, redirect).
   */
  public suspend fun importEvents(request: Flow<Event>): ImportEventsResponse

  public suspend fun listRecords(): ListRecordsResponse

  public suspend fun <T> listRecordsStreaming(block: suspend (ListRecordsStreamingResponse) -> T): T

  public suspend fun replaceRecords(request: List<Event>? = null): ReplaceRecordsResponse

  /**
   *
   * Sends each item of [request] as soon as it is emitted. The flow is collected again if the request is sent again (retry, redirect).
   */
  public suspend fun replaceRecords(request: Flow<Event>): ReplaceRecordsResponse

  public suspend fun listPrettyRecords(): ListPrettyRecordsResponse

  public suspend fun <T> listPrettyRecordsStreaming(block: suspend (ListPrettyRecordsStreamingResponse) -> T): T

  public suspend fun importBatchJsonFirst(request: List<Event>, requestContentType: ImportBatchJsonFirstRequestContentType = ImportBatchJsonFirstRequestContentType.APPLICATION_JSON): ImportBatchJsonFirstResponse

  /**
   *
   * Sends each item of [request] as soon as it is emitted. The flow is collected again if the request is sent again (retry, redirect).
   */
  public suspend fun importBatchJsonFirst(request: Flow<Event>): ImportBatchJsonFirstResponse

  public suspend fun importBatchSequenceFirst(request: List<Event>, requestContentType: ImportBatchSequenceFirstRequestContentType = ImportBatchSequenceFirstRequestContentType.APPLICATION_JSON): ImportBatchSequenceFirstResponse

  /**
   *
   * Sends each item of [request] as soon as it is emitted. The flow is collected again if the request is sent again (retry, redirect).
   */
  public suspend fun importBatchSequenceFirst(request: Flow<Event>): ImportBatchSequenceFirstResponse

  public suspend fun importSingleOrSequence(request: Event): ImportSingleOrSequenceResponse

  public suspend fun listLegacyEvents(): ListLegacyEventsResponse

  public suspend fun <T> listLegacyEventsStreaming(block: suspend (ListLegacyEventsStreamingResponse) -> T): T

  @Serializable
  public sealed class ListEventsResponse : OperationResponse<List<Event>> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class ListEventsResponseSuccess(
    override val body: List<Event>,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : ListEventsResponse(),
      OperationResponseSuccess<List<Event>>

  @Serializable
  public data class ListEventsResponseFailure(
    override val body: Error,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : ListEventsResponse(),
      OperationResponseFailure<Error>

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

  public sealed class ListEventsStreamingResponse : OperationResponse<Flow<Event>> {
    abstract override val headers: Headers
  }

  public class ListEventsStreamingResponseSuccess(
    override val body: Flow<Event>,
    override val headers: Headers = Headers.Empty,
  ) : ListEventsStreamingResponse(),
      OperationResponseSuccess<Flow<Event>>

  public class ListEventsStreamingResponseFailure(
    override val body: Error,
    override val headers: Headers = Headers.Empty,
  ) : ListEventsStreamingResponse(),
      OperationResponseFailure<Error>

  public class ListEventsStreamingResponseUnknownFailure(
    override val statusCode: Int?,
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    override val cause: Throwable? = null,
  ) : ListEventsStreamingResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class ImportEventsResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class ImportEventsResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : ImportEventsResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class ImportEventsResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : ImportEventsResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class ListRecordsResponse : OperationResponse<List<Event>> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class ListRecordsResponseSuccess(
    override val body: List<Event>,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : ListRecordsResponse(),
      OperationResponseSuccess<List<Event>>

  @Serializable
  public data class ListRecordsResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : ListRecordsResponse(),
      OperationResponseUnknownFailure

  public sealed class ListRecordsStreamingResponse : OperationResponse<Flow<Event>> {
    abstract override val headers: Headers
  }

  public class ListRecordsStreamingResponseSuccess(
    override val body: Flow<Event>,
    override val headers: Headers = Headers.Empty,
  ) : ListRecordsStreamingResponse(),
      OperationResponseSuccess<Flow<Event>>

  public class ListRecordsStreamingResponseUnknownFailure(
    override val statusCode: Int?,
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    override val cause: Throwable? = null,
  ) : ListRecordsStreamingResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class ReplaceRecordsResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class ReplaceRecordsResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : ReplaceRecordsResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class ReplaceRecordsResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : ReplaceRecordsResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class ListPrettyRecordsResponse : OperationResponse<List<Event>> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class ListPrettyRecordsResponseSuccess(
    override val body: List<Event>,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : ListPrettyRecordsResponse(),
      OperationResponseSuccess<List<Event>>

  @Serializable
  public data class ListPrettyRecordsResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : ListPrettyRecordsResponse(),
      OperationResponseUnknownFailure

  public sealed class ListPrettyRecordsStreamingResponse : OperationResponse<Flow<Event>> {
    abstract override val headers: Headers
  }

  public class ListPrettyRecordsStreamingResponseSuccess(
    override val body: Flow<Event>,
    override val headers: Headers = Headers.Empty,
  ) : ListPrettyRecordsStreamingResponse(),
      OperationResponseSuccess<Flow<Event>>

  public class ListPrettyRecordsStreamingResponseUnknownFailure(
    override val statusCode: Int?,
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    override val cause: Throwable? = null,
  ) : ListPrettyRecordsStreamingResponse(),
      OperationResponseUnknownFailure

  public enum class ImportBatchJsonFirstRequestContentType(
    public val mediaType: String,
  ) {
    APPLICATION_JSON("application/json"),
    APPLICATION_X_NDJSON("application/x-ndjson"),
    ;
  }

  @Serializable
  public sealed class ImportBatchJsonFirstResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class ImportBatchJsonFirstResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : ImportBatchJsonFirstResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class ImportBatchJsonFirstResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : ImportBatchJsonFirstResponse(),
      OperationResponseUnknownFailure

  public enum class ImportBatchSequenceFirstRequestContentType(
    public val mediaType: String,
  ) {
    APPLICATION_JSON("application/json"),
    APPLICATION_X_NDJSON("application/x-ndjson"),
    ;
  }

  @Serializable
  public sealed class ImportBatchSequenceFirstResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class ImportBatchSequenceFirstResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : ImportBatchSequenceFirstResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class ImportBatchSequenceFirstResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : ImportBatchSequenceFirstResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class ImportSingleOrSequenceResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class ImportSingleOrSequenceResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : ImportSingleOrSequenceResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class ImportSingleOrSequenceResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : ImportSingleOrSequenceResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class ListLegacyEventsResponse : OperationResponse<List<Event>> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class ListLegacyEventsResponseSuccess(
    override val body: List<Event>,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : ListLegacyEventsResponse(),
      OperationResponseSuccess<List<Event>>

  @Serializable
  public data class ListLegacyEventsResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : ListLegacyEventsResponse(),
      OperationResponseUnknownFailure

  public sealed class ListLegacyEventsStreamingResponse : OperationResponse<Flow<Event>> {
    abstract override val headers: Headers
  }

  public class ListLegacyEventsStreamingResponseSuccess(
    override val body: Flow<Event>,
    override val headers: Headers = Headers.Empty,
  ) : ListLegacyEventsStreamingResponse(),
      OperationResponseSuccess<Flow<Event>>

  public class ListLegacyEventsStreamingResponseUnknownFailure(
    override val statusCode: Int?,
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    override val cause: Throwable? = null,
  ) : ListLegacyEventsStreamingResponse(),
      OperationResponseUnknownFailure
}

public fun EventsClient(configuration: ClientConfiguration = defaultClientConfiguration): EventsClient = DefaultEventsClient(configuration)

public class DefaultEventsClient(
  private val configuration: ClientConfiguration = defaultClientConfiguration,
) : EventsClient {
  override suspend fun listEvents(since: Long?): EventsClient.ListEventsResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.`get`("events") {
        accept(ContentType.parse("application/x-ndjson"))
        url {
          if (since != null) {
            parameters.append("since", since.toString())
          }
        }
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> EventsClient.ListEventsResponseSuccess(decodeJsonSequence<Event>(response.bodyAsChannel()).toList(), response.headers)
        404 -> EventsClient.ListEventsResponseFailure(response.body<Error>(), response.headers)
        else -> EventsClient.ListEventsResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return EventsClient.ListEventsResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun <T> listEventsStreaming(since: Long?, block: suspend (EventsClient.ListEventsStreamingResponse) -> T): T {
    var receivedResponse: HttpResponse? = null
    var blockInvoked = false
    try {
      return configuration.client.prepareGet("events") {
        accept(ContentType.parse("application/x-ndjson"))
        url {
          if (since != null) {
            parameters.append("since", since.toString())
          }
        }
      }.execute { response ->
        receivedResponse = response
        val result: EventsClient.ListEventsStreamingResponse = when (response.status.value) {
          200 -> EventsClient.ListEventsStreamingResponseSuccess(decodeJsonSequence<Event>(response.bodyAsChannel()), response.headers)
          404 -> EventsClient.ListEventsStreamingResponseFailure(response.body<Error>(), response.headers)
          else -> EventsClient.ListEventsStreamingResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response, 1_048_576L))
        }
        blockInvoked = true
        block(result)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      if (blockInvoked) throw e
      configuration.exceptionLogger(e)
      return block(EventsClient.ListEventsStreamingResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = null,
        cause = e,
      ))
    }
  }

  override suspend fun importEvents(request: List<Event>): EventsClient.ImportEventsResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.post("events") {
        setBody(TextContent(request.joinToString(separator = "") { item -> configuration.json.encodeToString(item) + "\n" }, ContentType.parse("application/x-ndjson")))
      }
      receivedResponse = response
      return when (response.status.value) {
        202 -> EventsClient.ImportEventsResponseSuccess(response.headers)
        else -> EventsClient.ImportEventsResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return EventsClient.ImportEventsResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun importEvents(request: Flow<Event>): EventsClient.ImportEventsResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.post("events") {
        setBody(ChannelWriterContent(body = {
          request.collect { item ->
            writeStringUtf8(configuration.json.encodeToString(item) + "\n")
            flush()
          }
        }, contentType = ContentType.parse("application/x-ndjson")))
      }
      receivedResponse = response
      return when (response.status.value) {
        202 -> EventsClient.ImportEventsResponseSuccess(response.headers)
        else -> EventsClient.ImportEventsResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return EventsClient.ImportEventsResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun listRecords(): EventsClient.ListRecordsResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.`get`("records") {
        accept(ContentType.parse("application/json-seq"))
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> EventsClient.ListRecordsResponseSuccess(decodeJsonTextSequence<Event>(response.bodyAsChannel()).toList(), response.headers)
        else -> EventsClient.ListRecordsResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return EventsClient.ListRecordsResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun <T> listRecordsStreaming(block: suspend (EventsClient.ListRecordsStreamingResponse) -> T): T {
    var receivedResponse: HttpResponse? = null
    var blockInvoked = false
    try {
      return configuration.client.prepareGet("records") {
        accept(ContentType.parse("application/json-seq"))
      }.execute { response ->
        receivedResponse = response
        val result: EventsClient.ListRecordsStreamingResponse = when (response.status.value) {
          200 -> EventsClient.ListRecordsStreamingResponseSuccess(decodeJsonTextSequence<Event>(response.bodyAsChannel()), response.headers)
          else -> EventsClient.ListRecordsStreamingResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response, 1_048_576L))
        }
        blockInvoked = true
        block(result)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      if (blockInvoked) throw e
      configuration.exceptionLogger(e)
      return block(EventsClient.ListRecordsStreamingResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = null,
        cause = e,
      ))
    }
  }

  override suspend fun replaceRecords(request: List<Event>?): EventsClient.ReplaceRecordsResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.put("records") {
        if (request != null) {
          setBody(TextContent(request.joinToString(separator = "") { item -> "\u001e" + configuration.json.encodeToString(item) + "\n" }, ContentType.parse("application/json-seq")))
        }
      }
      receivedResponse = response
      return when (response.status.value) {
        204 -> EventsClient.ReplaceRecordsResponseSuccess(response.headers)
        else -> EventsClient.ReplaceRecordsResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return EventsClient.ReplaceRecordsResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun replaceRecords(request: Flow<Event>): EventsClient.ReplaceRecordsResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.put("records") {
        setBody(ChannelWriterContent(body = {
          request.collect { item ->
            writeStringUtf8("\u001e" + configuration.json.encodeToString(item) + "\n")
            flush()
          }
        }, contentType = ContentType.parse("application/json-seq")))
      }
      receivedResponse = response
      return when (response.status.value) {
        204 -> EventsClient.ReplaceRecordsResponseSuccess(response.headers)
        else -> EventsClient.ReplaceRecordsResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return EventsClient.ReplaceRecordsResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun listPrettyRecords(): EventsClient.ListPrettyRecordsResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.`get`("pretty-records") {
        accept(ContentType.parse("application/json-seq"))
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> EventsClient.ListPrettyRecordsResponseSuccess(decodeJsonTextSequence<Event>(response.bodyAsChannel()).toList(), response.headers)
        else -> EventsClient.ListPrettyRecordsResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return EventsClient.ListPrettyRecordsResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun <T> listPrettyRecordsStreaming(block: suspend (EventsClient.ListPrettyRecordsStreamingResponse) -> T): T {
    var receivedResponse: HttpResponse? = null
    var blockInvoked = false
    try {
      return configuration.client.prepareGet("pretty-records") {
        accept(ContentType.parse("application/json-seq"))
      }.execute { response ->
        receivedResponse = response
        val result: EventsClient.ListPrettyRecordsStreamingResponse = when (response.status.value) {
          200 -> EventsClient.ListPrettyRecordsStreamingResponseSuccess(decodeJsonTextSequence<Event>(response.bodyAsChannel()), response.headers)
          else -> EventsClient.ListPrettyRecordsStreamingResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response, 1_048_576L))
        }
        blockInvoked = true
        block(result)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      if (blockInvoked) throw e
      configuration.exceptionLogger(e)
      return block(EventsClient.ListPrettyRecordsStreamingResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = null,
        cause = e,
      ))
    }
  }

  override suspend fun importBatchJsonFirst(request: List<Event>, requestContentType: EventsClient.ImportBatchJsonFirstRequestContentType): EventsClient.ImportBatchJsonFirstResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.put("batch") {
        when (requestContentType) {
          EventsClient.ImportBatchJsonFirstRequestContentType.APPLICATION_JSON -> {
            setBody(request)
            contentType(ContentType.parse("application/json"))
          }
          EventsClient.ImportBatchJsonFirstRequestContentType.APPLICATION_X_NDJSON -> {
            setBody(TextContent(request.joinToString(separator = "") { item -> configuration.json.encodeToString(item) + "\n" }, ContentType.parse("application/x-ndjson")))
          }
        }
      }
      receivedResponse = response
      return when (response.status.value) {
        202 -> EventsClient.ImportBatchJsonFirstResponseSuccess(response.headers)
        else -> EventsClient.ImportBatchJsonFirstResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return EventsClient.ImportBatchJsonFirstResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun importBatchJsonFirst(request: Flow<Event>): EventsClient.ImportBatchJsonFirstResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.put("batch") {
        setBody(ChannelWriterContent(body = {
          request.collect { item ->
            writeStringUtf8(configuration.json.encodeToString(item) + "\n")
            flush()
          }
        }, contentType = ContentType.parse("application/x-ndjson")))
      }
      receivedResponse = response
      return when (response.status.value) {
        202 -> EventsClient.ImportBatchJsonFirstResponseSuccess(response.headers)
        else -> EventsClient.ImportBatchJsonFirstResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return EventsClient.ImportBatchJsonFirstResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun importBatchSequenceFirst(request: List<Event>, requestContentType: EventsClient.ImportBatchSequenceFirstRequestContentType): EventsClient.ImportBatchSequenceFirstResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.post("batch") {
        when (requestContentType) {
          EventsClient.ImportBatchSequenceFirstRequestContentType.APPLICATION_JSON -> {
            setBody(request)
            contentType(ContentType.parse("application/json"))
          }
          EventsClient.ImportBatchSequenceFirstRequestContentType.APPLICATION_X_NDJSON -> {
            setBody(TextContent(request.joinToString(separator = "") { item -> configuration.json.encodeToString(item) + "\n" }, ContentType.parse("application/x-ndjson")))
          }
        }
      }
      receivedResponse = response
      return when (response.status.value) {
        202 -> EventsClient.ImportBatchSequenceFirstResponseSuccess(response.headers)
        else -> EventsClient.ImportBatchSequenceFirstResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return EventsClient.ImportBatchSequenceFirstResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun importBatchSequenceFirst(request: Flow<Event>): EventsClient.ImportBatchSequenceFirstResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.post("batch") {
        setBody(ChannelWriterContent(body = {
          request.collect { item ->
            writeStringUtf8(configuration.json.encodeToString(item) + "\n")
            flush()
          }
        }, contentType = ContentType.parse("application/x-ndjson")))
      }
      receivedResponse = response
      return when (response.status.value) {
        202 -> EventsClient.ImportBatchSequenceFirstResponseSuccess(response.headers)
        else -> EventsClient.ImportBatchSequenceFirstResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return EventsClient.ImportBatchSequenceFirstResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun importSingleOrSequence(request: Event): EventsClient.ImportSingleOrSequenceResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.post("single") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      receivedResponse = response
      return when (response.status.value) {
        202 -> EventsClient.ImportSingleOrSequenceResponseSuccess(response.headers)
        else -> EventsClient.ImportSingleOrSequenceResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return EventsClient.ImportSingleOrSequenceResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun listLegacyEvents(): EventsClient.ListLegacyEventsResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.`get`("legacy") {
        accept(ContentType.parse("application/x-ndjson"))
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> EventsClient.ListLegacyEventsResponseSuccess(decodeJsonSequence<Event>(response.bodyAsChannel()).toList(), response.headers)
        else -> EventsClient.ListLegacyEventsResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return EventsClient.ListLegacyEventsResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun <T> listLegacyEventsStreaming(block: suspend (EventsClient.ListLegacyEventsStreamingResponse) -> T): T {
    var receivedResponse: HttpResponse? = null
    var blockInvoked = false
    try {
      return configuration.client.prepareGet("legacy") {
        accept(ContentType.parse("application/x-ndjson"))
      }.execute { response ->
        receivedResponse = response
        val result: EventsClient.ListLegacyEventsStreamingResponse = when (response.status.value) {
          200 -> EventsClient.ListLegacyEventsStreamingResponseSuccess(decodeJsonSequence<Event>(response.bodyAsChannel()), response.headers)
          else -> EventsClient.ListLegacyEventsStreamingResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response, 1_048_576L))
        }
        blockInvoked = true
        block(result)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      if (blockInvoked) throw e
      configuration.exceptionLogger(e)
      return block(EventsClient.ListLegacyEventsStreamingResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = null,
        cause = e,
      ))
    }
  }

  private inline fun <reified T> decodeJsonSequence(channel: ByteReadChannel): Flow<T> = flow {
    while (true) {
      val line = channel.readLine() ?: break
      if (line.isNotBlank()) emit(configuration.json.decodeFromString<T>(line))
    }
  }

  private inline fun <reified T> decodeJsonTextSequence(channel: ByteReadChannel): Flow<T> = flow {
    val record = StringBuilder()
    while (true) {
      val line = channel.readLine() ?: break
      line.split("\u001e").forEachIndexed { index, part ->
        if (index > 0) {
          if (record.isNotBlank()) emit(configuration.json.decodeFromString<T>(record.toString()))
          record.clear()
        }
        record.append(part).append('\n')
      }
    }
    if (record.isNotBlank()) emit(configuration.json.decodeFromString<T>(record.toString()))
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
