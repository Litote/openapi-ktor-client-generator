package json.sequence.api.client

import io.ktor.client.request.`get`
import io.ktor.client.request.accept
import io.ktor.client.request.prepareGet
import io.ktor.client.statement.bodyAsChannel
import io.ktor.http.ContentType
import io.ktor.http.Headers
import io.ktor.utils.io.ByteReadChannel
import io.ktor.utils.io.readLine
import json.sequence.api.client.ClientConfiguration.Companion.defaultClientConfiguration
import kotlin.Int
import kotlin.String
import kotlin.collections.List
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.toList
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient

public interface LogsClient {
  public suspend fun tailLogs(): TailLogsResponse

  public suspend fun <T> tailLogsStreaming(block: suspend (TailLogsStreamingResponse) -> T): T

  @Serializable
  public data class TailLogsResponseItem(
    public val level: String? = null,
    public val message: String,
  )

  @Serializable
  public sealed class TailLogsResponse : OperationResponse<List<TailLogsResponseItem>> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class TailLogsResponseSuccess(
    override val body: List<TailLogsResponseItem>,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : TailLogsResponse(),
      OperationResponseSuccess<List<TailLogsResponseItem>>

  @Serializable
  public data class TailLogsResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : TailLogsResponse(),
      OperationResponseUnknownFailure

  public sealed class TailLogsStreamingResponse : OperationResponse<Flow<TailLogsResponseItem>> {
    abstract override val headers: Headers
  }

  public class TailLogsStreamingResponseSuccess(
    override val body: Flow<TailLogsResponseItem>,
    override val headers: Headers = Headers.Empty,
  ) : TailLogsStreamingResponse(),
      OperationResponseSuccess<Flow<TailLogsResponseItem>>

  public class TailLogsStreamingResponseUnknownFailure(
    override val statusCode: Int,
    override val headers: Headers = Headers.Empty,
  ) : TailLogsStreamingResponse(),
      OperationResponseUnknownFailure
}

public fun LogsClient(configuration: ClientConfiguration = defaultClientConfiguration): LogsClient = DefaultLogsClient(configuration)

public class DefaultLogsClient(
  private val configuration: ClientConfiguration = defaultClientConfiguration,
) : LogsClient {
  override suspend fun tailLogs(): LogsClient.TailLogsResponse {
    try {
      val response = configuration.client.`get`("logs") {
        accept(ContentType.parse("application/jsonl"))
      }
      return when (response.status.value) {
        200 -> LogsClient.TailLogsResponseSuccess(decodeJsonSequence<LogsClient.TailLogsResponseItem>(response.bodyAsChannel()).toList(), response.headers)
        else -> LogsClient.TailLogsResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return LogsClient.TailLogsResponseUnknownFailure(500)
    }
  }

  override suspend fun <T> tailLogsStreaming(block: suspend (LogsClient.TailLogsStreamingResponse) -> T): T {
    var blockInvoked = false
    try {
      return configuration.client.prepareGet("logs") {
        accept(ContentType.parse("application/jsonl"))
      }.execute { response ->
        val result: LogsClient.TailLogsStreamingResponse = when (response.status.value) {
          200 -> LogsClient.TailLogsStreamingResponseSuccess(decodeJsonSequence<LogsClient.TailLogsResponseItem>(response.bodyAsChannel()), response.headers)
          else -> LogsClient.TailLogsStreamingResponseUnknownFailure(response.status.value, response.headers)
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
      return block(LogsClient.TailLogsStreamingResponseUnknownFailure(500))
    }
  }

  private inline fun <reified T> decodeJsonSequence(channel: ByteReadChannel): Flow<T> = flow {
    while (true) {
      val line = channel.readLine() ?: break
      val record = line.trim().removePrefix("\u001e").trim()
      if (record.isNotEmpty()) emit(configuration.json.decodeFromString<T>(record))
    }
  }
}
