package sample.api.client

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
  public val baseUrl: String = "http://petstore.swagger.io/v2/",
  public val logLevel: LogLevel = LogLevel.HEADERS,
  /**
   * API key, sent in a header.
   */
  public val apiKeyHeader: String? = null,
  /**
   * API key, sent in a query.
   */
  public val apiKeyQueryParam: String? = null,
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
    SecurityScheme.API_KEY_QUERY_PARAM -> apiKeyQueryParam != null
  }

  private fun addCredentials(request: HttpRequestBuilder, scheme: SecurityScheme) {
    when (scheme) {
      SecurityScheme.API_KEY_HEADER -> if (apiKeyHeader != null && !request.headers.contains("X-Api-Key")) request.setHeader("X-Api-Key", apiKeyHeader)
      SecurityScheme.API_KEY_QUERY_PARAM -> if (apiKeyQueryParam != null && !request.url.parameters.contains("api_key")) request.url.parameters.append("api_key", apiKeyQueryParam)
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
    API_KEY_QUERY_PARAM,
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
      apiKeyQueryParam: String? = null,
      userAgent: String? = null,
      httpClientAuthorization: HttpClientConfig<*>.() -> Unit,
    ): HttpClientConfig<*>.() -> Unit = {
      install(Logging) {
        level = logLevel
        sanitizeHeader { header -> header.lowercase() in setOf("authorization", "cookie", "set-cookie", "x-api-key") }
      }
      install(ContentNegotiation) {
        json(json)
      }
      defaultRequest {
        url(baseUrl)
        apiKeyHeader?.let { setHeader("X-Api-Key", it) }
        apiKeyQueryParam?.let { url.parameters.append("api_key", it) }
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
