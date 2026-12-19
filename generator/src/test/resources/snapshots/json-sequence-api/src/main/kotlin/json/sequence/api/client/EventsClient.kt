package json.sequence.api.client

import io.ktor.client.call.body
import io.ktor.client.request.`get`
import io.ktor.client.request.accept
import io.ktor.client.request.post
import io.ktor.client.request.prepareGet
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsChannel
import io.ktor.http.ContentType
import io.ktor.http.Headers
import io.ktor.http.content.TextContent
import io.ktor.utils.io.ByteReadChannel
import io.ktor.utils.io.readLine
import json.sequence.api.client.ClientConfiguration.Companion.defaultClientConfiguration
import json.sequence.api.model.Error
import json.sequence.api.model.Event
import kotlin.Int
import kotlin.Long
import kotlin.Unit
import kotlin.collections.List
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.toList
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

  public suspend fun listRecords(): ListRecordsResponse

  public suspend fun <T> listRecordsStreaming(block: suspend (ListRecordsStreamingResponse) -> T): T

  public suspend fun replaceRecords(request: List<Event>? = null): ReplaceRecordsResponse

  public suspend fun listPrettyRecords(): ListPrettyRecordsResponse

  public suspend fun <T> listPrettyRecordsStreaming(block: suspend (ListPrettyRecordsStreamingResponse) -> T): T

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
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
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
    override val statusCode: Int,
    override val headers: Headers = Headers.Empty,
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
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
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
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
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
    override val statusCode: Int,
    override val headers: Headers = Headers.Empty,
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
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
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
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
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
    override val statusCode: Int,
    override val headers: Headers = Headers.Empty,
  ) : ListPrettyRecordsStreamingResponse(),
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
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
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
    override val statusCode: Int,
    override val headers: Headers = Headers.Empty,
  ) : ListLegacyEventsStreamingResponse(),
      OperationResponseUnknownFailure
}

public fun EventsClient(configuration: ClientConfiguration = defaultClientConfiguration): EventsClient = DefaultEventsClient(configuration)

public class DefaultEventsClient(
  private val configuration: ClientConfiguration = defaultClientConfiguration,
) : EventsClient {
  override suspend fun listEvents(since: Long?): EventsClient.ListEventsResponse {
    try {
      val response = configuration.client.`get`("events") {
        accept(ContentType.parse("application/x-ndjson"))
        url {
          if (since != null) {
            parameters.append("since", since.toString())
          }
        }
      }
      return when (response.status.value) {
        200 -> EventsClient.ListEventsResponseSuccess(decodeJsonSequence<Event>(response.bodyAsChannel()).toList(), response.headers)
        404 -> EventsClient.ListEventsResponseFailure(response.body<Error>(), response.headers)
        else -> EventsClient.ListEventsResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return EventsClient.ListEventsResponseUnknownFailure(500)
    }
  }

  override suspend fun <T> listEventsStreaming(since: Long?, block: suspend (EventsClient.ListEventsStreamingResponse) -> T): T {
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
        val result: EventsClient.ListEventsStreamingResponse = when (response.status.value) {
          200 -> EventsClient.ListEventsStreamingResponseSuccess(decodeJsonSequence<Event>(response.bodyAsChannel()), response.headers)
          404 -> EventsClient.ListEventsStreamingResponseFailure(response.body<Error>(), response.headers)
          else -> EventsClient.ListEventsStreamingResponseUnknownFailure(response.status.value, response.headers)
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
      return block(EventsClient.ListEventsStreamingResponseUnknownFailure(500))
    }
  }

  override suspend fun importEvents(request: List<Event>): EventsClient.ImportEventsResponse {
    try {
      val response = configuration.client.post("events") {
        setBody(TextContent(request.joinToString(separator = "") { item -> configuration.json.encodeToString(item) + "\n" }, ContentType.parse("application/x-ndjson")))
      }
      return when (response.status.value) {
        202 -> EventsClient.ImportEventsResponseSuccess(response.headers)
        else -> EventsClient.ImportEventsResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return EventsClient.ImportEventsResponseUnknownFailure(500)
    }
  }

  override suspend fun listRecords(): EventsClient.ListRecordsResponse {
    try {
      val response = configuration.client.`get`("records") {
        accept(ContentType.parse("application/json-seq"))
      }
      return when (response.status.value) {
        200 -> EventsClient.ListRecordsResponseSuccess(decodeJsonTextSequence<Event>(response.bodyAsChannel()).toList(), response.headers)
        else -> EventsClient.ListRecordsResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return EventsClient.ListRecordsResponseUnknownFailure(500)
    }
  }

  override suspend fun <T> listRecordsStreaming(block: suspend (EventsClient.ListRecordsStreamingResponse) -> T): T {
    var blockInvoked = false
    try {
      return configuration.client.prepareGet("records") {
        accept(ContentType.parse("application/json-seq"))
      }.execute { response ->
        val result: EventsClient.ListRecordsStreamingResponse = when (response.status.value) {
          200 -> EventsClient.ListRecordsStreamingResponseSuccess(decodeJsonTextSequence<Event>(response.bodyAsChannel()), response.headers)
          else -> EventsClient.ListRecordsStreamingResponseUnknownFailure(response.status.value, response.headers)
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
      return block(EventsClient.ListRecordsStreamingResponseUnknownFailure(500))
    }
  }

  override suspend fun replaceRecords(request: List<Event>?): EventsClient.ReplaceRecordsResponse {
    try {
      val response = configuration.client.put("records") {
        if (request != null) {
          setBody(TextContent(request.joinToString(separator = "") { item -> "\u001e" + configuration.json.encodeToString(item) + "\n" }, ContentType.parse("application/json-seq")))
        }
      }
      return when (response.status.value) {
        204 -> EventsClient.ReplaceRecordsResponseSuccess(response.headers)
        else -> EventsClient.ReplaceRecordsResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return EventsClient.ReplaceRecordsResponseUnknownFailure(500)
    }
  }

  override suspend fun listPrettyRecords(): EventsClient.ListPrettyRecordsResponse {
    try {
      val response = configuration.client.`get`("pretty-records") {
        accept(ContentType.parse("application/json-seq"))
      }
      return when (response.status.value) {
        200 -> EventsClient.ListPrettyRecordsResponseSuccess(decodeJsonTextSequence<Event>(response.bodyAsChannel()).toList(), response.headers)
        else -> EventsClient.ListPrettyRecordsResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return EventsClient.ListPrettyRecordsResponseUnknownFailure(500)
    }
  }

  override suspend fun <T> listPrettyRecordsStreaming(block: suspend (EventsClient.ListPrettyRecordsStreamingResponse) -> T): T {
    var blockInvoked = false
    try {
      return configuration.client.prepareGet("pretty-records") {
        accept(ContentType.parse("application/json-seq"))
      }.execute { response ->
        val result: EventsClient.ListPrettyRecordsStreamingResponse = when (response.status.value) {
          200 -> EventsClient.ListPrettyRecordsStreamingResponseSuccess(decodeJsonTextSequence<Event>(response.bodyAsChannel()), response.headers)
          else -> EventsClient.ListPrettyRecordsStreamingResponseUnknownFailure(response.status.value, response.headers)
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
      return block(EventsClient.ListPrettyRecordsStreamingResponseUnknownFailure(500))
    }
  }

  override suspend fun listLegacyEvents(): EventsClient.ListLegacyEventsResponse {
    try {
      val response = configuration.client.`get`("legacy") {
        accept(ContentType.parse("application/x-ndjson"))
      }
      return when (response.status.value) {
        200 -> EventsClient.ListLegacyEventsResponseSuccess(decodeJsonSequence<Event>(response.bodyAsChannel()).toList(), response.headers)
        else -> EventsClient.ListLegacyEventsResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return EventsClient.ListLegacyEventsResponseUnknownFailure(500)
    }
  }

  override suspend fun <T> listLegacyEventsStreaming(block: suspend (EventsClient.ListLegacyEventsStreamingResponse) -> T): T {
    var blockInvoked = false
    try {
      return configuration.client.prepareGet("legacy") {
        accept(ContentType.parse("application/x-ndjson"))
      }.execute { response ->
        val result: EventsClient.ListLegacyEventsStreamingResponse = when (response.status.value) {
          200 -> EventsClient.ListLegacyEventsStreamingResponseSuccess(decodeJsonSequence<Event>(response.bodyAsChannel()), response.headers)
          else -> EventsClient.ListLegacyEventsStreamingResponseUnknownFailure(response.status.value, response.headers)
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
      return block(EventsClient.ListLegacyEventsStreamingResponseUnknownFailure(500))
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
}
