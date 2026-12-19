package json.sequence.api.client

import io.ktor.client.call.body
import io.ktor.client.request.`get`
import io.ktor.client.request.accept
import io.ktor.client.request.prepareGet
import io.ktor.client.statement.bodyAsChannel
import io.ktor.http.ContentType
import io.ktor.http.Headers
import io.ktor.utils.io.ByteReadChannel
import io.ktor.utils.io.readLine
import json.sequence.api.client.ClientConfiguration.Companion.defaultClientConfiguration
import json.sequence.api.model.Metric
import kotlin.ByteArray
import kotlin.Int
import kotlin.collections.List
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.toList
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient

public interface MetricsClient {
  public suspend fun streamMetrics(): StreamMetricsResponse

  public suspend fun <T> streamMetricsStreaming(block: suspend (StreamMetricsStreamingResponse) -> T): T

  public suspend fun downloadRaw(): DownloadRawResponse

  public suspend fun <T> downloadRawStreaming(block: suspend (DownloadRawStreamingResponse) -> T): T

  @Serializable
  public sealed class StreamMetricsResponse : OperationResponse<List<Metric>> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class StreamMetricsResponseSuccess(
    override val body: List<Metric>,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : StreamMetricsResponse(),
      OperationResponseSuccess<List<Metric>>

  @Serializable
  public data class StreamMetricsResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : StreamMetricsResponse(),
      OperationResponseUnknownFailure

  public sealed class StreamMetricsStreamingResponse : OperationResponse<Flow<Metric>> {
    abstract override val headers: Headers
  }

  public class StreamMetricsStreamingResponseSuccess(
    override val body: Flow<Metric>,
    override val headers: Headers = Headers.Empty,
  ) : StreamMetricsStreamingResponse(),
      OperationResponseSuccess<Flow<Metric>>

  public class StreamMetricsStreamingResponseUnknownFailure(
    override val statusCode: Int,
    override val headers: Headers = Headers.Empty,
  ) : StreamMetricsStreamingResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class DownloadRawResponse : OperationResponse<ByteArray> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class DownloadRawResponseSuccess(
    override val body: ByteArray,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : DownloadRawResponse(),
      OperationResponseSuccess<ByteArray>

  @Serializable
  public data class DownloadRawResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : DownloadRawResponse(),
      OperationResponseUnknownFailure

  public sealed class DownloadRawStreamingResponse : OperationResponse<ByteReadChannel> {
    abstract override val headers: Headers
  }

  public class DownloadRawStreamingResponseSuccess(
    override val body: ByteReadChannel,
    override val headers: Headers = Headers.Empty,
  ) : DownloadRawStreamingResponse(),
      OperationResponseSuccess<ByteReadChannel>

  public class DownloadRawStreamingResponseUnknownFailure(
    override val statusCode: Int,
    override val headers: Headers = Headers.Empty,
  ) : DownloadRawStreamingResponse(),
      OperationResponseUnknownFailure
}

public fun MetricsClient(configuration: ClientConfiguration = defaultClientConfiguration): MetricsClient = DefaultMetricsClient(configuration)

public class DefaultMetricsClient(
  private val configuration: ClientConfiguration = defaultClientConfiguration,
) : MetricsClient {
  override suspend fun streamMetrics(): MetricsClient.StreamMetricsResponse {
    try {
      val response = configuration.client.`get`("metrics") {
        accept(ContentType.parse("application/x-ndjson"))
      }
      return when (response.status.value) {
        200 -> MetricsClient.StreamMetricsResponseSuccess(decodeJsonSequence<Metric>(response.bodyAsChannel()).toList(), response.headers)
        else -> MetricsClient.StreamMetricsResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return MetricsClient.StreamMetricsResponseUnknownFailure(500)
    }
  }

  override suspend fun <T> streamMetricsStreaming(block: suspend (MetricsClient.StreamMetricsStreamingResponse) -> T): T {
    var blockInvoked = false
    try {
      return configuration.client.prepareGet("metrics") {
        accept(ContentType.parse("application/x-ndjson"))
      }.execute { response ->
        val result: MetricsClient.StreamMetricsStreamingResponse = when (response.status.value) {
          200 -> MetricsClient.StreamMetricsStreamingResponseSuccess(decodeJsonSequence<Metric>(response.bodyAsChannel()), response.headers)
          else -> MetricsClient.StreamMetricsStreamingResponseUnknownFailure(response.status.value, response.headers)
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
      return block(MetricsClient.StreamMetricsStreamingResponseUnknownFailure(500))
    }
  }

  override suspend fun downloadRaw(): MetricsClient.DownloadRawResponse {
    try {
      val response = configuration.client.`get`("raw") {
        accept(ContentType.parse("application/x-ndjson"))
      }
      return when (response.status.value) {
        200 -> MetricsClient.DownloadRawResponseSuccess(response.body<ByteArray>(), response.headers)
        else -> MetricsClient.DownloadRawResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return MetricsClient.DownloadRawResponseUnknownFailure(500)
    }
  }

  override suspend fun <T> downloadRawStreaming(block: suspend (MetricsClient.DownloadRawStreamingResponse) -> T): T {
    var blockInvoked = false
    try {
      return configuration.client.prepareGet("raw") {
        accept(ContentType.parse("application/x-ndjson"))
      }.execute { response ->
        val result: MetricsClient.DownloadRawStreamingResponse = when (response.status.value) {
          200 -> MetricsClient.DownloadRawStreamingResponseSuccess(response.bodyAsChannel(), response.headers)
          else -> MetricsClient.DownloadRawStreamingResponseUnknownFailure(response.status.value, response.headers)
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
      return block(MetricsClient.DownloadRawStreamingResponseUnknownFailure(500))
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
