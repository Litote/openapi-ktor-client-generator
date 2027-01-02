package invalid.names.api.client

import invalid.names.api.client.ClientConfiguration.Companion.defaultClientConfiguration
import invalid.names.api.model.AlertsAnyResponse
import invalid.names.api.model.BillingAlert_2
import invalid.names.api.model.SharedAlert
import io.ktor.client.call.body
import io.ktor.client.request.`get`
import io.ktor.client.request.post
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsChannel
import io.ktor.http.ContentType
import io.ktor.http.Headers
import io.ktor.http.charset
import io.ktor.http.contentType
import io.ktor.http.encodeURLPathPart
import io.ktor.utils.io.charsets.Charsets
import io.ktor.utils.io.core.readText
import io.ktor.utils.io.readAvailable
import kotlin.Boolean
import kotlin.Exception
import kotlin.Int
import kotlin.Long
import kotlin.String
import kotlin.Throwable
import kotlin.Unit
import kotlin.collections.List
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.io.Buffer
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient
import kotlinx.serialization.json.JsonElement

public interface AlertClient {
  public suspend fun alertsListAll(): AlertsListAllResponse

  public suspend fun alertsCreate(request: JsonElement): AlertsCreateResponse

  public suspend fun alertsMetadata(): AlertsMetadataResponse

  public suspend fun alertsAny(configurationParameter: String? = null): AlertsAnyResponse

  public suspend fun getA(): GetAResponse

  public suspend fun getB(): GetBResponse

  public suspend fun getAlertShareV2(id: String, onlyNew: Boolean? = null): GetAlertShareV2Response

  @Serializable
  public sealed class AlertsListAllResponse : OperationResponse<List<BillingAlert_2>> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class AlertsListAllResponseSuccess(
    override val body: List<BillingAlert_2>,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : AlertsListAllResponse(),
      OperationResponseSuccess<List<BillingAlert_2>>

  @Serializable
  public data class AlertsListAllResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : AlertsListAllResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class AlertsCreateResponse : OperationResponse<BillingAlert_2> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class AlertsCreateResponseSuccess(
    override val body: BillingAlert_2,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : AlertsCreateResponse(),
      OperationResponseSuccess<BillingAlert_2>

  @Serializable
  public data class AlertsCreateResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : AlertsCreateResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class AlertsMetadataResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class AlertsMetadataResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : AlertsMetadataResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class AlertsMetadataResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : AlertsMetadataResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class AlertsAnyResponse : OperationResponse<invalid.names.api.model.AlertsAnyResponse> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class AlertsAnyResponseSuccess(
    override val body: invalid.names.api.model.AlertsAnyResponse,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : AlertsAnyResponse(),
      OperationResponseSuccess<invalid.names.api.model.AlertsAnyResponse>

  @Serializable
  public data class AlertsAnyResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : AlertsAnyResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class GetAResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetAResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetAResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class GetAResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : GetAResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class GetBResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetBResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetBResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class GetBResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : GetBResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class GetAlertShareV2Response : OperationResponse<SharedAlert> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetAlertShareV2ResponseSuccess(
    override val body: SharedAlert,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetAlertShareV2Response(),
      OperationResponseSuccess<SharedAlert>

  @Serializable
  public data class GetAlertShareV2ResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : GetAlertShareV2Response(),
      OperationResponseUnknownFailure
}

public fun AlertClient(configuration: ClientConfiguration = defaultClientConfiguration): AlertClient = DefaultAlertClient(configuration)

public class DefaultAlertClient(
  private val configuration: ClientConfiguration = defaultClientConfiguration,
) : AlertClient {
  override suspend fun alertsListAll(): AlertClient.AlertsListAllResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.`get`("alerts") {
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> AlertClient.AlertsListAllResponseSuccess(response.body<List<BillingAlert_2>>(), response.headers)
        else -> AlertClient.AlertsListAllResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return AlertClient.AlertsListAllResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun alertsCreate(request: JsonElement): AlertClient.AlertsCreateResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.post("alerts") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> AlertClient.AlertsCreateResponseSuccess(response.body<BillingAlert_2>(), response.headers)
        else -> AlertClient.AlertsCreateResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return AlertClient.AlertsCreateResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun alertsMetadata(): AlertClient.AlertsMetadataResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.put("alerts/metadata") {
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> AlertClient.AlertsMetadataResponseSuccess(response.headers)
        else -> AlertClient.AlertsMetadataResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return AlertClient.AlertsMetadataResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun alertsAny(configurationParameter: String?): AlertClient.AlertsAnyResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.`get`("alerts/any") {
        url {
          if (configurationParameter != null) {
            parameters.append("configuration", configurationParameter)
          }
        }
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> AlertClient.AlertsAnyResponseSuccess(response.body<AlertsAnyResponse>(), response.headers)
        else -> AlertClient.AlertsAnyResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return AlertClient.AlertsAnyResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun getA(): AlertClient.GetAResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.`get`("a") {
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> AlertClient.GetAResponseSuccess(response.headers)
        else -> AlertClient.GetAResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return AlertClient.GetAResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun getB(): AlertClient.GetBResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.`get`("b") {
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> AlertClient.GetBResponseSuccess(response.headers)
        else -> AlertClient.GetBResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return AlertClient.GetBResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun getAlertShareV2(id: String, onlyNew: Boolean?): AlertClient.GetAlertShareV2Response {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.`get`("alerts/{id}#share".replace("/{id}", "/${id.encodeURLPathPart()}")) {
        url {
          if (onlyNew != null) {
            parameters.append("only?new", onlyNew.toString())
          }
        }
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> AlertClient.GetAlertShareV2ResponseSuccess(response.body<SharedAlert>(), response.headers)
        else -> AlertClient.GetAlertShareV2ResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return AlertClient.GetAlertShareV2ResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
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
