package shared.properties.api.client

import io.ktor.client.call.body
import io.ktor.client.request.`get`
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsChannel
import io.ktor.http.ContentType
import io.ktor.http.Headers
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
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.io.Buffer
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient
import shared.properties.api.client.ClientConfiguration.Companion.defaultClientConfiguration
import shared.properties.api.model.Animal
import shared.properties.api.model.Event
import shared.properties.api.model.GetTransferResponse
import shared.properties.api.model.Holder
import shared.properties.api.model.Payment
import shared.properties.api.model.SetTransferRequest
import shared.properties.api.model.Shape
import shared.properties.api.model.ShapeBox
import shared.properties.api.model.Wallet

public interface ItemClient {
  public suspend fun getEvent(): GetEventResponse

  public suspend fun setEvent(request: Event): SetEventResponse

  public suspend fun getPayment(): GetPaymentResponse

  public suspend fun setPayment(request: Payment): SetPaymentResponse

  public suspend fun getWallet(): GetWalletResponse

  public suspend fun setWallet(request: Wallet): SetWalletResponse

  public suspend fun getShape(): GetShapeResponse

  public suspend fun setShape(request: Shape): SetShapeResponse

  public suspend fun getShapeBox(): GetShapeBoxResponse

  public suspend fun setShapeBox(request: ShapeBox): SetShapeBoxResponse

  public suspend fun getAnimal(): GetAnimalResponse

  public suspend fun setAnimal(request: Animal): SetAnimalResponse

  public suspend fun getHolder(): GetHolderResponse

  public suspend fun setHolder(request: Holder): SetHolderResponse

  public suspend fun getTransfer(): GetTransferResponse

  public suspend fun setTransfer(request: SetTransferRequest): SetTransferResponse

  @Serializable
  public sealed class GetEventResponse : OperationResponse<Event> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetEventResponseSuccess(
    override val body: Event,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetEventResponse(),
      OperationResponseSuccess<Event>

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
  public sealed class GetPaymentResponse : OperationResponse<Payment> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetPaymentResponseSuccess(
    override val body: Payment,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetPaymentResponse(),
      OperationResponseSuccess<Payment>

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
  public sealed class GetWalletResponse : OperationResponse<Wallet> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetWalletResponseSuccess(
    override val body: Wallet,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetWalletResponse(),
      OperationResponseSuccess<Wallet>

  @Serializable
  public data class GetWalletResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : GetWalletResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class SetWalletResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class SetWalletResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : SetWalletResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class SetWalletResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : SetWalletResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class GetShapeResponse : OperationResponse<Shape> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetShapeResponseSuccess(
    override val body: Shape,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetShapeResponse(),
      OperationResponseSuccess<Shape>

  @Serializable
  public data class GetShapeResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : GetShapeResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class SetShapeResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class SetShapeResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : SetShapeResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class SetShapeResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : SetShapeResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class GetShapeBoxResponse : OperationResponse<ShapeBox> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetShapeBoxResponseSuccess(
    override val body: ShapeBox,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetShapeBoxResponse(),
      OperationResponseSuccess<ShapeBox>

  @Serializable
  public data class GetShapeBoxResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : GetShapeBoxResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class SetShapeBoxResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class SetShapeBoxResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : SetShapeBoxResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class SetShapeBoxResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : SetShapeBoxResponse(),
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
  public sealed class GetHolderResponse : OperationResponse<Holder> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetHolderResponseSuccess(
    override val body: Holder,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetHolderResponse(),
      OperationResponseSuccess<Holder>

  @Serializable
  public data class GetHolderResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : GetHolderResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class SetHolderResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class SetHolderResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : SetHolderResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class SetHolderResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : SetHolderResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class GetTransferResponse : OperationResponse<shared.properties.api.model.GetTransferResponse> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetTransferResponseSuccess(
    override val body: shared.properties.api.model.GetTransferResponse,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetTransferResponse(),
      OperationResponseSuccess<shared.properties.api.model.GetTransferResponse>

  @Serializable
  public data class GetTransferResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : GetTransferResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class SetTransferResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class SetTransferResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : SetTransferResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class SetTransferResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : SetTransferResponse(),
      OperationResponseUnknownFailure
}

public fun ItemClient(configuration: ClientConfiguration = defaultClientConfiguration): ItemClient = DefaultItemClient(configuration)

public class DefaultItemClient(
  private val configuration: ClientConfiguration = defaultClientConfiguration,
) : ItemClient {
  override suspend fun getEvent(): ItemClient.GetEventResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.`get`("event") {
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> ItemClient.GetEventResponseSuccess(response.body<Event>(), response.headers)
        else -> ItemClient.GetEventResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ItemClient.GetEventResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun setEvent(request: Event): ItemClient.SetEventResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.put("event") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      receivedResponse = response
      return when (response.status.value) {
        204 -> ItemClient.SetEventResponseSuccess(response.headers)
        else -> ItemClient.SetEventResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ItemClient.SetEventResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun getPayment(): ItemClient.GetPaymentResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.`get`("payment") {
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> ItemClient.GetPaymentResponseSuccess(response.body<Payment>(), response.headers)
        else -> ItemClient.GetPaymentResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ItemClient.GetPaymentResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun setPayment(request: Payment): ItemClient.SetPaymentResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.put("payment") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      receivedResponse = response
      return when (response.status.value) {
        204 -> ItemClient.SetPaymentResponseSuccess(response.headers)
        else -> ItemClient.SetPaymentResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ItemClient.SetPaymentResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun getWallet(): ItemClient.GetWalletResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.`get`("wallet") {
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> ItemClient.GetWalletResponseSuccess(response.body<Wallet>(), response.headers)
        else -> ItemClient.GetWalletResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ItemClient.GetWalletResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun setWallet(request: Wallet): ItemClient.SetWalletResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.put("wallet") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      receivedResponse = response
      return when (response.status.value) {
        204 -> ItemClient.SetWalletResponseSuccess(response.headers)
        else -> ItemClient.SetWalletResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ItemClient.SetWalletResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun getShape(): ItemClient.GetShapeResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.`get`("shape") {
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> ItemClient.GetShapeResponseSuccess(response.body<Shape>(), response.headers)
        else -> ItemClient.GetShapeResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ItemClient.GetShapeResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun setShape(request: Shape): ItemClient.SetShapeResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.put("shape") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      receivedResponse = response
      return when (response.status.value) {
        204 -> ItemClient.SetShapeResponseSuccess(response.headers)
        else -> ItemClient.SetShapeResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ItemClient.SetShapeResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun getShapeBox(): ItemClient.GetShapeBoxResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.`get`("shapebox") {
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> ItemClient.GetShapeBoxResponseSuccess(response.body<ShapeBox>(), response.headers)
        else -> ItemClient.GetShapeBoxResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ItemClient.GetShapeBoxResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun setShapeBox(request: ShapeBox): ItemClient.SetShapeBoxResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.put("shapebox") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      receivedResponse = response
      return when (response.status.value) {
        204 -> ItemClient.SetShapeBoxResponseSuccess(response.headers)
        else -> ItemClient.SetShapeBoxResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ItemClient.SetShapeBoxResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun getAnimal(): ItemClient.GetAnimalResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.`get`("animal") {
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> ItemClient.GetAnimalResponseSuccess(response.body<Animal>(), response.headers)
        else -> ItemClient.GetAnimalResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ItemClient.GetAnimalResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun setAnimal(request: Animal): ItemClient.SetAnimalResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.put("animal") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      receivedResponse = response
      return when (response.status.value) {
        204 -> ItemClient.SetAnimalResponseSuccess(response.headers)
        else -> ItemClient.SetAnimalResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ItemClient.SetAnimalResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun getHolder(): ItemClient.GetHolderResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.`get`("holder") {
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> ItemClient.GetHolderResponseSuccess(response.body<Holder>(), response.headers)
        else -> ItemClient.GetHolderResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ItemClient.GetHolderResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun setHolder(request: Holder): ItemClient.SetHolderResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.put("holder") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      receivedResponse = response
      return when (response.status.value) {
        204 -> ItemClient.SetHolderResponseSuccess(response.headers)
        else -> ItemClient.SetHolderResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ItemClient.SetHolderResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun getTransfer(): ItemClient.GetTransferResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.`get`("transfer") {
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> ItemClient.GetTransferResponseSuccess(response.body<GetTransferResponse>(), response.headers)
        else -> ItemClient.GetTransferResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ItemClient.GetTransferResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun setTransfer(request: SetTransferRequest): ItemClient.SetTransferResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.put("transfer") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      receivedResponse = response
      return when (response.status.value) {
        204 -> ItemClient.SetTransferResponseSuccess(response.headers)
        else -> ItemClient.SetTransferResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ItemClient.SetTransferResponseUnknownFailure(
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
