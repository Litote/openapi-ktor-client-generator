package one.of.values.api.client

import io.ktor.client.call.body
import io.ktor.client.request.`get`
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.Headers
import io.ktor.http.contentType
import kotlin.Int
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient
import one.of.values.api.client.ClientConfiguration.Companion.defaultClientConfiguration
import one.of.values.api.model.AnyContent
import one.of.values.api.model.Choice
import one.of.values.api.model.Scalar
import one.of.values.api.model.`Get-contentResponse`

public interface ContentClient {
  public suspend fun getContent(): GetContentResponse

  public suspend fun sendChoice(request: Choice): SendChoiceResponse

  public suspend fun getScalar(): GetScalarResponse

  public suspend fun getAny(): GetAnyResponse

  @Serializable
  public sealed class GetContentResponse : OperationResponse<`Get-contentResponse`> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetContentResponseSuccess(
    override val body: `Get-contentResponse`,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetContentResponse(),
      OperationResponseSuccess<`Get-contentResponse`>

  @Serializable
  public data class GetContentResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetContentResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class SendChoiceResponse : OperationResponse<Choice> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class SendChoiceResponseSuccess(
    override val body: Choice,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : SendChoiceResponse(),
      OperationResponseSuccess<Choice>

  @Serializable
  public data class SendChoiceResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : SendChoiceResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class GetScalarResponse : OperationResponse<Scalar> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetScalarResponseSuccess(
    override val body: Scalar,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetScalarResponse(),
      OperationResponseSuccess<Scalar>

  @Serializable
  public data class GetScalarResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetScalarResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class GetAnyResponse : OperationResponse<AnyContent> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetAnyResponseSuccess(
    override val body: AnyContent,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetAnyResponse(),
      OperationResponseSuccess<AnyContent>

  @Serializable
  public data class GetAnyResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetAnyResponse(),
      OperationResponseUnknownFailure
}

public fun ContentClient(configuration: ClientConfiguration = defaultClientConfiguration): ContentClient = DefaultContentClient(configuration)

public class DefaultContentClient(
  private val configuration: ClientConfiguration = defaultClientConfiguration,
) : ContentClient {
  override suspend fun getContent(): ContentClient.GetContentResponse {
    try {
      val response = configuration.client.`get`("content") {
      }
      return when (response.status.value) {
        200 -> ContentClient.GetContentResponseSuccess(response.body<`Get-contentResponse`>(), response.headers)
        else -> ContentClient.GetContentResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ContentClient.GetContentResponseUnknownFailure(500)
    }
  }

  override suspend fun sendChoice(request: Choice): ContentClient.SendChoiceResponse {
    try {
      val response = configuration.client.post("choice") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      return when (response.status.value) {
        200 -> ContentClient.SendChoiceResponseSuccess(response.body<Choice>(), response.headers)
        else -> ContentClient.SendChoiceResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ContentClient.SendChoiceResponseUnknownFailure(500)
    }
  }

  override suspend fun getScalar(): ContentClient.GetScalarResponse {
    try {
      val response = configuration.client.`get`("scalar") {
      }
      return when (response.status.value) {
        200 -> ContentClient.GetScalarResponseSuccess(response.body<Scalar>(), response.headers)
        else -> ContentClient.GetScalarResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ContentClient.GetScalarResponseUnknownFailure(500)
    }
  }

  override suspend fun getAny(): ContentClient.GetAnyResponse {
    try {
      val response = configuration.client.`get`("any") {
      }
      return when (response.status.value) {
        200 -> ContentClient.GetAnyResponseSuccess(response.body<AnyContent>(), response.headers)
        else -> ContentClient.GetAnyResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ContentClient.GetAnyResponseUnknownFailure(500)
    }
  }
}
