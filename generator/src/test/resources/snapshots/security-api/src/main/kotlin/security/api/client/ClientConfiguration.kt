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
import io.ktor.client.request.HttpRequestBuilder
import io.ktor.client.request.basicAuth
import io.ktor.client.request.bearerAuth
import io.ktor.client.request.cookie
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
  public val userAgent: String? = null,
  public val engine: HttpClientEngineFactory<*> = CIO,
  public val json: Json = Json { 
      ignoreUnknownKeys = true
       },
  public val httpClientAuthorization: HttpClientConfig<*>.() -> Unit = {},
  public val httpClientConfig:
      HttpClientConfig<*>.() -> Unit = defaultHttpClientConfig(baseUrl, json, logLevel, userAgent, httpClientAuthorization),
  public val client: HttpClient = HttpClient(engine) { httpClientConfig() },
  public val exceptionLogger: Throwable.() -> Unit = { printStackTrace() },
) {
  /**
   * Adds to [request] the credentials of the first of the [requirements] (alternatives, each one a set of schemes
   * to use together) whose credentials are all configured. When no requirement can be fulfilled,
   * no credential is added. When [requirements] is null, every configured credential is added.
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
  }

  private fun addCredentials(request: HttpRequestBuilder, scheme: SecurityScheme) {
    when (scheme) {
      SecurityScheme.API_KEY_HEADER -> apiKeyHeader?.let { request.setHeader("X-Api-Key", it) }
      SecurityScheme.API_KEY_QUERY -> apiKeyQuery?.let { request.url.parameters.append("api_key", it) }
      SecurityScheme.SESSION -> session?.let { request.cookie("SESSION", it) }
      SecurityScheme.BASIC -> if (basicUsername != null && basicPassword != null) request.basicAuth(basicUsername, basicPassword)
      SecurityScheme.BEARER -> bearer?.let { request.bearerAuth(it) }
      SecurityScheme.PETSTORE_AUTH -> petstoreAuth?.let { request.bearerAuth(it) }
      SecurityScheme.OIDC -> oidc?.let { request.bearerAuth(it) }
      SecurityScheme.CLIENT_CREDENTIAL -> clientCredential?.let { request.setHeader("X-Client", it) }
    }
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
  }

  public companion object {
    public val defaultClientConfiguration: ClientConfiguration by lazy { ClientConfiguration() }

    public fun defaultHttpClientConfig(
      baseUrl: String,
      json: Json,
      logLevel: LogLevel,
      userAgent: String? = null,
      httpClientAuthorization: HttpClientConfig<*>.() -> Unit,
    ): HttpClientConfig<*>.() -> Unit = {
      install(Logging) {
        level = logLevel
        sanitizeHeader { header -> header.lowercase() in setOf("authorization", "cookie", "set-cookie", "x-api-key", "x-client") }
      }
      install(ContentNegotiation) {
        json(json)
      }
      defaultRequest {
        url(baseUrl)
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
