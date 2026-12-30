package path.parameters.api.client

import io.ktor.client.request.`get`
import io.ktor.client.request.put
import io.ktor.http.Headers
import io.ktor.http.encodeURLPathPart
import kotlin.Boolean
import kotlin.Int
import kotlin.Long
import kotlin.String
import kotlin.Unit
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient
import path.parameters.api.client.ClientConfiguration.Companion.defaultClientConfiguration
import path.parameters.api.model.ChannelKind
import io.ktor.client.request.`header` as setHeader

public interface MessageClient {
  public suspend fun getMessage(
    channelId: ChannelKind,
    messageId: String,
    locale: String? = null,
    xTrace: String? = null,
  ): GetMessageResponse

  public suspend fun updateMessage(
    channelId: ChannelKind,
    messageId: Long,
    locale: String,
    silent: Boolean? = null,
    xTrace: String? = null,
  ): UpdateMessageResponse

  public suspend fun getFile(
    tenant: String,
    name: String,
    ext: String,
  ): GetFileResponse

  public suspend fun getUndeclared(): GetUndeclaredResponse

  @Serializable
  public sealed class GetMessageResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetMessageResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetMessageResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class GetMessageResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetMessageResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class UpdateMessageResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class UpdateMessageResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : UpdateMessageResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class UpdateMessageResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : UpdateMessageResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class GetFileResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetFileResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetFileResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class GetFileResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetFileResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class GetUndeclaredResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetUndeclaredResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetUndeclaredResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class GetUndeclaredResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetUndeclaredResponse(),
      OperationResponseUnknownFailure
}

public fun MessageClient(configuration: ClientConfiguration = defaultClientConfiguration): MessageClient = DefaultMessageClient(configuration)

public class DefaultMessageClient(
  private val configuration: ClientConfiguration = defaultClientConfiguration,
) : MessageClient {
  override suspend fun getMessage(
    channelId: ChannelKind,
    messageId: String,
    locale: String?,
    xTrace: String?,
  ): MessageClient.GetMessageResponse {
    try {
      val response = configuration.client.`get`("channels/{channel_id}/messages/{message_id}".replace("/{channel_id}", "/${channelId.serialName().encodeURLPathPart()}").replace("/{message_id}", "/${messageId.encodeURLPathPart()}")) {
        if (xTrace != null) {
          setHeader("X-Trace", xTrace)
        }
        url {
          if (locale != null) {
            parameters.append("locale", locale)
          }
        }
      }
      return when (response.status.value) {
        204 -> MessageClient.GetMessageResponseSuccess(response.headers)
        else -> MessageClient.GetMessageResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return MessageClient.GetMessageResponseUnknownFailure(500)
    }
  }

  override suspend fun updateMessage(
    channelId: ChannelKind,
    messageId: Long,
    locale: String,
    silent: Boolean?,
    xTrace: String?,
  ): MessageClient.UpdateMessageResponse {
    try {
      val response = configuration.client.put("channels/{channel_id}/messages/{message_id}".replace("/{channel_id}", "/${channelId.serialName().encodeURLPathPart()}").replace("/{message_id}", "/${messageId.toString().encodeURLPathPart()}")) {
        if (xTrace != null) {
          setHeader("X-Trace", xTrace)
        }
        url {
          parameters.append("locale", locale)
          if (silent != null) {
            parameters.append("silent", silent.toString())
          }
        }
      }
      return when (response.status.value) {
        204 -> MessageClient.UpdateMessageResponseSuccess(response.headers)
        else -> MessageClient.UpdateMessageResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return MessageClient.UpdateMessageResponseUnknownFailure(500)
    }
  }

  override suspend fun getFile(
    tenant: String,
    name: String,
    ext: String,
  ): MessageClient.GetFileResponse {
    try {
      val response = configuration.client.`get`("{tenant}/files/{name}.{ext}".replace("{tenant}", "${tenant.encodeURLPathPart()}").replace("/{name}", "/${name.encodeURLPathPart()}").replace("{ext}", "${ext.encodeURLPathPart()}")) {
      }
      return when (response.status.value) {
        204 -> MessageClient.GetFileResponseSuccess(response.headers)
        else -> MessageClient.GetFileResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return MessageClient.GetFileResponseUnknownFailure(500)
    }
  }

  override suspend fun getUndeclared(): MessageClient.GetUndeclaredResponse {
    try {
      val response = configuration.client.`get`("undeclared/{id}") {
      }
      return when (response.status.value) {
        204 -> MessageClient.GetUndeclaredResponseSuccess(response.headers)
        else -> MessageClient.GetUndeclaredResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return MessageClient.GetUndeclaredResponseUnknownFailure(500)
    }
  }
}
