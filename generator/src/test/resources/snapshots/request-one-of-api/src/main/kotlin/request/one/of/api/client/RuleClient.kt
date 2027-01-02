package request.one.of.api.client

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
import kotlin.String
import kotlin.Throwable
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.io.Buffer
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient
import request.one.of.api.client.ClientConfiguration.Companion.defaultClientConfiguration
import request.one.of.api.model.Creation
import request.one.of.api.model.Item
import request.one.of.api.model.Pet
import request.one.of.api.model.Rule
import request.one.of.api.model.SendInlineRequest
import request.one.of.api.model.Shape

public interface RuleClient {
  public suspend fun sendInline(request: SendInlineRequest): SendInlineResponse

  public suspend fun sendRule(request: Rule): SendRuleResponse

  public suspend fun sendPet(request: Pet): SendPetResponse

  public suspend fun sendShape(request: Shape): SendShapeResponse

  public suspend fun sendItem(request: Item): SendItemResponse

  @Serializable
  public sealed class SendInlineResponse : OperationResponse<Creation> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class SendInlineResponseSuccess(
    override val body: Creation,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : SendInlineResponse(),
      OperationResponseSuccess<Creation>

  @Serializable
  public data class SendInlineResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : SendInlineResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class SendRuleResponse : OperationResponse<Rule> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class SendRuleResponseSuccess(
    override val body: Rule,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : SendRuleResponse(),
      OperationResponseSuccess<Rule>

  @Serializable
  public data class SendRuleResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : SendRuleResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class SendPetResponse : OperationResponse<Pet> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class SendPetResponseSuccess(
    override val body: Pet,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : SendPetResponse(),
      OperationResponseSuccess<Pet>

  @Serializable
  public data class SendPetResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : SendPetResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class SendShapeResponse : OperationResponse<Shape> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class SendShapeResponseSuccess(
    override val body: Shape,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : SendShapeResponse(),
      OperationResponseSuccess<Shape>

  @Serializable
  public data class SendShapeResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : SendShapeResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class SendItemResponse : OperationResponse<Item> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class SendItemResponseSuccess(
    override val body: Item,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : SendItemResponse(),
      OperationResponseSuccess<Item>

  @Serializable
  public data class SendItemResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : SendItemResponse(),
      OperationResponseUnknownFailure
}

public fun RuleClient(configuration: ClientConfiguration = defaultClientConfiguration): RuleClient = DefaultRuleClient(configuration)

public class DefaultRuleClient(
  private val configuration: ClientConfiguration = defaultClientConfiguration,
) : RuleClient {
  override suspend fun sendInline(request: SendInlineRequest): RuleClient.SendInlineResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.post("inline") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> RuleClient.SendInlineResponseSuccess(response.body<Creation>(), response.headers)
        else -> RuleClient.SendInlineResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return RuleClient.SendInlineResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun sendRule(request: Rule): RuleClient.SendRuleResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.post("rule") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> RuleClient.SendRuleResponseSuccess(response.body<Rule>(), response.headers)
        else -> RuleClient.SendRuleResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return RuleClient.SendRuleResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun sendPet(request: Pet): RuleClient.SendPetResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.post("pet") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> RuleClient.SendPetResponseSuccess(response.body<Pet>(), response.headers)
        else -> RuleClient.SendPetResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return RuleClient.SendPetResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun sendShape(request: Shape): RuleClient.SendShapeResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.post("shape") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> RuleClient.SendShapeResponseSuccess(response.body<Shape>(), response.headers)
        else -> RuleClient.SendShapeResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return RuleClient.SendShapeResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun sendItem(request: Item): RuleClient.SendItemResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.post("item") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> RuleClient.SendItemResponseSuccess(response.body<Item>(), response.headers)
        else -> RuleClient.SendItemResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return RuleClient.SendItemResponseUnknownFailure(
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
