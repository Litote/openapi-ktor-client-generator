package additional.properties.api.client

import additional.properties.api.client.ClientConfiguration.Companion.defaultClientConfiguration
import additional.properties.api.model.Child
import additional.properties.api.model.Clashing
import additional.properties.api.model.Credential
import additional.properties.api.model.Event
import additional.properties.api.model.Flags
import additional.properties.api.model.Integration
import additional.properties.api.model.Mixed
import additional.properties.api.model.OtherChild
import additional.properties.api.model.Quotas
import additional.properties.api.model.Report
import additional.properties.api.model.Settings
import additional.properties.api.model.Shape
import additional.properties.api.model.Tree
import io.ktor.client.call.body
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
import kotlin.Boolean
import kotlin.Int
import kotlin.Long
import kotlin.OptIn
import kotlin.String
import kotlin.Throwable
import kotlin.Unit
import kotlin.collections.Map
import kotlin.collections.Set
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.io.Buffer
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.KeepGeneratedSerializer
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonTransformingSerializer
import kotlinx.serialization.json.jsonObject

public interface ItemClient {
  public suspend fun setIntegration(request: Integration): SetIntegrationResponse

  public suspend fun setSettings(request: Settings): SetSettingsResponse

  public suspend fun setQuotas(request: Quotas): SetQuotasResponse

  public suspend fun setReport(request: Report): SetReportResponse

  public suspend fun setFlags(request: Flags): SetFlagsResponse

  public suspend fun setClashing(request: Clashing): SetClashingResponse

  public suspend fun setTree(request: Tree): SetTreeResponse

  public suspend fun setChild(request: Child): SetChildResponse

  public suspend fun setOtherChild(request: OtherChild): SetOtherChildResponse

  public suspend fun setMixed(request: Mixed): SetMixedResponse

  public suspend fun setShape(request: Shape): SetShapeResponse

  public suspend fun setEvent(request: Event): SetEventResponse

  public suspend fun setInline(request: SetInlineRequest): SetInlineResponse

  public suspend fun setCredential(request: Credential): SetCredentialResponse

  public suspend fun setInlineNested(request: SetInlineNestedRequest): SetInlineNestedResponse

  @Serializable
  public sealed class SetIntegrationResponse : OperationResponse<Integration> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class SetIntegrationResponseSuccess(
    override val body: Integration,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : SetIntegrationResponse(),
      OperationResponseSuccess<Integration>

  @Serializable
  public data class SetIntegrationResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : SetIntegrationResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class SetSettingsResponse : OperationResponse<Settings> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class SetSettingsResponseSuccess(
    override val body: Settings,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : SetSettingsResponse(),
      OperationResponseSuccess<Settings>

  @Serializable
  public data class SetSettingsResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : SetSettingsResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class SetQuotasResponse : OperationResponse<Quotas> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class SetQuotasResponseSuccess(
    override val body: Quotas,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : SetQuotasResponse(),
      OperationResponseSuccess<Quotas>

  @Serializable
  public data class SetQuotasResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : SetQuotasResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class SetReportResponse : OperationResponse<Report> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class SetReportResponseSuccess(
    override val body: Report,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : SetReportResponse(),
      OperationResponseSuccess<Report>

  @Serializable
  public data class SetReportResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : SetReportResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class SetFlagsResponse : OperationResponse<Flags> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class SetFlagsResponseSuccess(
    override val body: Flags,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : SetFlagsResponse(),
      OperationResponseSuccess<Flags>

  @Serializable
  public data class SetFlagsResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : SetFlagsResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class SetClashingResponse : OperationResponse<Clashing> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class SetClashingResponseSuccess(
    override val body: Clashing,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : SetClashingResponse(),
      OperationResponseSuccess<Clashing>

  @Serializable
  public data class SetClashingResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : SetClashingResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class SetTreeResponse : OperationResponse<Tree> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class SetTreeResponseSuccess(
    override val body: Tree,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : SetTreeResponse(),
      OperationResponseSuccess<Tree>

  @Serializable
  public data class SetTreeResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : SetTreeResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class SetChildResponse : OperationResponse<Child> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class SetChildResponseSuccess(
    override val body: Child,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : SetChildResponse(),
      OperationResponseSuccess<Child>

  @Serializable
  public data class SetChildResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : SetChildResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class SetOtherChildResponse : OperationResponse<OtherChild> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class SetOtherChildResponseSuccess(
    override val body: OtherChild,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : SetOtherChildResponse(),
      OperationResponseSuccess<OtherChild>

  @Serializable
  public data class SetOtherChildResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : SetOtherChildResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class SetMixedResponse : OperationResponse<Mixed> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class SetMixedResponseSuccess(
    override val body: Mixed,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : SetMixedResponse(),
      OperationResponseSuccess<Mixed>

  @Serializable
  public data class SetMixedResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : SetMixedResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class SetShapeResponse : OperationResponse<Shape> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class SetShapeResponseSuccess(
    override val body: Shape,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : SetShapeResponse(),
      OperationResponseSuccess<Shape>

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
  public sealed class SetEventResponse : OperationResponse<Event> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class SetEventResponseSuccess(
    override val body: Event,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : SetEventResponse(),
      OperationResponseSuccess<Event>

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

  @Serializable(with = SetInlineRequest.AdditionalPropertiesSerializer::class)
  @KeepGeneratedSerializer
  @OptIn(ExperimentalSerializationApi::class)
  public data class SetInlineRequest(
    public val name: String,
    public val additionalProperties: Map<String, Boolean> = emptyMap(),
  ) {
    public object AdditionalPropertiesSerializer : JsonTransformingSerializer<SetInlineRequest>(SetInlineRequest.generatedSerializer()) {
      private val knownNames: Set<String> = setOf("name")

      override fun transformDeserialize(element: JsonElement): JsonElement {
        if (element !is JsonObject) return element
        val additional = element.filterKeys { it !in knownNames }
        return JsonObject(element - additional.keys + ("additionalProperties" to JsonObject(additional)))
      }

      override fun transformSerialize(element: JsonElement): JsonElement {
        val content = element.jsonObject
        val declared = content - "additionalProperties"
        val additional = content["additionalProperties"]?.jsonObject.orEmpty()
        return JsonObject(declared + (additional - declared.keys))
      }
    }
  }

  @Serializable(with = SetInlineResponseBody.AdditionalPropertiesSerializer::class)
  @KeepGeneratedSerializer
  @OptIn(ExperimentalSerializationApi::class)
  public data class SetInlineResponseBody(
    public val name: String,
    public val additionalProperties: Map<String, Boolean> = emptyMap(),
  ) {
    public object AdditionalPropertiesSerializer : JsonTransformingSerializer<SetInlineResponseBody>(SetInlineResponseBody.generatedSerializer()) {
      private val knownNames: Set<String> = setOf("name")

      override fun transformDeserialize(element: JsonElement): JsonElement {
        if (element !is JsonObject) return element
        val additional = element.filterKeys { it !in knownNames }
        return JsonObject(element - additional.keys + ("additionalProperties" to JsonObject(additional)))
      }

      override fun transformSerialize(element: JsonElement): JsonElement {
        val content = element.jsonObject
        val declared = content - "additionalProperties"
        val additional = content["additionalProperties"]?.jsonObject.orEmpty()
        return JsonObject(declared + (additional - declared.keys))
      }
    }
  }

  @Serializable
  public sealed class SetInlineResponse : OperationResponse<SetInlineResponseBody> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class SetInlineResponseSuccess(
    override val body: SetInlineResponseBody,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : SetInlineResponse(),
      OperationResponseSuccess<SetInlineResponseBody>

  @Serializable
  public data class SetInlineResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : SetInlineResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class SetCredentialResponse : OperationResponse<Credential> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class SetCredentialResponseSuccess(
    override val body: Credential,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : SetCredentialResponse(),
      OperationResponseSuccess<Credential>

  @Serializable
  public data class SetCredentialResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : SetCredentialResponse(),
      OperationResponseUnknownFailure

  @Serializable(with = SetInlineNestedRequest.AdditionalPropertiesSerializer::class)
  @KeepGeneratedSerializer
  @OptIn(ExperimentalSerializationApi::class)
  public data class SetInlineNestedRequest(
    @SerialName("inline_nested_request")
    public val inlineNestedRequest: InlineNestedRequest,
    public val additionalProperties: Map<String, String> = emptyMap(),
  ) {
    @Serializable(with = InlineNestedRequest.AdditionalPropertiesSerializer::class)
    @KeepGeneratedSerializer
    @OptIn(ExperimentalSerializationApi::class)
    public data class InlineNestedRequest(
      public val id: String,
      public val response: Response,
      public val additionalProperties: Map<String, JsonElement> = emptyMap(),
    ) {
      @Serializable(with = Response.AdditionalPropertiesSerializer::class)
      @KeepGeneratedSerializer
      @OptIn(ExperimentalSerializationApi::class)
      public data class Response(
        public val handle: String,
        public val additionalProperties: Map<String, String> = emptyMap(),
      ) {
        public object AdditionalPropertiesSerializer : JsonTransformingSerializer<Response>(Response.generatedSerializer()) {
          private val knownNames: Set<String> = setOf("handle")

          override fun transformDeserialize(element: JsonElement): JsonElement {
            if (element !is JsonObject) return element
            val additional = element.filterKeys { it !in knownNames }
            return JsonObject(element - additional.keys + ("additionalProperties" to JsonObject(additional)))
          }

          override fun transformSerialize(element: JsonElement): JsonElement {
            val content = element.jsonObject
            val declared = content - "additionalProperties"
            val additional = content["additionalProperties"]?.jsonObject.orEmpty()
            return JsonObject(declared + (additional - declared.keys))
          }
        }
      }

      public object AdditionalPropertiesSerializer : JsonTransformingSerializer<InlineNestedRequest>(InlineNestedRequest.generatedSerializer()) {
        private val knownNames: Set<String> = setOf("id", "response")

        override fun transformDeserialize(element: JsonElement): JsonElement {
          if (element !is JsonObject) return element
          val additional = element.filterKeys { it !in knownNames }
          return JsonObject(element - additional.keys + ("additionalProperties" to JsonObject(additional)))
        }

        override fun transformSerialize(element: JsonElement): JsonElement {
          val content = element.jsonObject
          val declared = content - "additionalProperties"
          val additional = content["additionalProperties"]?.jsonObject.orEmpty()
          return JsonObject(declared + (additional - declared.keys))
        }
      }
    }

    public object AdditionalPropertiesSerializer : JsonTransformingSerializer<SetInlineNestedRequest>(SetInlineNestedRequest.generatedSerializer()) {
      private val knownNames: Set<String> = setOf("inline_nested_request")

      override fun transformDeserialize(element: JsonElement): JsonElement {
        if (element !is JsonObject) return element
        val additional = element.filterKeys { it !in knownNames }
        return JsonObject(element - additional.keys + ("additionalProperties" to JsonObject(additional)))
      }

      override fun transformSerialize(element: JsonElement): JsonElement {
        val content = element.jsonObject
        val declared = content - "additionalProperties"
        val additional = content["additionalProperties"]?.jsonObject.orEmpty()
        return JsonObject(declared + (additional - declared.keys))
      }
    }
  }

  @Serializable
  public sealed class SetInlineNestedResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class SetInlineNestedResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : SetInlineNestedResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class SetInlineNestedResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : SetInlineNestedResponse(),
      OperationResponseUnknownFailure
}

public fun ItemClient(configuration: ClientConfiguration = defaultClientConfiguration): ItemClient = DefaultItemClient(configuration)

public class DefaultItemClient(
  private val configuration: ClientConfiguration = defaultClientConfiguration,
) : ItemClient {
  override suspend fun setIntegration(request: Integration): ItemClient.SetIntegrationResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.put("integration") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> ItemClient.SetIntegrationResponseSuccess(response.body<Integration>(), response.headers)
        else -> ItemClient.SetIntegrationResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ItemClient.SetIntegrationResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun setSettings(request: Settings): ItemClient.SetSettingsResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.put("settings") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> ItemClient.SetSettingsResponseSuccess(response.body<Settings>(), response.headers)
        else -> ItemClient.SetSettingsResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ItemClient.SetSettingsResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun setQuotas(request: Quotas): ItemClient.SetQuotasResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.put("quotas") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> ItemClient.SetQuotasResponseSuccess(response.body<Quotas>(), response.headers)
        else -> ItemClient.SetQuotasResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ItemClient.SetQuotasResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun setReport(request: Report): ItemClient.SetReportResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.put("report") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> ItemClient.SetReportResponseSuccess(response.body<Report>(), response.headers)
        else -> ItemClient.SetReportResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ItemClient.SetReportResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun setFlags(request: Flags): ItemClient.SetFlagsResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.put("flags") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> ItemClient.SetFlagsResponseSuccess(response.body<Flags>(), response.headers)
        else -> ItemClient.SetFlagsResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ItemClient.SetFlagsResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun setClashing(request: Clashing): ItemClient.SetClashingResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.put("clashing") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> ItemClient.SetClashingResponseSuccess(response.body<Clashing>(), response.headers)
        else -> ItemClient.SetClashingResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ItemClient.SetClashingResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun setTree(request: Tree): ItemClient.SetTreeResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.put("tree") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> ItemClient.SetTreeResponseSuccess(response.body<Tree>(), response.headers)
        else -> ItemClient.SetTreeResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ItemClient.SetTreeResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun setChild(request: Child): ItemClient.SetChildResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.put("child") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> ItemClient.SetChildResponseSuccess(response.body<Child>(), response.headers)
        else -> ItemClient.SetChildResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ItemClient.SetChildResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun setOtherChild(request: OtherChild): ItemClient.SetOtherChildResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.put("other-child") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> ItemClient.SetOtherChildResponseSuccess(response.body<OtherChild>(), response.headers)
        else -> ItemClient.SetOtherChildResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ItemClient.SetOtherChildResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun setMixed(request: Mixed): ItemClient.SetMixedResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.put("mixed") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> ItemClient.SetMixedResponseSuccess(response.body<Mixed>(), response.headers)
        else -> ItemClient.SetMixedResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ItemClient.SetMixedResponseUnknownFailure(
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
        200 -> ItemClient.SetShapeResponseSuccess(response.body<Shape>(), response.headers)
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

  override suspend fun setEvent(request: Event): ItemClient.SetEventResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.put("event") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> ItemClient.SetEventResponseSuccess(response.body<Event>(), response.headers)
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

  override suspend fun setInline(request: ItemClient.SetInlineRequest): ItemClient.SetInlineResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.put("inline") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> ItemClient.SetInlineResponseSuccess(response.body<ItemClient.SetInlineResponseBody>(), response.headers)
        else -> ItemClient.SetInlineResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ItemClient.SetInlineResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun setCredential(request: Credential): ItemClient.SetCredentialResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.put("credential") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> ItemClient.SetCredentialResponseSuccess(response.body<Credential>(), response.headers)
        else -> ItemClient.SetCredentialResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ItemClient.SetCredentialResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun setInlineNested(request: ItemClient.SetInlineNestedRequest): ItemClient.SetInlineNestedResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.put("inline-nested") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      receivedResponse = response
      return when (response.status.value) {
        204 -> ItemClient.SetInlineNestedResponseSuccess(response.headers)
        else -> ItemClient.SetInlineNestedResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ItemClient.SetInlineNestedResponseUnknownFailure(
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
