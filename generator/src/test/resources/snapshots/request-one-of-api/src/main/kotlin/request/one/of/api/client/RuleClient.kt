package request.one.of.api.client

import io.ktor.client.call.body
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.Headers
import io.ktor.http.contentType
import kotlin.Int
import kotlin.coroutines.cancellation.CancellationException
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
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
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
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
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
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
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
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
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
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : SendItemResponse(),
      OperationResponseUnknownFailure
}

public fun RuleClient(configuration: ClientConfiguration = defaultClientConfiguration): RuleClient = DefaultRuleClient(configuration)

public class DefaultRuleClient(
  private val configuration: ClientConfiguration = defaultClientConfiguration,
) : RuleClient {
  override suspend fun sendInline(request: SendInlineRequest): RuleClient.SendInlineResponse {
    try {
      val response = configuration.client.post("inline") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      return when (response.status.value) {
        200 -> RuleClient.SendInlineResponseSuccess(response.body<Creation>(), response.headers)
        else -> RuleClient.SendInlineResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return RuleClient.SendInlineResponseUnknownFailure(500)
    }
  }

  override suspend fun sendRule(request: Rule): RuleClient.SendRuleResponse {
    try {
      val response = configuration.client.post("rule") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      return when (response.status.value) {
        200 -> RuleClient.SendRuleResponseSuccess(response.body<Rule>(), response.headers)
        else -> RuleClient.SendRuleResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return RuleClient.SendRuleResponseUnknownFailure(500)
    }
  }

  override suspend fun sendPet(request: Pet): RuleClient.SendPetResponse {
    try {
      val response = configuration.client.post("pet") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      return when (response.status.value) {
        200 -> RuleClient.SendPetResponseSuccess(response.body<Pet>(), response.headers)
        else -> RuleClient.SendPetResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return RuleClient.SendPetResponseUnknownFailure(500)
    }
  }

  override suspend fun sendShape(request: Shape): RuleClient.SendShapeResponse {
    try {
      val response = configuration.client.post("shape") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      return when (response.status.value) {
        200 -> RuleClient.SendShapeResponseSuccess(response.body<Shape>(), response.headers)
        else -> RuleClient.SendShapeResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return RuleClient.SendShapeResponseUnknownFailure(500)
    }
  }

  override suspend fun sendItem(request: Item): RuleClient.SendItemResponse {
    try {
      val response = configuration.client.post("item") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      return when (response.status.value) {
        200 -> RuleClient.SendItemResponseSuccess(response.body<Item>(), response.headers)
        else -> RuleClient.SendItemResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return RuleClient.SendItemResponseUnknownFailure(500)
    }
  }
}
