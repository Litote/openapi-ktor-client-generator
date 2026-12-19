package security.api.client

import io.ktor.client.HttpClient
import io.ktor.client.HttpClientConfig
import io.ktor.client.engine.HttpClientEngineFactory
import io.ktor.client.engine.cio.CIO
import io.ktor.client.plugins.UserAgent
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logging
import io.ktor.client.plugins.sse.SSE
import io.ktor.client.request.HttpRequestBuilder
import io.ktor.client.request.basicAuth
import io.ktor.client.request.bearerAuth
import io.ktor.http.Cookie
import io.ktor.http.CookieEncoding
import io.ktor.http.HttpHeaders
import io.ktor.http.renderCookieHeader
import io.ktor.serialization.kotlinx.json.json
import kotlin.Boolean
import kotlin.String
import kotlin.Throwable
import kotlin.Unit
import kotlin.collections.List
import kotlin.collections.Set
import kotlinx.serialization.json.Json
import io.ktor.client.request.`header` as setHeader

public class ClientConfiguration(
  public val baseUrl: String = "https://security.example.com/",
  public val logLevel: LogLevel = LogLevel.HEADERS,
  /**
   * API key, sent in a header.
   */
  public val apiKeyHeader: String? = null,
  /**
   * API key, sent in a query.
   */
  public val apiKeyQuery: String? = null,
  /**
   * API key, sent in a cookie.
   */
  public val session: String? = null,
  /**
   * The user name of the HTTP Basic authentication, sent with [basicPassword].
   */
  public val basicUsername: String? = null,
  /**
   * The password of the HTTP Basic authentication, sent with [basicUsername].
   */
  public val basicPassword: String? = null,
  /**
   * HTTP Bearer authentication.
   */
  public val bearer: String? = null,
  /**
   * OAuth 2 access token, sent as a Bearer token.
   */
  public val petstoreAuth: String? = null,
  /**
   * OpenID Connect access token, sent as a Bearer token.
   */
  public val oidc: String? = null,
  /**
   * API key, sent in a header.
   */
  public val clientCredential: String? = null,
  /**
   * API key, sent in a header.
   */
  public val requestCredential: String? = null,
  /**
   * API key, sent in a cookie.
   */
  public val schemeCredential: String? = null,
  /**
   * API key, sent in a header.
   */
  public val basicPasswordCredential: String? = null,
  /**
   * API key, sent in a header.
   */
  public val basicCredential: String? = null,
  /**
   * API key, sent in a header.
   */
  public val levelCredential: String? = null,
  /**
   * API key, sent in a query.
   */
  public val urlCredential: String? = null,
  /**
   * API key, sent in a cookie.
   */
  public val addCookieCredential: String? = null,
  /**
   * API key, sent in a header.
   */
  public val tokenHeader: String? = null,
  public val userAgent: String? = null,
  public val engine: HttpClientEngineFactory<*> = CIO,
  public val json: Json = Json { 
      ignoreUnknownKeys = true
       },
  public val httpClientAuthorization: HttpClientConfig<*>.() -> Unit = {},
  public val httpClientConfig:
      HttpClientConfig<*>.() -> Unit = defaultHttpClientConfig(baseUrl, json, logLevel, userAgent = userAgent, httpClientAuthorization = httpClientAuthorization),
  public val client: HttpClient = HttpClient(engine) { httpClientConfig() },
  public val exceptionLogger: Throwable.() -> Unit = { printStackTrace() },
) {
  /**
   * Adds to [request] the credentials of the first of the [requirements] (alternatives, each one a set of schemes
   * to use together) whose credentials are all configured. When no requirement can be fulfilled,
   * no credential is added. When [requirements] is null, every configured credential is added.
   * A single credential is sent in the `Authorization` header: the first one.
   */
  public fun authenticate(request: HttpRequestBuilder, requirements: List<Set<SecurityScheme>>? = null) {
    val schemes = if (requirements == null) {
      SecurityScheme.entries.filter(::hasCredentials)
    } else {
      requirements.firstOrNull { it.isNotEmpty() && it.all(::hasCredentials) }.orEmpty()
    }
    schemes.forEach { addCredentials(request, it) }
  }

  private fun hasCredentials(scheme: SecurityScheme): Boolean = when (scheme) {
    SecurityScheme.API_KEY_HEADER -> apiKeyHeader != null
    SecurityScheme.API_KEY_QUERY -> apiKeyQuery != null
    SecurityScheme.SESSION -> session != null
    SecurityScheme.BASIC -> basicUsername != null && basicPassword != null
    SecurityScheme.BEARER -> bearer != null
    SecurityScheme.PETSTORE_AUTH -> petstoreAuth != null
    SecurityScheme.OIDC -> oidc != null
    SecurityScheme.CLIENT_CREDENTIAL -> clientCredential != null
    SecurityScheme.REQUEST_CREDENTIAL -> requestCredential != null
    SecurityScheme.SCHEME_CREDENTIAL -> schemeCredential != null
    SecurityScheme.BASIC_PASSWORD_CREDENTIAL -> basicPasswordCredential != null
    SecurityScheme.BASIC_CREDENTIAL -> basicCredential != null
    SecurityScheme.LEVEL_CREDENTIAL -> levelCredential != null
    SecurityScheme.URL_CREDENTIAL -> urlCredential != null
    SecurityScheme.ADD_COOKIE_CREDENTIAL -> addCookieCredential != null
    SecurityScheme.TOKEN_HEADER -> tokenHeader != null
  }

  private fun addCredentials(request: HttpRequestBuilder, scheme: SecurityScheme) {
    when (scheme) {
      SecurityScheme.API_KEY_HEADER -> if (apiKeyHeader != null && !request.headers.contains("X-Api-Key")) request.setHeader("X-Api-Key", apiKeyHeader)
      SecurityScheme.API_KEY_QUERY -> if (apiKeyQuery != null && !request.url.parameters.contains("api_key")) request.url.parameters.append("api_key", apiKeyQuery)
      SecurityScheme.SESSION -> session?.let { addCookie(request, "SESSION", it) }
      SecurityScheme.BASIC -> if (basicUsername != null && basicPassword != null && !request.headers.contains(HttpHeaders.Authorization)) request.basicAuth(basicUsername, basicPassword)
      SecurityScheme.BEARER -> if (bearer != null && !request.headers.contains(HttpHeaders.Authorization)) request.bearerAuth(bearer)
      SecurityScheme.PETSTORE_AUTH -> if (petstoreAuth != null && !request.headers.contains(HttpHeaders.Authorization)) request.bearerAuth(petstoreAuth)
      SecurityScheme.OIDC -> if (oidc != null && !request.headers.contains(HttpHeaders.Authorization)) request.bearerAuth(oidc)
      SecurityScheme.CLIENT_CREDENTIAL -> if (clientCredential != null && !request.headers.contains("X-Client")) request.setHeader("X-Client", clientCredential)
      SecurityScheme.REQUEST_CREDENTIAL -> if (requestCredential != null && !request.headers.contains("X-Request")) request.setHeader("X-Request", requestCredential)
      SecurityScheme.SCHEME_CREDENTIAL -> schemeCredential?.let { addCookie(request, "SCHEME", it) }
      SecurityScheme.BASIC_PASSWORD_CREDENTIAL -> if (basicPasswordCredential != null && !request.headers.contains("X-Basic-Password")) request.setHeader("X-Basic-Password", basicPasswordCredential)
      SecurityScheme.BASIC_CREDENTIAL -> if (basicCredential != null && !request.headers.contains("X-Basic")) request.setHeader("X-Basic", basicCredential)
      SecurityScheme.LEVEL_CREDENTIAL -> if (levelCredential != null && !request.headers.contains("X-Level")) request.setHeader("X-Level", levelCredential)
      SecurityScheme.URL_CREDENTIAL -> if (urlCredential != null && !request.url.parameters.contains("url_key")) request.url.parameters.append("url_key", urlCredential)
      SecurityScheme.ADD_COOKIE_CREDENTIAL -> addCookieCredential?.let { addCookie(request, "ADD", it) }
      SecurityScheme.TOKEN_HEADER -> if (tokenHeader != null && !request.headers.contains("Authorization")) request.setHeader("Authorization", tokenHeader)
    }
  }

  /**
   * Adds the cookie [name] to [request], with its [value] unencoded.
   */
  private fun addCookie(
    request: HttpRequestBuilder,
    name: String,
    `value`: String,
  ) {
    val cookie = renderCookieHeader(Cookie(name, value, encoding = CookieEncoding.RAW))
    val cookies = request.headers[HttpHeaders.Cookie]
    request.headers[HttpHeaders.Cookie] = if (cookies == null) cookie else cookies + "; " + cookie
  }

  /**
   * The security schemes of the API, used by [authenticate].
   */
  public enum class SecurityScheme {
    /**
     * API key, sent in a header.
     */
    API_KEY_HEADER,
    /**
     * API key, sent in a query.
     */
    API_KEY_QUERY,
    /**
     * API key, sent in a cookie.
     */
    SESSION,
    /**
     * HTTP Basic authentication.
     */
    BASIC,
    /**
     * HTTP Bearer authentication.
     */
    BEARER,
    /**
     * OAuth 2 access token, sent as a Bearer token.
     */
    PETSTORE_AUTH,
    /**
     * OpenID Connect access token, sent as a Bearer token.
     */
    OIDC,
    /**
     * API key, sent in a header.
     */
    CLIENT_CREDENTIAL,
    /**
     * API key, sent in a header.
     */
    REQUEST_CREDENTIAL,
    /**
     * API key, sent in a cookie.
     */
    SCHEME_CREDENTIAL,
    /**
     * API key, sent in a header.
     */
    BASIC_PASSWORD_CREDENTIAL,
    /**
     * API key, sent in a header.
     */
    BASIC_CREDENTIAL,
    /**
     * API key, sent in a header.
     */
    LEVEL_CREDENTIAL,
    /**
     * API key, sent in a query.
     */
    URL_CREDENTIAL,
    /**
     * API key, sent in a cookie.
     */
    ADD_COOKIE_CREDENTIAL,
    /**
     * API key, sent in a header.
     */
    TOKEN_HEADER,
  }

  public companion object {
    public val defaultClientConfiguration: ClientConfiguration by lazy { ClientConfiguration() }

    /**
     * The API key parameters are kept for compatibility: a key passed here is added to every request.
     * Prefer the properties of ClientConfiguration, sent according to the security of each operation.
     */
    public fun defaultHttpClientConfig(
      baseUrl: String,
      json: Json,
      logLevel: LogLevel,
      apiKeyHeader: String? = null,
      apiKeyQuery: String? = null,
      clientCredential: String? = null,
      requestCredential: String? = null,
      basicPasswordCredential: String? = null,
      basicCredential: String? = null,
      levelCredential: String? = null,
      urlCredential: String? = null,
      tokenHeader: String? = null,
      userAgent: String? = null,
      httpClientAuthorization: HttpClientConfig<*>.() -> Unit,
    ): HttpClientConfig<*>.() -> Unit = {
      install(Logging) {
        level = logLevel
        sanitizeHeader { header -> header.lowercase() in setOf("authorization", "cookie", "set-cookie", "x-api-key", "x-client", "x-request", "x-basic-password", "x-basic", "x-level") }
      }
      install(ContentNegotiation) {
        json(json)
      }
      install(SSE)
      defaultRequest {
        url(baseUrl)
        apiKeyHeader?.let { setHeader("X-Api-Key", it) }
        apiKeyQuery?.let { url.parameters.append("api_key", it) }
        clientCredential?.let { setHeader("X-Client", it) }
        requestCredential?.let { setHeader("X-Request", it) }
        basicPasswordCredential?.let { setHeader("X-Basic-Password", it) }
        basicCredential?.let { setHeader("X-Basic", it) }
        levelCredential?.let { setHeader("X-Level", it) }
        urlCredential?.let { url.parameters.append("url_key", it) }
        tokenHeader?.let { setHeader("Authorization", it) }
      }
      if (userAgent != null) {
        install(UserAgent) {
          agent = userAgent
        }
      }
      httpClientAuthorization()
    }

  }
}
