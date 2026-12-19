package mastodon.api.client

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
import io.ktor.client.request.bearerAuth
import io.ktor.http.HttpHeaders
import io.ktor.serialization.kotlinx.json.json
import kotlin.Boolean
import kotlin.String
import kotlin.Throwable
import kotlin.Unit
import kotlin.collections.List
import kotlin.collections.Map
import kotlin.collections.Set
import kotlinx.serialization.json.Json

public class ClientConfiguration(
  public val serverVariables: Map<String, String> = DEFAULT_SERVER_VARIABLES,
  public val baseUrl: String = serverUrl(serverVariables),
  public val logLevel: LogLevel = LogLevel.HEADERS,
  /**
   * OAuth 2 access token, sent as a Bearer token.
   */
  public val oauth2: String? = null,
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
    SecurityScheme.OAUTH2 -> oauth2 != null
  }

  private fun addCredentials(request: HttpRequestBuilder, scheme: SecurityScheme) {
    when (scheme) {
      SecurityScheme.OAUTH2 -> if (oauth2 != null && !request.headers.contains(HttpHeaders.Authorization)) request.bearerAuth(oauth2)
    }
  }

  /**
   * The security schemes of the API, used by [authenticate].
   */
  public enum class SecurityScheme {
    /**
     * OAuth 2 access token, sent as a Bearer token.
     */
    OAUTH2,
  }

  public companion object {
    public val defaultClientConfiguration: ClientConfiguration by lazy { ClientConfiguration() }

    /**
     * The URL of the server, with a `{name}` placeholder for each server variable.
     */
    public const val SERVER_URL_TEMPLATE: String = "https://{hostname}/"

    /**
     * The default value of each server variable, by name.
     */
    public val DEFAULT_SERVER_VARIABLES: Map<String, String> =
        mapOf("hostname" to "mastodon.example")

    /**
     * Returns [SERVER_URL_TEMPLATE] with the given values of the server variables, and the default values of the others.
     */
    public fun serverUrl(serverVariables: Map<String, String> = DEFAULT_SERVER_VARIABLES): String {
      val unknown = serverVariables.keys - DEFAULT_SERVER_VARIABLES.keys
      require(unknown.isEmpty()) { "Unknown server variables: " + unknown + ". Known variables: " + DEFAULT_SERVER_VARIABLES.keys }
      return (DEFAULT_SERVER_VARIABLES + serverVariables).entries.fold(SERVER_URL_TEMPLATE) { url, (name, value) -> url.replace("{" + name + "}", value) }
    }

    public fun defaultHttpClientConfig(
      baseUrl: String,
      json: Json,
      logLevel: LogLevel,
      userAgent: String? = null,
      httpClientAuthorization: HttpClientConfig<*>.() -> Unit,
    ): HttpClientConfig<*>.() -> Unit = {
      install(Logging) {
        level = logLevel
        sanitizeHeader { header -> header.lowercase() in setOf("authorization", "cookie", "set-cookie") }
      }
      install(ContentNegotiation) {
        json(json)
      }
      install(SSE)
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
