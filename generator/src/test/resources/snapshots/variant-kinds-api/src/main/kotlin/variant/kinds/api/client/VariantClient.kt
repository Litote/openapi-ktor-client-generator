package variant.kinds.api.client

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
import variant.kinds.api.client.ClientConfiguration.Companion.defaultClientConfiguration
import variant.kinds.api.model.Error
import variant.kinds.api.model.Extension
import variant.kinds.api.model.Labels
import variant.kinds.api.model.Levels
import variant.kinds.api.model.Measure
import variant.kinds.api.model.OptionalMessage
import variant.kinds.api.model.Page
import variant.kinds.api.model.RankingRule
import variant.kinds.api.model.Ratio
import variant.kinds.api.model.Setting

public interface VariantClient {
  public suspend fun getError(): GetErrorResponse

  public suspend fun setError(request: Error): SetErrorResponse

  public suspend fun getLabels(): GetLabelsResponse

  public suspend fun setLabels(request: Labels): SetLabelsResponse

  public suspend fun getSetting(): GetSettingResponse

  public suspend fun setSetting(request: Setting): SetSettingResponse

  public suspend fun getPage(): GetPageResponse

  public suspend fun setPage(request: Page): SetPageResponse

  public suspend fun getOptionalMessage(): GetOptionalMessageResponse

  public suspend fun setOptionalMessage(request: OptionalMessage): SetOptionalMessageResponse

  public suspend fun getRankingRule(): GetRankingRuleResponse

  public suspend fun setRankingRule(request: RankingRule): SetRankingRuleResponse

  public suspend fun getExtension(): GetExtensionResponse

  public suspend fun setExtension(request: Extension): SetExtensionResponse

  public suspend fun getLevels(): GetLevelsResponse

  public suspend fun setLevels(request: Levels): SetLevelsResponse

  public suspend fun getMeasure(): GetMeasureResponse

  public suspend fun setMeasure(request: Measure): SetMeasureResponse

  public suspend fun getRatio(): GetRatioResponse

  public suspend fun setRatio(request: Ratio): SetRatioResponse

  @Serializable
  public sealed class GetErrorResponse : OperationResponse<Error> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetErrorResponseSuccess(
    override val body: Error,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetErrorResponse(),
      OperationResponseSuccess<Error>

  @Serializable
  public data class GetErrorResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : GetErrorResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class SetErrorResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class SetErrorResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : SetErrorResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class SetErrorResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : SetErrorResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class GetLabelsResponse : OperationResponse<Labels> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetLabelsResponseSuccess(
    override val body: Labels,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetLabelsResponse(),
      OperationResponseSuccess<Labels>

  @Serializable
  public data class GetLabelsResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : GetLabelsResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class SetLabelsResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class SetLabelsResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : SetLabelsResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class SetLabelsResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : SetLabelsResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class GetSettingResponse : OperationResponse<Setting> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetSettingResponseSuccess(
    override val body: Setting,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetSettingResponse(),
      OperationResponseSuccess<Setting>

  @Serializable
  public data class GetSettingResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : GetSettingResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class SetSettingResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class SetSettingResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : SetSettingResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class SetSettingResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : SetSettingResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class GetPageResponse : OperationResponse<Page> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetPageResponseSuccess(
    override val body: Page,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetPageResponse(),
      OperationResponseSuccess<Page>

  @Serializable
  public data class GetPageResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : GetPageResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class SetPageResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class SetPageResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : SetPageResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class SetPageResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : SetPageResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class GetOptionalMessageResponse : OperationResponse<OptionalMessage> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetOptionalMessageResponseSuccess(
    override val body: OptionalMessage,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetOptionalMessageResponse(),
      OperationResponseSuccess<OptionalMessage>

  @Serializable
  public data class GetOptionalMessageResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : GetOptionalMessageResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class SetOptionalMessageResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class SetOptionalMessageResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : SetOptionalMessageResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class SetOptionalMessageResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : SetOptionalMessageResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class GetRankingRuleResponse : OperationResponse<RankingRule> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetRankingRuleResponseSuccess(
    override val body: RankingRule,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetRankingRuleResponse(),
      OperationResponseSuccess<RankingRule>

  @Serializable
  public data class GetRankingRuleResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : GetRankingRuleResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class SetRankingRuleResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class SetRankingRuleResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : SetRankingRuleResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class SetRankingRuleResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : SetRankingRuleResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class GetExtensionResponse : OperationResponse<Extension> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetExtensionResponseSuccess(
    override val body: Extension,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetExtensionResponse(),
      OperationResponseSuccess<Extension>

  @Serializable
  public data class GetExtensionResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : GetExtensionResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class SetExtensionResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class SetExtensionResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : SetExtensionResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class SetExtensionResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : SetExtensionResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class GetLevelsResponse : OperationResponse<Levels> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetLevelsResponseSuccess(
    override val body: Levels,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetLevelsResponse(),
      OperationResponseSuccess<Levels>

  @Serializable
  public data class GetLevelsResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : GetLevelsResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class SetLevelsResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class SetLevelsResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : SetLevelsResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class SetLevelsResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : SetLevelsResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class GetMeasureResponse : OperationResponse<Measure> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetMeasureResponseSuccess(
    override val body: Measure,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetMeasureResponse(),
      OperationResponseSuccess<Measure>

  @Serializable
  public data class GetMeasureResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : GetMeasureResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class SetMeasureResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class SetMeasureResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : SetMeasureResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class SetMeasureResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : SetMeasureResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class GetRatioResponse : OperationResponse<Ratio> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetRatioResponseSuccess(
    override val body: Ratio,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetRatioResponse(),
      OperationResponseSuccess<Ratio>

  @Serializable
  public data class GetRatioResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : GetRatioResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class SetRatioResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class SetRatioResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : SetRatioResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class SetRatioResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : SetRatioResponse(),
      OperationResponseUnknownFailure
}

public fun VariantClient(configuration: ClientConfiguration = defaultClientConfiguration): VariantClient = DefaultVariantClient(configuration)

public class DefaultVariantClient(
  private val configuration: ClientConfiguration = defaultClientConfiguration,
) : VariantClient {
  override suspend fun getError(): VariantClient.GetErrorResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.`get`("error") {
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> VariantClient.GetErrorResponseSuccess(response.body<Error>(), response.headers)
        else -> VariantClient.GetErrorResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return VariantClient.GetErrorResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun setError(request: Error): VariantClient.SetErrorResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.put("error") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      receivedResponse = response
      return when (response.status.value) {
        204 -> VariantClient.SetErrorResponseSuccess(response.headers)
        else -> VariantClient.SetErrorResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return VariantClient.SetErrorResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun getLabels(): VariantClient.GetLabelsResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.`get`("labels") {
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> VariantClient.GetLabelsResponseSuccess(response.body<Labels>(), response.headers)
        else -> VariantClient.GetLabelsResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return VariantClient.GetLabelsResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun setLabels(request: Labels): VariantClient.SetLabelsResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.put("labels") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      receivedResponse = response
      return when (response.status.value) {
        204 -> VariantClient.SetLabelsResponseSuccess(response.headers)
        else -> VariantClient.SetLabelsResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return VariantClient.SetLabelsResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun getSetting(): VariantClient.GetSettingResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.`get`("setting") {
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> VariantClient.GetSettingResponseSuccess(response.body<Setting>(), response.headers)
        else -> VariantClient.GetSettingResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return VariantClient.GetSettingResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun setSetting(request: Setting): VariantClient.SetSettingResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.put("setting") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      receivedResponse = response
      return when (response.status.value) {
        204 -> VariantClient.SetSettingResponseSuccess(response.headers)
        else -> VariantClient.SetSettingResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return VariantClient.SetSettingResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun getPage(): VariantClient.GetPageResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.`get`("page") {
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> VariantClient.GetPageResponseSuccess(response.body<Page>(), response.headers)
        else -> VariantClient.GetPageResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return VariantClient.GetPageResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun setPage(request: Page): VariantClient.SetPageResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.put("page") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      receivedResponse = response
      return when (response.status.value) {
        204 -> VariantClient.SetPageResponseSuccess(response.headers)
        else -> VariantClient.SetPageResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return VariantClient.SetPageResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun getOptionalMessage(): VariantClient.GetOptionalMessageResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.`get`("optional-messages") {
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> VariantClient.GetOptionalMessageResponseSuccess(response.body<OptionalMessage>(), response.headers)
        else -> VariantClient.GetOptionalMessageResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return VariantClient.GetOptionalMessageResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun setOptionalMessage(request: OptionalMessage): VariantClient.SetOptionalMessageResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.put("optional-messages") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      receivedResponse = response
      return when (response.status.value) {
        204 -> VariantClient.SetOptionalMessageResponseSuccess(response.headers)
        else -> VariantClient.SetOptionalMessageResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return VariantClient.SetOptionalMessageResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun getRankingRule(): VariantClient.GetRankingRuleResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.`get`("ranking-rule") {
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> VariantClient.GetRankingRuleResponseSuccess(response.body<RankingRule>(), response.headers)
        else -> VariantClient.GetRankingRuleResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return VariantClient.GetRankingRuleResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun setRankingRule(request: RankingRule): VariantClient.SetRankingRuleResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.put("ranking-rule") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      receivedResponse = response
      return when (response.status.value) {
        204 -> VariantClient.SetRankingRuleResponseSuccess(response.headers)
        else -> VariantClient.SetRankingRuleResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return VariantClient.SetRankingRuleResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun getExtension(): VariantClient.GetExtensionResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.`get`("extension") {
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> VariantClient.GetExtensionResponseSuccess(response.body<Extension>(), response.headers)
        else -> VariantClient.GetExtensionResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return VariantClient.GetExtensionResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun setExtension(request: Extension): VariantClient.SetExtensionResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.put("extension") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      receivedResponse = response
      return when (response.status.value) {
        204 -> VariantClient.SetExtensionResponseSuccess(response.headers)
        else -> VariantClient.SetExtensionResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return VariantClient.SetExtensionResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun getLevels(): VariantClient.GetLevelsResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.`get`("levels") {
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> VariantClient.GetLevelsResponseSuccess(response.body<Levels>(), response.headers)
        else -> VariantClient.GetLevelsResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return VariantClient.GetLevelsResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun setLevels(request: Levels): VariantClient.SetLevelsResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.put("levels") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      receivedResponse = response
      return when (response.status.value) {
        204 -> VariantClient.SetLevelsResponseSuccess(response.headers)
        else -> VariantClient.SetLevelsResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return VariantClient.SetLevelsResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun getMeasure(): VariantClient.GetMeasureResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.`get`("measure") {
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> VariantClient.GetMeasureResponseSuccess(response.body<Measure>(), response.headers)
        else -> VariantClient.GetMeasureResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return VariantClient.GetMeasureResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun setMeasure(request: Measure): VariantClient.SetMeasureResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.put("measure") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      receivedResponse = response
      return when (response.status.value) {
        204 -> VariantClient.SetMeasureResponseSuccess(response.headers)
        else -> VariantClient.SetMeasureResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return VariantClient.SetMeasureResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun getRatio(): VariantClient.GetRatioResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.`get`("ratio") {
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> VariantClient.GetRatioResponseSuccess(response.body<Ratio>(), response.headers)
        else -> VariantClient.GetRatioResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return VariantClient.GetRatioResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun setRatio(request: Ratio): VariantClient.SetRatioResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.put("ratio") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      receivedResponse = response
      return when (response.status.value) {
        204 -> VariantClient.SetRatioResponseSuccess(response.headers)
        else -> VariantClient.SetRatioResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return VariantClient.SetRatioResponseUnknownFailure(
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
