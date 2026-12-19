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
import io.ktor.serialization.kotlinx.json.json
import kotlin.String
import kotlin.Throwable
import kotlin.Unit
import kotlin.collections.Map
import kotlinx.serialization.json.Json

public class ClientConfiguration(
  public val serverVariables: Map<String, String> = DEFAULT_SERVER_VARIABLES,
  public val baseUrl: String = serverUrl(serverVariables),
  public val logLevel: LogLevel = LogLevel.HEADERS,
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
