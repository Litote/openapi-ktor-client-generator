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
import sse.api.model.Problem

public interface MessagesClient {
  public suspend fun streamMessages(block: suspend ClientSSESession.() -> Unit)

  /**
   *
   * Returns the server-sent events of the stream, decoded according to their `event` field. The request is sent when the flow is collected. An error (a response that is not a 2xx event stream, an event that cannot be decoded) is thrown by the collection, not passed to `exceptionLogger`.
   */
  public fun streamMessages(): Flow<StreamMessagesEvent>

  /**
   * A server-sent event of [streamMessages].
   */
  public sealed interface StreamMessagesEvent {
    public val event: String?

    public val id: String?

    public val retry: Long?

    public data class Error(
      public val `data`: Problem,
      override val id: String? = null,
      override val retry: Long? = null,
    ) : StreamMessagesEvent {
      override val event: String?
        get() = "error"
    }

    public data class Default(
      public val `data`: String,
      override val event: String? = null,
      override val id: String? = null,
      override val retry: Long? = null,
    ) : StreamMessagesEvent
  }
}

public fun MessagesClient(configuration: ClientConfiguration = defaultClientConfiguration): MessagesClient = DefaultMessagesClient(configuration)

public class DefaultMessagesClient(
  private val configuration: ClientConfiguration = defaultClientConfiguration,
) : MessagesClient {
  override suspend fun streamMessages(block: suspend ClientSSESession.() -> Unit) {
    try {
      configuration.client.sse(urlString = "messages") {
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

  override fun streamMessages(): Flow<MessagesClient.StreamMessagesEvent> = channelFlow {
    configuration.client.sse(urlString = "messages") {
      incoming.collect { serverSentEvent ->
        send(when (serverSentEvent.event) {
              "error" -> MessagesClient.StreamMessagesEvent.Error(configuration.json.decodeFromString<Problem>(serverSentEvent.`data`.orEmpty()), serverSentEvent.id, serverSentEvent.retry)
              else -> MessagesClient.StreamMessagesEvent.Default(serverSentEvent.`data`.orEmpty(), serverSentEvent.event, serverSentEvent.id, serverSentEvent.retry)
            })
      }
    }
  }
}
