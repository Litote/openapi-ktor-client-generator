package clashing.names.api.client

import clashing.names.api.client.ClientConfiguration.Companion.defaultClientConfiguration
import clashing.names.api.model.Accents
import clashing.names.api.model.CompanionModel
import clashing.names.api.model.Pet
import io.ktor.client.call.body
import io.ktor.client.request.`get`
import io.ktor.client.request.accept
import io.ktor.client.request.forms.FormDataContent
import io.ktor.client.request.post
import io.ktor.client.request.prepareGet
import io.ktor.client.request.setBody
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsChannel
import io.ktor.http.ContentType
import io.ktor.http.Headers
import io.ktor.http.Parameters
import io.ktor.http.charset
import io.ktor.http.content.ChannelWriterContent
import io.ktor.http.content.TextContent
import io.ktor.http.contentType
import io.ktor.http.encodeURLPathPart
import io.ktor.utils.io.ByteReadChannel
import io.ktor.utils.io.charsets.Charsets
import io.ktor.utils.io.core.readText
import io.ktor.utils.io.readAvailable
import io.ktor.utils.io.writeStringUtf8
import kotlin.ByteArray
import kotlin.Int
import kotlin.Long
import kotlin.String
import kotlin.Throwable
import kotlin.collections.List
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.io.Buffer
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient
import kotlinx.serialization.builtins.serializer
import clashing.names.api.model.Exception as ModelException
import kotlin.Exception as KotlinException

public interface NamesClient {
  public suspend fun keywords(
    `class`: String,
    `object`: String,
    `in`: String? = null,
    `fun`: String? = null,
  ): KeywordsResponse

  public suspend fun locals(
    parametersParameter: String? = null,
    itParameter: String? = null,
    receivedResponseParameter: String? = null,
    responseParameter: String? = null,
    e: String? = null,
    url: String? = null,
    headers: String? = null,
    method: String? = null,
    configurationParameter: String? = null,
    `value`: String? = null,
    item: String? = null,
  ): LocalsResponse

  public suspend fun localArrays(itParameter: List<ItParameter>? = null): LocalArraysResponse

  public suspend fun withBody(request: Pet, requestParameter: String): WithBodyResponse

  public suspend fun withForm(
    form: WithFormForm,
    formParameter: String? = null,
    parametersParameter: String? = null,
  ): WithFormResponse

  public suspend fun withMediaTypes(
    request: List<Pet>,
    requestContentType: WithMediaTypesRequestContentType = WithMediaTypesRequestContentType.APPLICATION_JSON,
    requestContentTypeParameter: String,
  ): WithMediaTypesResponse

  /**
   *
   * Sends each item of [request] as soon as it is emitted. The flow is collected again if the request is sent again (retry, redirect).
   */
  public suspend fun withMediaTypes(request: Flow<Pet>, requestContentTypeParameter: String): WithMediaTypesResponse

  public suspend fun download(
    blockParameter: String? = null,
    blockInvokedParameter: String? = null,
    result: String? = null,
  ): DownloadResponse

  public suspend fun <T> downloadStreaming(
    blockParameter: String? = null,
    blockInvokedParameter: String? = null,
    result: String? = null,
    block: suspend (DownloadStreamingResponse) -> T,
  ): T

  public suspend fun getToString(): GetToStringResponse

  public suspend fun getHashCode(): GetHashCodeResponse

  public suspend fun exceptions(): ExceptionsResponse

  public suspend fun companions(): CompanionsResponse

  public suspend fun defaults(
    separator: String? = """
        |a
        |"b" ${'$'}c
        """.trimMargin(),
    from: Long? = Long.MIN_VALUE,
    offset: Int? = -2_147_483_648,
    line: String? = ClientConfiguration.PARAMETER_LINE_DEFAULT_VALUE,
  ): DefaultsResponse

  public suspend fun accents(
    année: String,
    prénom: String? = null,
    日本: String? = null,
    état: État? = null,
  ): AccentsResponse

  @Serializable
  public enum class ItParameter {
    @SerialName("a")
    A,
    @SerialName("b")
    B,
    ;

    public fun serialName(): String = ItParameter.serializer().descriptor.getElementName(this.ordinal)
  }

  @Serializable
  public enum class État {
    @SerialName("été")
    ÉTÉ,
    @SerialName("hiver")
    HIVER,
    @SerialName("日本")
    日本,
    ;

    public fun serialName(): String = État.serializer().descriptor.getElementName(this.ordinal)
  }

  @Serializable
  public sealed class KeywordsResponse : OperationResponse<Pet> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class KeywordsResponseSuccess(
    override val body: Pet,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : KeywordsResponse(),
      OperationResponseSuccess<Pet>

  @Serializable
  public data class KeywordsResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : KeywordsResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class LocalsResponse : OperationResponse<Pet> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class LocalsResponseSuccess(
    override val body: Pet,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : LocalsResponse(),
      OperationResponseSuccess<Pet>

  @Serializable
  public data class LocalsResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : LocalsResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class LocalArraysResponse : OperationResponse<Pet> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class LocalArraysResponseSuccess(
    override val body: Pet,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : LocalArraysResponse(),
      OperationResponseSuccess<Pet>

  @Serializable
  public data class LocalArraysResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : LocalArraysResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class WithBodyResponse : OperationResponse<Pet> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class WithBodyResponseSuccess(
    override val body: Pet,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : WithBodyResponse(),
      OperationResponseSuccess<Pet>

  @Serializable
  public data class WithBodyResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : WithBodyResponse(),
      OperationResponseUnknownFailure

  public data class WithFormForm(
    public val a: String,
  )

  @Serializable
  public sealed class WithFormResponse : OperationResponse<Pet> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class WithFormResponseSuccess(
    override val body: Pet,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : WithFormResponse(),
      OperationResponseSuccess<Pet>

  @Serializable
  public data class WithFormResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : WithFormResponse(),
      OperationResponseUnknownFailure

  public enum class WithMediaTypesRequestContentType(
    public val mediaType: String,
  ) {
    APPLICATION_JSON("application/json"),
    APPLICATION_X_NDJSON("application/x-ndjson"),
    ;
  }

  @Serializable
  public sealed class WithMediaTypesResponse : OperationResponse<Pet> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class WithMediaTypesResponseSuccess(
    override val body: Pet,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : WithMediaTypesResponse(),
      OperationResponseSuccess<Pet>

  @Serializable
  public data class WithMediaTypesResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : WithMediaTypesResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class DownloadResponse : OperationResponse<ByteArray> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class DownloadResponseSuccess(
    override val body: ByteArray,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : DownloadResponse(),
      OperationResponseSuccess<ByteArray>

  @Serializable
  public data class DownloadResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : DownloadResponse(),
      OperationResponseUnknownFailure

  public sealed class DownloadStreamingResponse : OperationResponse<ByteReadChannel> {
    abstract override val headers: Headers
  }

  public class DownloadStreamingResponseSuccess(
    override val body: ByteReadChannel,
    override val headers: Headers = Headers.Empty,
  ) : DownloadStreamingResponse(),
      OperationResponseSuccess<ByteReadChannel>

  public class DownloadStreamingResponseUnknownFailure(
    override val statusCode: Int?,
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    override val cause: Throwable? = null,
  ) : DownloadStreamingResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class GetToStringResponse : OperationResponse<Pet> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetToStringResponseSuccess(
    override val body: Pet,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetToStringResponse(),
      OperationResponseSuccess<Pet>

  @Serializable
  public data class GetToStringResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : GetToStringResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class GetHashCodeResponse : OperationResponse<Pet> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetHashCodeResponseSuccess(
    override val body: Pet,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetHashCodeResponse(),
      OperationResponseSuccess<Pet>

  @Serializable
  public data class GetHashCodeResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : GetHashCodeResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class ExceptionsResponse : OperationResponse<ModelException> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class ExceptionsResponseSuccess(
    override val body: ModelException,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : ExceptionsResponse(),
      OperationResponseSuccess<ModelException>

  @Serializable
  public data class ExceptionsResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : ExceptionsResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class CompanionsResponse : OperationResponse<CompanionModel> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class CompanionsResponseSuccess(
    override val body: CompanionModel,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : CompanionsResponse(),
      OperationResponseSuccess<CompanionModel>

  @Serializable
  public data class CompanionsResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : CompanionsResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class DefaultsResponse : OperationResponse<Pet> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class DefaultsResponseSuccess(
    override val body: Pet,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : DefaultsResponse(),
      OperationResponseSuccess<Pet>

  @Serializable
  public data class DefaultsResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : DefaultsResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class AccentsResponse : OperationResponse<Accents> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class AccentsResponseSuccess(
    override val body: Accents,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : AccentsResponse(),
      OperationResponseSuccess<Accents>

  @Serializable
  public data class AccentsResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : AccentsResponse(),
      OperationResponseUnknownFailure
}

public fun NamesClient(configuration: ClientConfiguration = defaultClientConfiguration): NamesClient = DefaultNamesClient(configuration)

public class DefaultNamesClient(
  private val configuration: ClientConfiguration = defaultClientConfiguration,
) : NamesClient {
  override suspend fun keywords(
    `class`: String,
    `object`: String,
    `in`: String?,
    `fun`: String?,
  ): NamesClient.KeywordsResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.`get`("keywords/{class}/{object}".replace("/{class}", "/${`class`.encodeURLPathPart()}").replace("/{object}", "/${`object`.encodeURLPathPart()}")) {
        url {
          if (`in` != null) {
            parameters.append("in", `in`)
          }
          if (`fun` != null) {
            parameters.append("fun", `fun`)
          }
        }
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> NamesClient.KeywordsResponseSuccess(response.body<Pet>(), response.headers)
        else -> NamesClient.KeywordsResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: KotlinException) {
      configuration.exceptionLogger(e)
      return NamesClient.KeywordsResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun locals(
    parametersParameter: String?,
    itParameter: String?,
    receivedResponseParameter: String?,
    responseParameter: String?,
    e: String?,
    url: String?,
    headers: String?,
    method: String?,
    configurationParameter: String?,
    `value`: String?,
    item: String?,
  ): NamesClient.LocalsResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.`get`("locals") {
        url {
          if (parametersParameter != null) {
            parameters.append("parameters", parametersParameter)
          }
          if (itParameter != null) {
            parameters.append("it", itParameter)
          }
          if (receivedResponseParameter != null) {
            parameters.append("receivedResponse", receivedResponseParameter)
          }
          if (responseParameter != null) {
            parameters.append("response", responseParameter)
          }
          if (e != null) {
            parameters.append("e", e)
          }
          if (url != null) {
            parameters.append("url", url)
          }
          if (headers != null) {
            parameters.append("headers", headers)
          }
          if (method != null) {
            parameters.append("method", method)
          }
          if (configurationParameter != null) {
            parameters.append("configuration", configurationParameter)
          }
          if (`value` != null) {
            parameters.append("value", `value`)
          }
          if (item != null) {
            parameters.append("item", item)
          }
        }
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> NamesClient.LocalsResponseSuccess(response.body<Pet>(), response.headers)
        else -> NamesClient.LocalsResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: KotlinException) {
      configuration.exceptionLogger(e)
      return NamesClient.LocalsResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun localArrays(itParameter: List<NamesClient.ItParameter>?): NamesClient.LocalArraysResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.`get`("locals-array") {
        url {
          if (itParameter != null) {
            parameters.appendAll("it", itParameter.map { it.serialName() })
          }
        }
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> NamesClient.LocalArraysResponseSuccess(response.body<Pet>(), response.headers)
        else -> NamesClient.LocalArraysResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: KotlinException) {
      configuration.exceptionLogger(e)
      return NamesClient.LocalArraysResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun withBody(request: Pet, requestParameter: String): NamesClient.WithBodyResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.post("body/{request}".replace("/{request}", "/${requestParameter.encodeURLPathPart()}")) {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> NamesClient.WithBodyResponseSuccess(response.body<Pet>(), response.headers)
        else -> NamesClient.WithBodyResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: KotlinException) {
      configuration.exceptionLogger(e)
      return NamesClient.WithBodyResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun withForm(
    form: NamesClient.WithFormForm,
    formParameter: String?,
    parametersParameter: String?,
  ): NamesClient.WithFormResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.post("form") {
        url {
          if (formParameter != null) {
            parameters.append("form", formParameter)
          }
          if (parametersParameter != null) {
            parameters.append("parameters", parametersParameter)
          }
        }
        setBody(FormDataContent(Parameters.build {
        append("a", form.a)
        }))
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> NamesClient.WithFormResponseSuccess(response.body<Pet>(), response.headers)
        else -> NamesClient.WithFormResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: KotlinException) {
      configuration.exceptionLogger(e)
      return NamesClient.WithFormResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun withMediaTypes(
    request: List<Pet>,
    requestContentType: NamesClient.WithMediaTypesRequestContentType,
    requestContentTypeParameter: String,
  ): NamesClient.WithMediaTypesResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.post("media/{requestContentType}".replace("/{requestContentType}", "/${requestContentTypeParameter.encodeURLPathPart()}")) {
        when (requestContentType) {
          NamesClient.WithMediaTypesRequestContentType.APPLICATION_JSON -> {
            setBody(request)
            contentType(ContentType.parse("application/json"))
          }
          NamesClient.WithMediaTypesRequestContentType.APPLICATION_X_NDJSON -> {
            setBody(TextContent(request.joinToString(separator = "") { item -> configuration.json.encodeToString(item) + "\n" }, ContentType.parse("application/x-ndjson")))
          }
        }
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> NamesClient.WithMediaTypesResponseSuccess(response.body<Pet>(), response.headers)
        else -> NamesClient.WithMediaTypesResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: KotlinException) {
      configuration.exceptionLogger(e)
      return NamesClient.WithMediaTypesResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun withMediaTypes(request: Flow<Pet>, requestContentTypeParameter: String): NamesClient.WithMediaTypesResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.post("media/{requestContentType}".replace("/{requestContentType}", "/${requestContentTypeParameter.encodeURLPathPart()}")) {
        setBody(ChannelWriterContent(body = {
          request.collect { item ->
            writeStringUtf8(configuration.json.encodeToString(item) + "\n")
            flush()
          }
        }, contentType = ContentType.parse("application/x-ndjson")))
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> NamesClient.WithMediaTypesResponseSuccess(response.body<Pet>(), response.headers)
        else -> NamesClient.WithMediaTypesResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: KotlinException) {
      configuration.exceptionLogger(e)
      return NamesClient.WithMediaTypesResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun download(
    blockParameter: String?,
    blockInvokedParameter: String?,
    result: String?,
  ): NamesClient.DownloadResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.`get`("download") {
        accept(ContentType.parse("application/octet-stream"))
        url {
          if (blockParameter != null) {
            parameters.append("block", blockParameter)
          }
          if (blockInvokedParameter != null) {
            parameters.append("blockInvoked", blockInvokedParameter)
          }
          if (result != null) {
            parameters.append("result", result)
          }
        }
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> NamesClient.DownloadResponseSuccess(response.body<ByteArray>(), response.headers)
        else -> NamesClient.DownloadResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: KotlinException) {
      configuration.exceptionLogger(e)
      return NamesClient.DownloadResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun <T> downloadStreaming(
    blockParameter: String?,
    blockInvokedParameter: String?,
    result: String?,
    block: suspend (NamesClient.DownloadStreamingResponse) -> T,
  ): T {
    var receivedResponse: HttpResponse? = null
    var blockInvoked = false
    try {
      return configuration.client.prepareGet("download") {
        accept(ContentType.parse("application/octet-stream"))
        url {
          if (blockParameter != null) {
            parameters.append("block", blockParameter)
          }
          if (blockInvokedParameter != null) {
            parameters.append("blockInvoked", blockInvokedParameter)
          }
          if (result != null) {
            parameters.append("result", result)
          }
        }
      }.execute { response ->
        receivedResponse = response
        val result: NamesClient.DownloadStreamingResponse = when (response.status.value) {
          200 -> NamesClient.DownloadStreamingResponseSuccess(response.bodyAsChannel(), response.headers)
          else -> NamesClient.DownloadStreamingResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response, 1_048_576L))
        }
        blockInvoked = true
        block(result)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: KotlinException) {
      if (blockInvoked) throw e
      configuration.exceptionLogger(e)
      return block(NamesClient.DownloadStreamingResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = null,
        cause = e,
      ))
    }
  }

  override suspend fun getToString(): NamesClient.GetToStringResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.`get`("to-string") {
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> NamesClient.GetToStringResponseSuccess(response.body<Pet>(), response.headers)
        else -> NamesClient.GetToStringResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: KotlinException) {
      configuration.exceptionLogger(e)
      return NamesClient.GetToStringResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun getHashCode(): NamesClient.GetHashCodeResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.`get`("hash-code") {
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> NamesClient.GetHashCodeResponseSuccess(response.body<Pet>(), response.headers)
        else -> NamesClient.GetHashCodeResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: KotlinException) {
      configuration.exceptionLogger(e)
      return NamesClient.GetHashCodeResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun exceptions(): NamesClient.ExceptionsResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.`get`("exceptions") {
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> NamesClient.ExceptionsResponseSuccess(response.body<ModelException>(), response.headers)
        else -> NamesClient.ExceptionsResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: KotlinException) {
      configuration.exceptionLogger(e)
      return NamesClient.ExceptionsResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun companions(): NamesClient.CompanionsResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.`get`("companions") {
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> NamesClient.CompanionsResponseSuccess(response.body<CompanionModel>(), response.headers)
        else -> NamesClient.CompanionsResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: KotlinException) {
      configuration.exceptionLogger(e)
      return NamesClient.CompanionsResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun defaults(
    separator: String?,
    from: Long?,
    offset: Int?,
    line: String?,
  ): NamesClient.DefaultsResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.`get`("defaults") {
        url {
          if (separator != null) {
            parameters.append("separator", separator)
          }
          if (from != null) {
            parameters.append("from", from.toString())
          }
          if (offset != null) {
            parameters.append("offset", offset.toString())
          }
          if (line != null) {
            parameters.append("line", line)
          }
        }
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> NamesClient.DefaultsResponseSuccess(response.body<Pet>(), response.headers)
        else -> NamesClient.DefaultsResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: KotlinException) {
      configuration.exceptionLogger(e)
      return NamesClient.DefaultsResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun accents(
    année: String,
    prénom: String?,
    日本: String?,
    état: NamesClient.État?,
  ): NamesClient.AccentsResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.`get`("accents/{année}".replace("/{année}", "/${année.encodeURLPathPart()}")) {
        url {
          if (prénom != null) {
            parameters.append("prénom", prénom)
          }
          if (日本 != null) {
            parameters.append("日本", 日本)
          }
          if (état != null) {
            parameters.append("état", état.serialName())
          }
        }
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> NamesClient.AccentsResponseSuccess(response.body<Accents>(), response.headers)
        else -> NamesClient.AccentsResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: KotlinException) {
      configuration.exceptionLogger(e)
      return NamesClient.AccentsResponseUnknownFailure(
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
  } catch (_: KotlinException) {
    null
  }
}
