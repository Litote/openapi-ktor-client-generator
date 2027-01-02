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
import kotlinx.serialization.Serializable
import sse.api.client.ClientConfiguration.Companion.defaultClientConfiguration
import sse.api.model.Notification

public interface NotificationsClient {
  /**
   * Notifications, one event type per change
   */
  public suspend fun streamNotifications(since: Long? = null, block: suspend ClientSSESession.() -> Unit)

  /**
   * Notifications, one event type per change
   *
   * Returns the server-sent events of the stream, decoded according to their `event` field. The request is sent when the flow is collected. An error (a response that is not a 2xx event stream, an event that cannot be decoded) is thrown by the collection, not passed to `exceptionLogger`.
   */
  public fun streamNotifications(since: Long? = null): Flow<StreamNotificationsEvent>

  @Serializable
  public data class StreamNotificationsDeletedData(
    public val id: Long,
  )

  /**
   * A server-sent event of [streamNotifications].
   */
  public sealed interface StreamNotificationsEvent {
    public val event: String?

    public val id: String?

    public val retry: Long?

    public data class Created(
      public val `data`: Notification,
      override val id: String? = null,
      override val retry: Long? = null,
    ) : StreamNotificationsEvent {
      override val event: String?
        get() = "created"
    }

    public data class Deleted(
      public val `data`: StreamNotificationsDeletedData,
      override val id: String? = null,
      override val retry: Long? = null,
    ) : StreamNotificationsEvent {
      override val event: String?
        get() = "deleted"
    }

    public data class Ping(
      public val `data`: String,
      override val id: String? = null,
      override val retry: Long? = null,
    ) : StreamNotificationsEvent {
      override val event: String?
        get() = "ping"
    }

    public data class Unknown(
      public val `data`: String?,
      override val event: String? = null,
      override val id: String? = null,
      override val retry: Long? = null,
    ) : StreamNotificationsEvent
  }
}

public fun NotificationsClient(configuration: ClientConfiguration = defaultClientConfiguration): NotificationsClient = DefaultNotificationsClient(configuration)

public class DefaultNotificationsClient(
  private val configuration: ClientConfiguration = defaultClientConfiguration,
) : NotificationsClient {
  override suspend fun streamNotifications(since: Long?, block: suspend ClientSSESession.() -> Unit) {
    try {
      configuration.client.sse(urlString = "notifications", request = {
        url {
          if (since != null) {
            parameters.append("since", since.toString())
          }
        }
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

  override fun streamNotifications(since: Long?): Flow<NotificationsClient.StreamNotificationsEvent> = channelFlow {
    configuration.client.sse(urlString = "notifications", request = {
      url {
        if (since != null) {
          parameters.append("since", since.toString())
        }
      }
    }
    ) {
      incoming.collect { serverSentEvent ->
        send(when (serverSentEvent.event) {
              "created" -> NotificationsClient.StreamNotificationsEvent.Created(configuration.json.decodeFromString<Notification>(serverSentEvent.`data`.orEmpty()), serverSentEvent.id, serverSentEvent.retry)
              "deleted" -> NotificationsClient.StreamNotificationsEvent.Deleted(configuration.json.decodeFromString<NotificationsClient.StreamNotificationsDeletedData>(serverSentEvent.`data`.orEmpty()), serverSentEvent.id, serverSentEvent.retry)
              "ping" -> NotificationsClient.StreamNotificationsEvent.Ping(serverSentEvent.`data`.orEmpty(), serverSentEvent.id, serverSentEvent.retry)
              else -> NotificationsClient.StreamNotificationsEvent.Unknown(serverSentEvent.`data`, serverSentEvent.event, serverSentEvent.id, serverSentEvent.retry)
            })
      }
    }
  }
}
