package mastodon.api.client

import io.ktor.client.call.body
import io.ktor.client.request.`get`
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
import kotlin.Boolean
import kotlin.Exception
import kotlin.Int
import kotlin.Long
import kotlin.String
import kotlin.Throwable
import kotlin.Unit
import kotlin.collections.List
import kotlin.collections.Set
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.io.Buffer
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient
import mastodon.api.client.ClientConfiguration.Companion.defaultClientConfiguration
import mastodon.api.model.Error
import mastodon.api.model.Token
import mastodon.api.model.ValidationError

public interface OauthClient {
  /**
   * Authorize a user
   */
  public suspend fun getOauthAuthorize(
    clientId: String,
    redirectUri: String,
    responseType: String,
    codeChallenge: String? = null,
    codeChallengeMethod: String? = null,
    forceLogin: Boolean? = null,
    lang: String? = null,
    scope: String? = "read",
    state: String? = null,
  ): GetOauthAuthorizeResponse

  /**
   * Revoke a token
   */
  public suspend fun postOauthRevoke(request: PostOauthRevokeRequest): PostOauthRevokeResponse

  /**
   * Obtain a token
   */
  public suspend fun postOauthToken(request: PostOauthTokenRequest): PostOauthTokenResponse

  /**
   * Retrieve user information
   */
  public suspend fun getOauthUserinfo(): GetOauthUserinfoResponse

  @Serializable
  public sealed class GetOauthAuthorizeResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetOauthAuthorizeResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetOauthAuthorizeResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit

    /**
     * Number of requests permitted per time period
     */
    public val xRateLimitLimit: Int?
      get() = headers["X-RateLimit-Limit"]?.toIntOrNull()

    /**
     * Number of requests you can still make
     */
    public val xRateLimitRemaining: Int?
      get() = headers["X-RateLimit-Remaining"]?.toIntOrNull()

    /**
     * Timestamp when your rate limit will reset
     */
    public val xRateLimitReset: String?
      get() = headers["X-RateLimit-Reset"]
  }

  @Serializable
  public data class GetOauthAuthorizeResponseFailure400(
    override val body: Error,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetOauthAuthorizeResponse(),
      OperationResponseFailure<Error>

  @Serializable
  public data class GetOauthAuthorizeResponseFailure410(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetOauthAuthorizeResponse(),
      OperationResponseFailure<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class GetOauthAuthorizeResponseFailure(
    override val body: ValidationError,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetOauthAuthorizeResponse(),
      OperationResponseFailure<ValidationError>

  @Serializable
  public data class GetOauthAuthorizeResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : GetOauthAuthorizeResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public data class PostOauthRevokeRequest(
    @SerialName("client_id")
    public val clientId: String,
    @SerialName("client_secret")
    public val clientSecret: String,
    public val token: String,
  )

  @Serializable
  public sealed class PostOauthRevokeResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class PostOauthRevokeResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : PostOauthRevokeResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit

    /**
     * Number of requests permitted per time period
     */
    public val xRateLimitLimit: Int?
      get() = headers["X-RateLimit-Limit"]?.toIntOrNull()

    /**
     * Number of requests you can still make
     */
    public val xRateLimitRemaining: Int?
      get() = headers["X-RateLimit-Remaining"]?.toIntOrNull()

    /**
     * Timestamp when your rate limit will reset
     */
    public val xRateLimitReset: String?
      get() = headers["X-RateLimit-Reset"]
  }

  @Serializable
  public data class PostOauthRevokeResponseFailure401(
    override val body: Error,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : PostOauthRevokeResponse(),
      OperationResponseFailure<Error>

  @Serializable
  public data class PostOauthRevokeResponseFailure410(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : PostOauthRevokeResponse(),
      OperationResponseFailure<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class PostOauthRevokeResponseFailure(
    override val body: ValidationError,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : PostOauthRevokeResponse(),
      OperationResponseFailure<ValidationError>

  @Serializable
  public data class PostOauthRevokeResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : PostOauthRevokeResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public data class PostOauthTokenRequest(
    @SerialName("client_id")
    public val clientId: String,
    @SerialName("client_secret")
    public val clientSecret: String,
    public val code: String,
    @SerialName("code_verifier")
    public val codeVerifier: String? = null,
    @SerialName("grant_type")
    public val grantType: String,
    @SerialName("redirect_uri")
    public val redirectUri: String,
    public val scope: String? = "read",
  )

  @Serializable
  public sealed class PostOauthTokenResponse : OperationResponse<Token> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class PostOauthTokenResponseSuccess(
    override val body: Token,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : PostOauthTokenResponse(),
      OperationResponseSuccess<Token> {
    /**
     * Number of requests permitted per time period
     */
    public val xRateLimitLimit: Int?
      get() = headers["X-RateLimit-Limit"]?.toIntOrNull()

    /**
     * Number of requests you can still make
     */
    public val xRateLimitRemaining: Int?
      get() = headers["X-RateLimit-Remaining"]?.toIntOrNull()

    /**
     * Timestamp when your rate limit will reset
     */
    public val xRateLimitReset: String?
      get() = headers["X-RateLimit-Reset"]
  }

  @Serializable
  public data class PostOauthTokenResponseFailure400(
    override val body: Error,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : PostOauthTokenResponse(),
      OperationResponseFailure<Error>

  @Serializable
  public data class PostOauthTokenResponseFailure410(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : PostOauthTokenResponse(),
      OperationResponseFailure<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class PostOauthTokenResponseFailure(
    override val body: ValidationError,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : PostOauthTokenResponse(),
      OperationResponseFailure<ValidationError>

  @Serializable
  public data class PostOauthTokenResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : PostOauthTokenResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class GetOauthUserinfoResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetOauthUserinfoResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetOauthUserinfoResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit

    /**
     * Number of requests permitted per time period
     */
    public val xRateLimitLimit: Int?
      get() = headers["X-RateLimit-Limit"]?.toIntOrNull()

    /**
     * Number of requests you can still make
     */
    public val xRateLimitRemaining: Int?
      get() = headers["X-RateLimit-Remaining"]?.toIntOrNull()

    /**
     * Timestamp when your rate limit will reset
     */
    public val xRateLimitReset: String?
      get() = headers["X-RateLimit-Reset"]
  }

  @Serializable
  public data class GetOauthUserinfoResponseFailure401(
    override val body: Error,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetOauthUserinfoResponse(),
      OperationResponseFailure<Error>

  @Serializable
  public data class GetOauthUserinfoResponseFailure410(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetOauthUserinfoResponse(),
      OperationResponseFailure<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class GetOauthUserinfoResponseFailure(
    override val body: ValidationError,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetOauthUserinfoResponse(),
      OperationResponseFailure<ValidationError>

  @Serializable
  public data class GetOauthUserinfoResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : GetOauthUserinfoResponse(),
      OperationResponseUnknownFailure
}

public fun OauthClient(configuration: ClientConfiguration = defaultClientConfiguration): OauthClient = DefaultOauthClient(configuration)

public class DefaultOauthClient(
  private val configuration: ClientConfiguration = defaultClientConfiguration,
) : OauthClient {
  override suspend fun getOauthAuthorize(
    clientId: String,
    redirectUri: String,
    responseType: String,
    codeChallenge: String?,
    codeChallengeMethod: String?,
    forceLogin: Boolean?,
    lang: String?,
    scope: String?,
    state: String?,
  ): OauthClient.GetOauthAuthorizeResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.`get`("oauth/authorize") {
        url {
          parameters.append("client_id", clientId)
          parameters.append("redirect_uri", redirectUri)
          parameters.append("response_type", responseType)
          if (codeChallenge != null) {
            parameters.append("code_challenge", codeChallenge)
          }
          if (codeChallengeMethod != null) {
            parameters.append("code_challenge_method", codeChallengeMethod)
          }
          if (forceLogin != null) {
            parameters.append("force_login", forceLogin.toString())
          }
          if (lang != null) {
            parameters.append("lang", lang)
          }
          if (scope != null) {
            parameters.append("scope", scope)
          }
          if (state != null) {
            parameters.append("state", state)
          }
        }
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> OauthClient.GetOauthAuthorizeResponseSuccess(response.headers)
        400, 401, 404, 429, 503 -> OauthClient.GetOauthAuthorizeResponseFailure400(response.body<Error>(), response.headers)
        410 -> OauthClient.GetOauthAuthorizeResponseFailure410(response.headers)
        422 -> OauthClient.GetOauthAuthorizeResponseFailure(response.body<ValidationError>(), response.headers)
        else -> OauthClient.GetOauthAuthorizeResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return OauthClient.GetOauthAuthorizeResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun postOauthRevoke(request: OauthClient.PostOauthRevokeRequest): OauthClient.PostOauthRevokeResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.post("oauth/revoke") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> OauthClient.PostOauthRevokeResponseSuccess(response.headers)
        401, 403, 404, 429, 503 -> OauthClient.PostOauthRevokeResponseFailure401(response.body<Error>(), response.headers)
        410 -> OauthClient.PostOauthRevokeResponseFailure410(response.headers)
        422 -> OauthClient.PostOauthRevokeResponseFailure(response.body<ValidationError>(), response.headers)
        else -> OauthClient.PostOauthRevokeResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return OauthClient.PostOauthRevokeResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun postOauthToken(request: OauthClient.PostOauthTokenRequest): OauthClient.PostOauthTokenResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.post("oauth/token") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> OauthClient.PostOauthTokenResponseSuccess(response.body<Token>(), response.headers)
        400, 401, 404, 429, 503 -> OauthClient.PostOauthTokenResponseFailure400(response.body<Error>(), response.headers)
        410 -> OauthClient.PostOauthTokenResponseFailure410(response.headers)
        422 -> OauthClient.PostOauthTokenResponseFailure(response.body<ValidationError>(), response.headers)
        else -> OauthClient.PostOauthTokenResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return OauthClient.PostOauthTokenResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun getOauthUserinfo(): OauthClient.GetOauthUserinfoResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.`get`("oauth/userinfo") {
        configuration.authenticate(this, OAUTH2_SECURITY)
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> OauthClient.GetOauthUserinfoResponseSuccess(response.headers)
        401, 403, 404, 429, 503 -> OauthClient.GetOauthUserinfoResponseFailure401(response.body<Error>(), response.headers)
        410 -> OauthClient.GetOauthUserinfoResponseFailure410(response.headers)
        422 -> OauthClient.GetOauthUserinfoResponseFailure(response.body<ValidationError>(), response.headers)
        else -> OauthClient.GetOauthUserinfoResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return OauthClient.GetOauthUserinfoResponseUnknownFailure(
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

  private companion object {
    private val OAUTH2_SECURITY: List<Set<ClientConfiguration.SecurityScheme>> =
        listOf(setOf(ClientConfiguration.SecurityScheme.OAUTH2))
  }
}
