package invalid.names.api.client

import invalid.names.api.client.ClientConfiguration.Companion.defaultClientConfiguration
import invalid.names.api.model.AlertsAnyResponse
import invalid.names.api.model.BillingAlert_2
import io.ktor.client.call.body
import io.ktor.client.request.`get`
import io.ktor.client.request.post
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.Headers
import io.ktor.http.contentType
import kotlin.Int
import kotlin.String
import kotlin.Unit
import kotlin.collections.List
import kotlin.coroutines.cancellation.CancellationException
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
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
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
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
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
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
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
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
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
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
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
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetBResponse(),
      OperationResponseUnknownFailure
}

public fun AlertClient(configuration: ClientConfiguration = defaultClientConfiguration): AlertClient = DefaultAlertClient(configuration)

public class DefaultAlertClient(
  private val configuration: ClientConfiguration = defaultClientConfiguration,
) : AlertClient {
  override suspend fun alertsListAll(): AlertClient.AlertsListAllResponse {
    try {
      val response = configuration.client.`get`("alerts") {
      }
      return when (response.status.value) {
        200 -> AlertClient.AlertsListAllResponseSuccess(response.body<List<BillingAlert_2>>(), response.headers)
        else -> AlertClient.AlertsListAllResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return AlertClient.AlertsListAllResponseUnknownFailure(500)
    }
  }

  override suspend fun alertsCreate(request: JsonElement): AlertClient.AlertsCreateResponse {
    try {
      val response = configuration.client.post("alerts") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      return when (response.status.value) {
        200 -> AlertClient.AlertsCreateResponseSuccess(response.body<BillingAlert_2>(), response.headers)
        else -> AlertClient.AlertsCreateResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return AlertClient.AlertsCreateResponseUnknownFailure(500)
    }
  }

  override suspend fun alertsMetadata(): AlertClient.AlertsMetadataResponse {
    try {
      val response = configuration.client.put("alerts/metadata") {
      }
      return when (response.status.value) {
        200 -> AlertClient.AlertsMetadataResponseSuccess(response.headers)
        else -> AlertClient.AlertsMetadataResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return AlertClient.AlertsMetadataResponseUnknownFailure(500)
    }
  }

  override suspend fun alertsAny(configurationParameter: String?): AlertClient.AlertsAnyResponse {
    try {
      val response = configuration.client.`get`("alerts/any") {
        url {
          if (configurationParameter != null) {
            parameters.append("configuration", configurationParameter)
          }
        }
      }
      return when (response.status.value) {
        200 -> AlertClient.AlertsAnyResponseSuccess(response.body<AlertsAnyResponse>(), response.headers)
        else -> AlertClient.AlertsAnyResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return AlertClient.AlertsAnyResponseUnknownFailure(500)
    }
  }

  override suspend fun getA(): AlertClient.GetAResponse {
    try {
      val response = configuration.client.`get`("a") {
      }
      return when (response.status.value) {
        200 -> AlertClient.GetAResponseSuccess(response.headers)
        else -> AlertClient.GetAResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return AlertClient.GetAResponseUnknownFailure(500)
    }
  }

  override suspend fun getB(): AlertClient.GetBResponse {
    try {
      val response = configuration.client.`get`("b") {
      }
      return when (response.status.value) {
        200 -> AlertClient.GetBResponseSuccess(response.headers)
        else -> AlertClient.GetBResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return AlertClient.GetBResponseUnknownFailure(500)
    }
  }
}
