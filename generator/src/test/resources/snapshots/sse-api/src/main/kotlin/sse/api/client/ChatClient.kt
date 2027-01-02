package sse.api.client

import io.ktor.client.plugins.sse.ClientSSESession
import io.ktor.client.plugins.sse.sse
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.HttpMethod
import io.ktor.http.contentType
import kotlin.Exception
import kotlin.Long
import kotlin.String
import kotlin.Unit
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.channelFlow
import sse.api.client.ClientConfiguration.Companion.defaultClientConfiguration
import sse.api.model.Prompt

public interface ChatClient {
  /**
   * Streams the answer to a prompt sent in the request body
   */
  public suspend fun streamChat(request: Prompt, block: suspend ClientSSESession.() -> Unit)

  /**
   * Streams the answer to a prompt sent in the request body
   *
   * Returns the server-sent events of the stream, decoded according to their `event` field. The request is sent when the flow is collected. An error (a response that is not a 2xx event stream, an event that cannot be decoded) is thrown by the collection, not passed to `exceptionLogger`.
   */
  public fun streamChat(request: Prompt): Flow<StreamChatEvent>

  public data class StreamChatEvent(
    public val `data`: String,
    public val event: String? = null,
    public val id: String? = null,
    public val retry: Long? = null,
  )
}

public fun ChatClient(configuration: ClientConfiguration = defaultClientConfiguration): ChatClient = DefaultChatClient(configuration)

public class DefaultChatClient(
  private val configuration: ClientConfiguration = defaultClientConfiguration,
) : ChatClient {
  override suspend fun streamChat(request: Prompt, block: suspend ClientSSESession.() -> Unit) {
    try {
      configuration.client.sse(urlString = "chat", request = {
        this.method = HttpMethod.parse("POST")
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      ) {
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

  override fun streamChat(request: Prompt): Flow<ChatClient.StreamChatEvent> = channelFlow {
    configuration.client.sse(urlString = "chat", request = {
      this.method = HttpMethod.parse("POST")
      setBody(request)
      contentType(ContentType.Application.Json)
    }
    ) {
      incoming.collect { serverSentEvent ->
        send(ChatClient.StreamChatEvent(serverSentEvent.`data`.orEmpty(), serverSentEvent.event, serverSentEvent.id, serverSentEvent.retry))
      }
    }
  }
}
