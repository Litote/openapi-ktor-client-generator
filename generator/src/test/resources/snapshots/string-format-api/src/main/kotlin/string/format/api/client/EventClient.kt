package string.format.api.client

import io.ktor.client.call.body
import io.ktor.client.request.`get`
import io.ktor.client.request.forms.FormDataContent
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsChannel
import io.ktor.http.Headers
import io.ktor.http.Parameters
import io.ktor.http.charset
import io.ktor.http.encodeURLPathPart
import io.ktor.utils.io.charsets.Charsets
import io.ktor.utils.io.core.readText
import io.ktor.utils.io.readAvailable
import kotlin.Exception
import kotlin.Int
import kotlin.Long
import kotlin.String
import kotlin.Throwable
import kotlin.Unit
import kotlin.collections.List
import kotlin.coroutines.cancellation.CancellationException
import kotlin.time.Instant
import kotlin.uuid.Uuid
import kotlinx.io.Buffer
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient
import string.format.api.client.ClientConfiguration.Companion.defaultClientConfiguration
import string.format.api.model.Event

public interface EventClient {
  public suspend fun getEvent(
    eventId: Uuid,
    since: Instant? = null,
    slots: List<Instant>? = null,
    day: String? = "2024-01-31",
    tenantId: Uuid? = ClientConfiguration.PARAMETER_TENANTID_DEFAULT_VALUE,
    period: Instant? = null,
  ): GetEventResponse

  public suspend fun createEvent(form: CreateEventForm): CreateEventResponse

  @Serializable
  public sealed class GetEventResponse : OperationResponse<Event> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetEventResponseSuccess(
    override val body: Event,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetEventResponse(),
      OperationResponseSuccess<Event>

  @Serializable
  public data class GetEventResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : GetEventResponse(),
      OperationResponseUnknownFailure

  public data class CreateEventForm(
    public val at: Instant,
    public val until: Instant? = null,
  )

  @Serializable
  public sealed class CreateEventResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class CreateEventResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : CreateEventResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class CreateEventResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : CreateEventResponse(),
      OperationResponseUnknownFailure
}

public fun EventClient(configuration: ClientConfiguration = defaultClientConfiguration): EventClient = DefaultEventClient(configuration)

public class DefaultEventClient(
  private val configuration: ClientConfiguration = defaultClientConfiguration,
) : EventClient {
  override suspend fun getEvent(
    eventId: Uuid,
    since: Instant?,
    slots: List<Instant>?,
    day: String?,
    tenantId: Uuid?,
    period: Instant?,
  ): EventClient.GetEventResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.`get`("events/{eventId}".replace("/{eventId}", "/${eventId.toString().encodeURLPathPart()}")) {
        url {
          if (since != null) {
            parameters.append("since", since.let { kotlin.time.Instant.fromEpochSeconds(it.epochSeconds, it.nanosecondsOfSecond / 1_000_000 * 1_000_000) }.toString())
          }
          if (slots != null) {
            parameters.appendAll("slots", slots.map { value -> value.let { kotlin.time.Instant.fromEpochSeconds(it.epochSeconds, it.nanosecondsOfSecond / 1_000_000 * 1_000_000) }.toString() })
          }
          if (day != null) {
            parameters.append("day", day)
          }
          if (tenantId != null) {
            parameters.append("tenantId", tenantId.toString())
          }
          if (period != null) {
            parameters.append("period", configuration.json.encodeToString(period.let { kotlin.time.Instant.fromEpochSeconds(it.epochSeconds, it.nanosecondsOfSecond / 1_000_000 * 1_000_000) }.toString()))
          }
        }
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> EventClient.GetEventResponseSuccess(response.body<Event>(), response.headers)
        else -> EventClient.GetEventResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return EventClient.GetEventResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun createEvent(form: EventClient.CreateEventForm): EventClient.CreateEventResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.post("events") {
        setBody(FormDataContent(Parameters.build {
        append("at", form.at.let { kotlin.time.Instant.fromEpochSeconds(it.epochSeconds, it.nanosecondsOfSecond / 1_000_000 * 1_000_000) }.toString())
        form.until?.let { value ->
          append("until", value.let { kotlin.time.Instant.fromEpochSeconds(it.epochSeconds, it.nanosecondsOfSecond / 1_000_000 * 1_000_000) }.toString())
        }
        }))
      }
      receivedResponse = response
      return when (response.status.value) {
        204 -> EventClient.CreateEventResponseSuccess(response.headers)
        else -> EventClient.CreateEventResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return EventClient.CreateEventResponseUnknownFailure(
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
