package component.parameter.names.api.client

import io.ktor.client.HttpClient
import io.ktor.client.HttpClientConfig
import io.ktor.client.engine.HttpClientEngineFactory
import io.ktor.client.engine.cio.CIO
import io.ktor.client.plugins.UserAgent
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logging
import io.ktor.serialization.kotlinx.json.json
import kotlin.Long
import kotlin.String
import kotlin.Throwable
import kotlin.Unit
import kotlinx.serialization.json.Json

public class ClientConfiguration(
  public val baseUrl: String = "https://api.example.com/",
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

    public const val PARAMETER_PUBLIC_EVENTS_PER_PAGE_DEFAULT_VALUE: Long = 15

    public const val PARAMETER_PER_PAGE_DEFAULT_VALUE: Long = 30

    public const val PARAMETER_VARIABLES_PER_PAGE_DEFAULT_VALUE: Long = 10

    public const val PARAMETER_PER_PAGE_HYPHEN_DEFAULT_VALUE: Long = 5

    public const val PARAMETER_PAGE_DEFAULT_VALUE: Long = 1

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
