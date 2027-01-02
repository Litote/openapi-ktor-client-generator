package mastodon.api.client

import io.ktor.client.call.body
import io.ktor.client.request.`get`
import io.ktor.client.request.delete
import io.ktor.client.request.post
import io.ktor.client.request.put
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsChannel
import io.ktor.http.Headers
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
import kotlin.collections.Set
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.io.Buffer
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient
import mastodon.api.client.ClientConfiguration.Companion.defaultClientConfiguration
import mastodon.api.model.Announcement
import mastodon.api.model.Error
import mastodon.api.model.ValidationError

public interface AnnouncementsClient {
  /**
   * View all announcements
   */
  public suspend fun getAnnouncements(): GetAnnouncementsResponse

  /**
   * Dismiss an announcement
   */
  public suspend fun postAnnouncementDismiss(id: String): PostAnnouncementDismissResponse

  /**
   * Add a reaction to an announcement
   */
  public suspend fun updateAnnouncementReaction(id: String, name: String): UpdateAnnouncementReactionResponse

  /**
   * Remove a reaction from an announcement
   */
  public suspend fun deleteAnnouncementReaction(id: String, name: String): DeleteAnnouncementReactionResponse

  @Serializable
  public sealed class GetAnnouncementsResponse : OperationResponse<List<Announcement>> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetAnnouncementsResponseSuccess(
    override val body: List<Announcement>,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetAnnouncementsResponse(),
      OperationResponseSuccess<List<Announcement>> {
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
  public data class GetAnnouncementsResponseFailure401(
    override val body: Error,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetAnnouncementsResponse(),
      OperationResponseFailure<Error>

  @Serializable
  public data class GetAnnouncementsResponseFailure410(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetAnnouncementsResponse(),
      OperationResponseFailure<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class GetAnnouncementsResponseFailure(
    override val body: ValidationError,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetAnnouncementsResponse(),
      OperationResponseFailure<ValidationError>

  @Serializable
  public data class GetAnnouncementsResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : GetAnnouncementsResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class PostAnnouncementDismissResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class PostAnnouncementDismissResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : PostAnnouncementDismissResponse(),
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
  public data class PostAnnouncementDismissResponseFailure401(
    override val body: Error,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : PostAnnouncementDismissResponse(),
      OperationResponseFailure<Error>

  @Serializable
  public data class PostAnnouncementDismissResponseFailure410(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : PostAnnouncementDismissResponse(),
      OperationResponseFailure<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class PostAnnouncementDismissResponseFailure(
    override val body: ValidationError,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : PostAnnouncementDismissResponse(),
      OperationResponseFailure<ValidationError>

  @Serializable
  public data class PostAnnouncementDismissResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : PostAnnouncementDismissResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class UpdateAnnouncementReactionResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class UpdateAnnouncementReactionResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : UpdateAnnouncementReactionResponse(),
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
  public data class UpdateAnnouncementReactionResponseFailure401(
    override val body: Error,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : UpdateAnnouncementReactionResponse(),
      OperationResponseFailure<Error>

  @Serializable
  public data class UpdateAnnouncementReactionResponseFailure(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : UpdateAnnouncementReactionResponse(),
      OperationResponseFailure<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class UpdateAnnouncementReactionResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : UpdateAnnouncementReactionResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class DeleteAnnouncementReactionResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class DeleteAnnouncementReactionResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : DeleteAnnouncementReactionResponse(),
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
  public data class DeleteAnnouncementReactionResponseFailure401(
    override val body: Error,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : DeleteAnnouncementReactionResponse(),
      OperationResponseFailure<Error>

  @Serializable
  public data class DeleteAnnouncementReactionResponseFailure(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : DeleteAnnouncementReactionResponse(),
      OperationResponseFailure<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class DeleteAnnouncementReactionResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : DeleteAnnouncementReactionResponse(),
      OperationResponseUnknownFailure
}

public fun AnnouncementsClient(configuration: ClientConfiguration = defaultClientConfiguration): AnnouncementsClient = DefaultAnnouncementsClient(configuration)

public class DefaultAnnouncementsClient(
  private val configuration: ClientConfiguration = defaultClientConfiguration,
) : AnnouncementsClient {
  override suspend fun getAnnouncements(): AnnouncementsClient.GetAnnouncementsResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.`get`("api/v1/announcements") {
        configuration.authenticate(this, OAUTH2_SECURITY)
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> AnnouncementsClient.GetAnnouncementsResponseSuccess(response.body<List<Announcement>>(), response.headers)
        401, 404, 429, 503 -> AnnouncementsClient.GetAnnouncementsResponseFailure401(response.body<Error>(), response.headers)
        410 -> AnnouncementsClient.GetAnnouncementsResponseFailure410(response.headers)
        422 -> AnnouncementsClient.GetAnnouncementsResponseFailure(response.body<ValidationError>(), response.headers)
        else -> AnnouncementsClient.GetAnnouncementsResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return AnnouncementsClient.GetAnnouncementsResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun postAnnouncementDismiss(id: String): AnnouncementsClient.PostAnnouncementDismissResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.post("api/v1/announcements/{id}/dismiss".replace("/{id}", "/${id.encodeURLPathPart()}")) {
        configuration.authenticate(this, OAUTH2_SECURITY)
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> AnnouncementsClient.PostAnnouncementDismissResponseSuccess(response.headers)
        401, 404, 429, 503 -> AnnouncementsClient.PostAnnouncementDismissResponseFailure401(response.body<Error>(), response.headers)
        410 -> AnnouncementsClient.PostAnnouncementDismissResponseFailure410(response.headers)
        422 -> AnnouncementsClient.PostAnnouncementDismissResponseFailure(response.body<ValidationError>(), response.headers)
        else -> AnnouncementsClient.PostAnnouncementDismissResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return AnnouncementsClient.PostAnnouncementDismissResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun updateAnnouncementReaction(id: String, name: String): AnnouncementsClient.UpdateAnnouncementReactionResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.put("api/v1/announcements/{id}/reactions/{name}".replace("/{id}", "/${id.encodeURLPathPart()}").replace("/{name}", "/${name.encodeURLPathPart()}")) {
        configuration.authenticate(this, OAUTH2_SECURITY)
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> AnnouncementsClient.UpdateAnnouncementReactionResponseSuccess(response.headers)
        401, 404, 422, 429, 503 -> AnnouncementsClient.UpdateAnnouncementReactionResponseFailure401(response.body<Error>(), response.headers)
        410 -> AnnouncementsClient.UpdateAnnouncementReactionResponseFailure(response.headers)
        else -> AnnouncementsClient.UpdateAnnouncementReactionResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return AnnouncementsClient.UpdateAnnouncementReactionResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun deleteAnnouncementReaction(id: String, name: String): AnnouncementsClient.DeleteAnnouncementReactionResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.delete("api/v1/announcements/{id}/reactions/{name}".replace("/{id}", "/${id.encodeURLPathPart()}").replace("/{name}", "/${name.encodeURLPathPart()}")) {
        configuration.authenticate(this, OAUTH2_SECURITY)
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> AnnouncementsClient.DeleteAnnouncementReactionResponseSuccess(response.headers)
        401, 404, 422, 429, 503 -> AnnouncementsClient.DeleteAnnouncementReactionResponseFailure401(response.body<Error>(), response.headers)
        410 -> AnnouncementsClient.DeleteAnnouncementReactionResponseFailure(response.headers)
        else -> AnnouncementsClient.DeleteAnnouncementReactionResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return AnnouncementsClient.DeleteAnnouncementReactionResponseUnknownFailure(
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
