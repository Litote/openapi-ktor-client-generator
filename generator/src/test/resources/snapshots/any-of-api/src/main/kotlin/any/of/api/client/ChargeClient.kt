package any.of.api.client

import any.of.api.client.ClientConfiguration.Companion.defaultClientConfiguration
import any.of.api.model.Animal
import any.of.api.model.Change
import any.of.api.model.Charge
import any.of.api.model.ChargeEvent
import any.of.api.model.Document
import any.of.api.model.GetPayloadResponseBody
import any.of.api.model.GetPersonResponseBody
import any.of.api.model.Method
import any.of.api.model.OptionalMethodValue
import any.of.api.model.PaymentRequestBody
import any.of.api.model.PaymentResponseBody
import any.of.api.model.SetPayloadRequestBody
import any.of.api.model.SetPersonRequestBody
import any.of.api.model.TrackedOrder
import io.ktor.client.call.body
import io.ktor.client.request.`get`
import io.ktor.client.request.forms.FormDataContent
import io.ktor.client.request.post
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsChannel
import io.ktor.http.ContentType
import io.ktor.http.Headers
import io.ktor.http.Parameters
import io.ktor.http.charset
import io.ktor.http.contentType
import io.ktor.utils.io.charsets.Charsets
import io.ktor.utils.io.core.readText
import io.ktor.utils.io.readAvailable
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
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.encodeToJsonElement

public interface ChargeClient {
  public suspend fun getCharge(): GetChargeResponse

  public suspend fun setCharge(request: Charge): SetChargeResponse

  public suspend fun getMethod(): GetMethodResponse

  public suspend fun setMethod(request: Method): SetMethodResponse

  public suspend fun getOptionalMethod(): GetOptionalMethodResponse

  public suspend fun setOptionalMethod(request: SetOptionalMethodRequest): SetOptionalMethodResponse

  public suspend fun getEvent(): GetEventResponse

  public suspend fun setEvent(request: ChargeEvent): SetEventResponse

  public suspend fun getAnimal(): GetAnimalResponse

  public suspend fun setAnimal(request: Animal): SetAnimalResponse

  public suspend fun getPayload(): GetPayloadResponse

  public suspend fun setPayload(request: SetPayloadRequestBody): SetPayloadResponse

  public suspend fun getPerson(): GetPersonResponse

  public suspend fun setPerson(request: SetPersonRequestBody): SetPersonResponse

  public suspend fun search(method: JsonElement? = null): SearchResponse

  public suspend fun submit(form: SubmitForm): SubmitResponse

  public suspend fun getPayment(): GetPaymentResponse

  public suspend fun setPayment(request: PaymentRequestBody): SetPaymentResponse

  public suspend fun getDocument(): GetDocumentResponse

  public suspend fun setDocument(request: Document): SetDocumentResponse

  public suspend fun getChange(): GetChangeResponse

  public suspend fun setChange(request: Change): SetChangeResponse

  public suspend fun getTracked(): GetTrackedResponse

  public suspend fun setTracked(request: TrackedOrder): SetTrackedResponse

  @Serializable
  public sealed class GetChargeResponse : OperationResponse<Charge> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetChargeResponseSuccess(
    override val body: Charge,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetChargeResponse(),
      OperationResponseSuccess<Charge>

  @Serializable
  public data class GetChargeResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : GetChargeResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class SetChargeResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class SetChargeResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : SetChargeResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class SetChargeResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : SetChargeResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class GetMethodResponse : OperationResponse<Method> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetMethodResponseSuccess(
    override val body: Method,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetMethodResponse(),
      OperationResponseSuccess<Method>

  @Serializable
  public data class GetMethodResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : GetMethodResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class SetMethodResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class SetMethodResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : SetMethodResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class SetMethodResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : SetMethodResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public data class GetOptionalMethodResponseBody(
    public val method: OptionalMethodValue? = null,
  )

  @Serializable
  public sealed class GetOptionalMethodResponse : OperationResponse<GetOptionalMethodResponseBody> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetOptionalMethodResponseSuccess(
    override val body: GetOptionalMethodResponseBody,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetOptionalMethodResponse(),
      OperationResponseSuccess<GetOptionalMethodResponseBody>

  @Serializable
  public data class GetOptionalMethodResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : GetOptionalMethodResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public data class SetOptionalMethodRequest(
    public val method: OptionalMethodValue? = null,
  )

  @Serializable
  public sealed class SetOptionalMethodResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class SetOptionalMethodResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : SetOptionalMethodResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class SetOptionalMethodResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : SetOptionalMethodResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class GetEventResponse : OperationResponse<ChargeEvent> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetEventResponseSuccess(
    override val body: ChargeEvent,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetEventResponse(),
      OperationResponseSuccess<ChargeEvent>

  @Serializable
  public data class GetEventResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : GetEventResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class SetEventResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class SetEventResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : SetEventResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class SetEventResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : SetEventResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class GetAnimalResponse : OperationResponse<Animal> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetAnimalResponseSuccess(
    override val body: Animal,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetAnimalResponse(),
      OperationResponseSuccess<Animal>

  @Serializable
  public data class GetAnimalResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : GetAnimalResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class SetAnimalResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class SetAnimalResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : SetAnimalResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class SetAnimalResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : SetAnimalResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class GetPayloadResponse : OperationResponse<GetPayloadResponseBody> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetPayloadResponseSuccess(
    override val body: GetPayloadResponseBody,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetPayloadResponse(),
      OperationResponseSuccess<GetPayloadResponseBody>

  @Serializable
  public data class GetPayloadResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : GetPayloadResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class SetPayloadResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class SetPayloadResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : SetPayloadResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class SetPayloadResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : SetPayloadResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class GetPersonResponse : OperationResponse<GetPersonResponseBody> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetPersonResponseSuccess(
    override val body: GetPersonResponseBody,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetPersonResponse(),
      OperationResponseSuccess<GetPersonResponseBody>

  @Serializable
  public data class GetPersonResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : GetPersonResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class SetPersonResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class SetPersonResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : SetPersonResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class SetPersonResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : SetPersonResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class SearchResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class SearchResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : SearchResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class SearchResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : SearchResponse(),
      OperationResponseUnknownFailure

  public data class SubmitForm(
    public val amount: JsonElement,
  )

  @Serializable
  public sealed class SubmitResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class SubmitResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : SubmitResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class SubmitResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : SubmitResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class GetPaymentResponse : OperationResponse<PaymentResponseBody> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetPaymentResponseSuccess(
    override val body: PaymentResponseBody,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetPaymentResponse(),
      OperationResponseSuccess<PaymentResponseBody>

  @Serializable
  public data class GetPaymentResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : GetPaymentResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class SetPaymentResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class SetPaymentResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : SetPaymentResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class SetPaymentResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : SetPaymentResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class GetDocumentResponse : OperationResponse<Document> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetDocumentResponseSuccess(
    override val body: Document,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetDocumentResponse(),
      OperationResponseSuccess<Document>

  @Serializable
  public data class GetDocumentResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : GetDocumentResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class SetDocumentResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class SetDocumentResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : SetDocumentResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class SetDocumentResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : SetDocumentResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class GetChangeResponse : OperationResponse<Change> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetChangeResponseSuccess(
    override val body: Change,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetChangeResponse(),
      OperationResponseSuccess<Change>

  @Serializable
  public data class GetChangeResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : GetChangeResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class SetChangeResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class SetChangeResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : SetChangeResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class SetChangeResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : SetChangeResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class GetTrackedResponse : OperationResponse<TrackedOrder> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetTrackedResponseSuccess(
    override val body: TrackedOrder,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetTrackedResponse(),
      OperationResponseSuccess<TrackedOrder>

  @Serializable
  public data class GetTrackedResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : GetTrackedResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class SetTrackedResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class SetTrackedResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : SetTrackedResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class SetTrackedResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : SetTrackedResponse(),
      OperationResponseUnknownFailure
}

public fun ChargeClient(configuration: ClientConfiguration = defaultClientConfiguration): ChargeClient = DefaultChargeClient(configuration)

public class DefaultChargeClient(
  private val configuration: ClientConfiguration = defaultClientConfiguration,
) : ChargeClient {
  override suspend fun getCharge(): ChargeClient.GetChargeResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.`get`("charge") {
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> ChargeClient.GetChargeResponseSuccess(response.body<Charge>(), response.headers)
        else -> ChargeClient.GetChargeResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ChargeClient.GetChargeResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun setCharge(request: Charge): ChargeClient.SetChargeResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.put("charge") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      receivedResponse = response
      return when (response.status.value) {
        204 -> ChargeClient.SetChargeResponseSuccess(response.headers)
        else -> ChargeClient.SetChargeResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ChargeClient.SetChargeResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun getMethod(): ChargeClient.GetMethodResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.`get`("method") {
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> ChargeClient.GetMethodResponseSuccess(response.body<Method>(), response.headers)
        else -> ChargeClient.GetMethodResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ChargeClient.GetMethodResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun setMethod(request: Method): ChargeClient.SetMethodResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.put("method") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      receivedResponse = response
      return when (response.status.value) {
        204 -> ChargeClient.SetMethodResponseSuccess(response.headers)
        else -> ChargeClient.SetMethodResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ChargeClient.SetMethodResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun getOptionalMethod(): ChargeClient.GetOptionalMethodResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.`get`("optional") {
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> ChargeClient.GetOptionalMethodResponseSuccess(response.body<ChargeClient.GetOptionalMethodResponseBody>(), response.headers)
        else -> ChargeClient.GetOptionalMethodResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ChargeClient.GetOptionalMethodResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun setOptionalMethod(request: ChargeClient.SetOptionalMethodRequest): ChargeClient.SetOptionalMethodResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.put("optional") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      receivedResponse = response
      return when (response.status.value) {
        204 -> ChargeClient.SetOptionalMethodResponseSuccess(response.headers)
        else -> ChargeClient.SetOptionalMethodResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ChargeClient.SetOptionalMethodResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun getEvent(): ChargeClient.GetEventResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.`get`("event") {
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> ChargeClient.GetEventResponseSuccess(response.body<ChargeEvent>(), response.headers)
        else -> ChargeClient.GetEventResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ChargeClient.GetEventResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun setEvent(request: ChargeEvent): ChargeClient.SetEventResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.put("event") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      receivedResponse = response
      return when (response.status.value) {
        204 -> ChargeClient.SetEventResponseSuccess(response.headers)
        else -> ChargeClient.SetEventResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ChargeClient.SetEventResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun getAnimal(): ChargeClient.GetAnimalResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.`get`("animal") {
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> ChargeClient.GetAnimalResponseSuccess(response.body<Animal>(), response.headers)
        else -> ChargeClient.GetAnimalResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ChargeClient.GetAnimalResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun setAnimal(request: Animal): ChargeClient.SetAnimalResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.put("animal") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      receivedResponse = response
      return when (response.status.value) {
        204 -> ChargeClient.SetAnimalResponseSuccess(response.headers)
        else -> ChargeClient.SetAnimalResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ChargeClient.SetAnimalResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun getPayload(): ChargeClient.GetPayloadResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.`get`("body") {
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> ChargeClient.GetPayloadResponseSuccess(response.body<GetPayloadResponseBody>(), response.headers)
        else -> ChargeClient.GetPayloadResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ChargeClient.GetPayloadResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun setPayload(request: SetPayloadRequestBody): ChargeClient.SetPayloadResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.put("body") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      receivedResponse = response
      return when (response.status.value) {
        204 -> ChargeClient.SetPayloadResponseSuccess(response.headers)
        else -> ChargeClient.SetPayloadResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ChargeClient.SetPayloadResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun getPerson(): ChargeClient.GetPersonResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.`get`("person") {
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> ChargeClient.GetPersonResponseSuccess(response.body<GetPersonResponseBody>(), response.headers)
        else -> ChargeClient.GetPersonResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ChargeClient.GetPersonResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun setPerson(request: SetPersonRequestBody): ChargeClient.SetPersonResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.put("person") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      receivedResponse = response
      return when (response.status.value) {
        204 -> ChargeClient.SetPersonResponseSuccess(response.headers)
        else -> ChargeClient.SetPersonResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ChargeClient.SetPersonResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun search(method: JsonElement?): ChargeClient.SearchResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.`get`("search") {
        url {
          if (method != null) {
            parameters.appendAll("method", configuration.json.encodeToJsonElement(method).toParameterValues())
          }
        }
      }
      receivedResponse = response
      return when (response.status.value) {
        204 -> ChargeClient.SearchResponseSuccess(response.headers)
        else -> ChargeClient.SearchResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ChargeClient.SearchResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun submit(form: ChargeClient.SubmitForm): ChargeClient.SubmitResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.post("search") {
        setBody(FormDataContent(Parameters.build {
        appendAll("amount", configuration.json.encodeToJsonElement(form.amount).toParameterValues())
        }))
      }
      receivedResponse = response
      return when (response.status.value) {
        204 -> ChargeClient.SubmitResponseSuccess(response.headers)
        else -> ChargeClient.SubmitResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ChargeClient.SubmitResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun getPayment(): ChargeClient.GetPaymentResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.`get`("payment") {
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> ChargeClient.GetPaymentResponseSuccess(response.body<PaymentResponseBody>(), response.headers)
        else -> ChargeClient.GetPaymentResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ChargeClient.GetPaymentResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun setPayment(request: PaymentRequestBody): ChargeClient.SetPaymentResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.put("payment") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      receivedResponse = response
      return when (response.status.value) {
        204 -> ChargeClient.SetPaymentResponseSuccess(response.headers)
        else -> ChargeClient.SetPaymentResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ChargeClient.SetPaymentResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun getDocument(): ChargeClient.GetDocumentResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.`get`("document") {
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> ChargeClient.GetDocumentResponseSuccess(response.body<Document>(), response.headers)
        else -> ChargeClient.GetDocumentResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ChargeClient.GetDocumentResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun setDocument(request: Document): ChargeClient.SetDocumentResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.put("document") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      receivedResponse = response
      return when (response.status.value) {
        204 -> ChargeClient.SetDocumentResponseSuccess(response.headers)
        else -> ChargeClient.SetDocumentResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ChargeClient.SetDocumentResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun getChange(): ChargeClient.GetChangeResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.`get`("change") {
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> ChargeClient.GetChangeResponseSuccess(response.body<Change>(), response.headers)
        else -> ChargeClient.GetChangeResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ChargeClient.GetChangeResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun setChange(request: Change): ChargeClient.SetChangeResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.put("change") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      receivedResponse = response
      return when (response.status.value) {
        204 -> ChargeClient.SetChangeResponseSuccess(response.headers)
        else -> ChargeClient.SetChangeResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ChargeClient.SetChangeResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun getTracked(): ChargeClient.GetTrackedResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.`get`("tracked") {
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> ChargeClient.GetTrackedResponseSuccess(response.body<TrackedOrder>(), response.headers)
        else -> ChargeClient.GetTrackedResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ChargeClient.GetTrackedResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun setTracked(request: TrackedOrder): ChargeClient.SetTrackedResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.put("tracked") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      receivedResponse = response
      return when (response.status.value) {
        204 -> ChargeClient.SetTrackedResponseSuccess(response.headers)
        else -> ChargeClient.SetTrackedResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ChargeClient.SetTrackedResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  private fun JsonElement.toParameterValues(): List<String> = when (this) {
    is JsonNull -> emptyList()
    is JsonPrimitive -> listOf(content)
    is JsonArray -> flatMap { it.toParameterValues() }
    is JsonObject -> listOf(toString())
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
