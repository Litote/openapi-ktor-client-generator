package json.sequence.api.client

import io.ktor.client.request.`get`
import io.ktor.client.request.accept
import io.ktor.client.request.prepareGet
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsChannel
import io.ktor.http.ContentType
import io.ktor.http.Headers
import io.ktor.http.charset
import io.ktor.utils.io.ByteReadChannel
import io.ktor.utils.io.charsets.Charsets
import io.ktor.utils.io.core.readText
import io.ktor.utils.io.readAvailable
import io.ktor.utils.io.readLine
import json.sequence.api.client.ClientConfiguration.Companion.defaultClientConfiguration
import kotlin.Exception
import kotlin.Int
import kotlin.Long
import kotlin.String
import kotlin.Throwable
import kotlin.collections.List
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.toList
import kotlinx.io.Buffer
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
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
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
    override val statusCode: Int?,
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    override val cause: Throwable? = null,
  ) : TailLogsStreamingResponse(),
      OperationResponseUnknownFailure
}

public fun LogsClient(configuration: ClientConfiguration = defaultClientConfiguration): LogsClient = DefaultLogsClient(configuration)

public class DefaultLogsClient(
  private val configuration: ClientConfiguration = defaultClientConfiguration,
) : LogsClient {
  override suspend fun tailLogs(): LogsClient.TailLogsResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.`get`("logs") {
        accept(ContentType.parse("application/jsonl"))
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> LogsClient.TailLogsResponseSuccess(decodeJsonSequence<LogsClient.TailLogsResponseItem>(response.bodyAsChannel()).toList(), response.headers)
        else -> LogsClient.TailLogsResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return LogsClient.TailLogsResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun <T> tailLogsStreaming(block: suspend (LogsClient.TailLogsStreamingResponse) -> T): T {
    var receivedResponse: HttpResponse? = null
    var blockInvoked = false
    try {
      return configuration.client.prepareGet("logs") {
        accept(ContentType.parse("application/jsonl"))
      }.execute { response ->
        receivedResponse = response
        val result: LogsClient.TailLogsStreamingResponse = when (response.status.value) {
          200 -> LogsClient.TailLogsStreamingResponseSuccess(decodeJsonSequence<LogsClient.TailLogsResponseItem>(response.bodyAsChannel()), response.headers)
          else -> LogsClient.TailLogsStreamingResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response, 1_048_576L))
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
      return block(LogsClient.TailLogsStreamingResponseUnknownFailure(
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
