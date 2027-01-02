package explicit.`null`.api.client

import explicit.`null`.api.client.ClientConfiguration.Companion.defaultClientConfiguration
import explicit.`null`.api.model.PaymentUpdate
import io.ktor.client.call.body
import io.ktor.client.request.post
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
import kotlin.OptIn
import kotlin.String
import kotlin.Throwable
import kotlin.Unit
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.io.Buffer
import kotlinx.serialization.EncodeDefault
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient

public interface PaymentClient {
  public suspend fun updatePayment(request: PaymentUpdate): UpdatePaymentResponse

  public suspend fun updateInline(request: UpdateInlineRequest): UpdateInlineResponse

  @Serializable
  public sealed class UpdatePaymentResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class UpdatePaymentResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : UpdatePaymentResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class UpdatePaymentResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : UpdatePaymentResponse(),
      OperationResponseUnknownFailure

  @Serializable
  @OptIn(ExperimentalSerializationApi::class)
  public data class UpdateInlineRequest(
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    public val comment: Optional<String?> = Optional.Absent,
  )

  @Serializable
  public data class UpdateInlineResponseBody(
    public val comment: String? = null,
  )

  @Serializable
  public sealed class UpdateInlineResponse : OperationResponse<UpdateInlineResponseBody> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class UpdateInlineResponseSuccess(
    override val body: UpdateInlineResponseBody,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : UpdateInlineResponse(),
      OperationResponseSuccess<UpdateInlineResponseBody>

  @Serializable
  public data class UpdateInlineResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : UpdateInlineResponse(),
      OperationResponseUnknownFailure
}

public fun PaymentClient(configuration: ClientConfiguration = defaultClientConfiguration): PaymentClient = DefaultPaymentClient(configuration)

public class DefaultPaymentClient(
  private val configuration: ClientConfiguration = defaultClientConfiguration,
) : PaymentClient {
  override suspend fun updatePayment(request: PaymentUpdate): PaymentClient.UpdatePaymentResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.post("payments") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      receivedResponse = response
      return when (response.status.value) {
        204 -> PaymentClient.UpdatePaymentResponseSuccess(response.headers)
        else -> PaymentClient.UpdatePaymentResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return PaymentClient.UpdatePaymentResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun updateInline(request: PaymentClient.UpdateInlineRequest): PaymentClient.UpdateInlineResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.post("inline") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> PaymentClient.UpdateInlineResponseSuccess(response.body<PaymentClient.UpdateInlineResponseBody>(), response.headers)
        else -> PaymentClient.UpdateInlineResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return PaymentClient.UpdateInlineResponseUnknownFailure(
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
