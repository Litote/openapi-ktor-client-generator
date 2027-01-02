package sse.api.client

import io.ktor.client.plugins.sse.ClientSSESession
import io.ktor.client.plugins.sse.sse
import kotlin.Exception
import kotlin.String
import kotlin.Unit
import kotlin.coroutines.cancellation.CancellationException
import sse.api.client.ClientConfiguration.Companion.defaultClientConfiguration

public interface RawClient {
  /**
   * Events without item schema
   */
  public suspend fun streamRaw(channel: String? = null, block: suspend ClientSSESession.() -> Unit)
}

public fun RawClient(configuration: ClientConfiguration = defaultClientConfiguration): RawClient = DefaultRawClient(configuration)

public class DefaultRawClient(
  private val configuration: ClientConfiguration = defaultClientConfiguration,
) : RawClient {
  override suspend fun streamRaw(channel: String?, block: suspend ClientSSESession.() -> Unit) {
    try {
      configuration.client.sse(urlString = "raw", request = {
        url {
          if (channel != null) {
            parameters.append("channel", channel)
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
}
