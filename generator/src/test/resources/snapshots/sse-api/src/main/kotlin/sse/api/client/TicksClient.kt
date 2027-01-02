package sse.api.client

import io.ktor.client.plugins.sse.ClientSSESession
import io.ktor.client.plugins.sse.sse
import kotlin.Exception
import kotlin.Long
import kotlin.String
import kotlin.Unit
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.channelFlow
import sse.api.client.ClientConfiguration.Companion.defaultClientConfiguration
import sse.api.model.Tick

public interface TicksClient {
  public suspend fun streamTicks(block: suspend ClientSSESession.() -> Unit)

  /**
   *
   * Returns the server-sent events of the stream, decoded according to their `event` field. The request is sent when the flow is collected. An error (a response that is not a 2xx event stream, an event that cannot be decoded) is thrown by the collection, not passed to `exceptionLogger`.
   */
  public fun streamTicks(): Flow<StreamTicksEvent>

  public data class StreamTicksEvent(
    public val `data`: Tick,
    public val event: String? = null,
    public val id: String? = null,
    public val retry: Long? = null,
  )
}

public fun TicksClient(configuration: ClientConfiguration = defaultClientConfiguration): TicksClient = DefaultTicksClient(configuration)

public class DefaultTicksClient(
  private val configuration: ClientConfiguration = defaultClientConfiguration,
) : TicksClient {
  override suspend fun streamTicks(block: suspend ClientSSESession.() -> Unit) {
    try {
      configuration.client.sse(urlString = "ticks") {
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

  override fun streamTicks(): Flow<TicksClient.StreamTicksEvent> = channelFlow {
    configuration.client.sse(urlString = "ticks") {
      incoming.collect { serverSentEvent ->
        send(TicksClient.StreamTicksEvent(configuration.json.decodeFromString<Tick>(serverSentEvent.`data`.orEmpty()), serverSentEvent.event, serverSentEvent.id, serverSentEvent.retry))
      }
    }
  }
}
