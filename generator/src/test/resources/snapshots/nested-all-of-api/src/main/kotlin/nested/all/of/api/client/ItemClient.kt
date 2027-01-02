package nested.all.of.api.client

import io.ktor.client.call.body
import io.ktor.client.request.`get`
import io.ktor.client.request.put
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
import kotlin.Exception
import kotlin.Int
import kotlin.Long
import kotlin.String
import kotlin.Throwable
import kotlin.Unit
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.io.Buffer
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient
import nested.all.of.api.client.ClientConfiguration.Companion.defaultClientConfiguration
import nested.all.of.api.model.Child
import nested.all.of.api.model.Group
import nested.all.of.api.model.NarrowChild
import nested.all.of.api.model.Pair
import nested.all.of.api.model.Shared
import nested.all.of.api.model.SharedChild
import nested.all.of.api.model.Strict

public interface ItemClient {
  public suspend fun getChild(): GetChildResponse

  public suspend fun setChild(request: Child): SetChildResponse

  public suspend fun getStrict(): GetStrictResponse

  public suspend fun setStrict(request: Strict): SetStrictResponse

  public suspend fun getNarrow(): GetNarrowResponse

  public suspend fun setNarrow(request: NarrowChild): SetNarrowResponse

  public suspend fun getShared(): GetSharedResponse

  public suspend fun setShared(request: Shared): SetSharedResponse

  public suspend fun getSharedChild(): GetSharedChildResponse

  public suspend fun setSharedChild(request: SharedChild): SetSharedChildResponse

  public suspend fun getPair(): GetPairResponse

  public suspend fun setPair(request: Pair): SetPairResponse

  public suspend fun getGroup(): GetGroupResponse

  public suspend fun setGroup(request: Group): SetGroupResponse

  @Serializable
  public sealed class GetChildResponse : OperationResponse<Child> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetChildResponseSuccess(
    override val body: Child,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetChildResponse(),
      OperationResponseSuccess<Child>

  @Serializable
  public data class GetChildResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : GetChildResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class SetChildResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class SetChildResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : SetChildResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class SetChildResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : SetChildResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class GetStrictResponse : OperationResponse<Strict> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetStrictResponseSuccess(
    override val body: Strict,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetStrictResponse(),
      OperationResponseSuccess<Strict>

  @Serializable
  public data class GetStrictResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : GetStrictResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class SetStrictResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class SetStrictResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : SetStrictResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class SetStrictResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : SetStrictResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class GetNarrowResponse : OperationResponse<NarrowChild> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetNarrowResponseSuccess(
    override val body: NarrowChild,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetNarrowResponse(),
      OperationResponseSuccess<NarrowChild>

  @Serializable
  public data class GetNarrowResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : GetNarrowResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class SetNarrowResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class SetNarrowResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : SetNarrowResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class SetNarrowResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : SetNarrowResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class GetSharedResponse : OperationResponse<Shared> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetSharedResponseSuccess(
    override val body: Shared,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetSharedResponse(),
      OperationResponseSuccess<Shared>

  @Serializable
  public data class GetSharedResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : GetSharedResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class SetSharedResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class SetSharedResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : SetSharedResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class SetSharedResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : SetSharedResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class GetSharedChildResponse : OperationResponse<SharedChild> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetSharedChildResponseSuccess(
    override val body: SharedChild,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetSharedChildResponse(),
      OperationResponseSuccess<SharedChild>

  @Serializable
  public data class GetSharedChildResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : GetSharedChildResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class SetSharedChildResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class SetSharedChildResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : SetSharedChildResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class SetSharedChildResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : SetSharedChildResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class GetPairResponse : OperationResponse<Pair> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetPairResponseSuccess(
    override val body: Pair,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetPairResponse(),
      OperationResponseSuccess<Pair>

  @Serializable
  public data class GetPairResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : GetPairResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class SetPairResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class SetPairResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : SetPairResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class SetPairResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : SetPairResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class GetGroupResponse : OperationResponse<Group> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetGroupResponseSuccess(
    override val body: Group,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetGroupResponse(),
      OperationResponseSuccess<Group>

  @Serializable
  public data class GetGroupResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : GetGroupResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class SetGroupResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class SetGroupResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : SetGroupResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class SetGroupResponseUnknownFailure(
    override val statusCode: Int?,
    @Transient
    override val headers: Headers = Headers.Empty,
    override val rawBody: String? = null,
    @Transient
    override val cause: Throwable? = null,
  ) : SetGroupResponse(),
      OperationResponseUnknownFailure
}

public fun ItemClient(configuration: ClientConfiguration = defaultClientConfiguration): ItemClient = DefaultItemClient(configuration)

public class DefaultItemClient(
  private val configuration: ClientConfiguration = defaultClientConfiguration,
) : ItemClient {
  override suspend fun getChild(): ItemClient.GetChildResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.`get`("child") {
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> ItemClient.GetChildResponseSuccess(response.body<Child>(), response.headers)
        else -> ItemClient.GetChildResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ItemClient.GetChildResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun setChild(request: Child): ItemClient.SetChildResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.put("child") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      receivedResponse = response
      return when (response.status.value) {
        204 -> ItemClient.SetChildResponseSuccess(response.headers)
        else -> ItemClient.SetChildResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ItemClient.SetChildResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun getStrict(): ItemClient.GetStrictResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.`get`("strict") {
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> ItemClient.GetStrictResponseSuccess(response.body<Strict>(), response.headers)
        else -> ItemClient.GetStrictResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ItemClient.GetStrictResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun setStrict(request: Strict): ItemClient.SetStrictResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.put("strict") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      receivedResponse = response
      return when (response.status.value) {
        204 -> ItemClient.SetStrictResponseSuccess(response.headers)
        else -> ItemClient.SetStrictResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ItemClient.SetStrictResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun getNarrow(): ItemClient.GetNarrowResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.`get`("narrow") {
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> ItemClient.GetNarrowResponseSuccess(response.body<NarrowChild>(), response.headers)
        else -> ItemClient.GetNarrowResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ItemClient.GetNarrowResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun setNarrow(request: NarrowChild): ItemClient.SetNarrowResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.put("narrow") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      receivedResponse = response
      return when (response.status.value) {
        204 -> ItemClient.SetNarrowResponseSuccess(response.headers)
        else -> ItemClient.SetNarrowResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ItemClient.SetNarrowResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun getShared(): ItemClient.GetSharedResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.`get`("shared") {
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> ItemClient.GetSharedResponseSuccess(response.body<Shared>(), response.headers)
        else -> ItemClient.GetSharedResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ItemClient.GetSharedResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun setShared(request: Shared): ItemClient.SetSharedResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.put("shared") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      receivedResponse = response
      return when (response.status.value) {
        204 -> ItemClient.SetSharedResponseSuccess(response.headers)
        else -> ItemClient.SetSharedResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ItemClient.SetSharedResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun getSharedChild(): ItemClient.GetSharedChildResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.`get`("shared-child") {
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> ItemClient.GetSharedChildResponseSuccess(response.body<SharedChild>(), response.headers)
        else -> ItemClient.GetSharedChildResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ItemClient.GetSharedChildResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun setSharedChild(request: SharedChild): ItemClient.SetSharedChildResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.put("shared-child") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      receivedResponse = response
      return when (response.status.value) {
        204 -> ItemClient.SetSharedChildResponseSuccess(response.headers)
        else -> ItemClient.SetSharedChildResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ItemClient.SetSharedChildResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun getPair(): ItemClient.GetPairResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.`get`("pair") {
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> ItemClient.GetPairResponseSuccess(response.body<Pair>(), response.headers)
        else -> ItemClient.GetPairResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ItemClient.GetPairResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun setPair(request: Pair): ItemClient.SetPairResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.put("pair") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      receivedResponse = response
      return when (response.status.value) {
        204 -> ItemClient.SetPairResponseSuccess(response.headers)
        else -> ItemClient.SetPairResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ItemClient.SetPairResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun getGroup(): ItemClient.GetGroupResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.`get`("group") {
      }
      receivedResponse = response
      return when (response.status.value) {
        200 -> ItemClient.GetGroupResponseSuccess(response.body<Group>(), response.headers)
        else -> ItemClient.GetGroupResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ItemClient.GetGroupResponseUnknownFailure(
        statusCode = receivedResponse?.status?.value,
        headers = receivedResponse?.headers ?: Headers.Empty,
        rawBody = receivedResponse?.let { rawBodyText(it) },
        cause = e,
      )
    }
  }

  override suspend fun setGroup(request: Group): ItemClient.SetGroupResponse {
    var receivedResponse: HttpResponse? = null
    try {
      val response = configuration.client.put("group") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      receivedResponse = response
      return when (response.status.value) {
        204 -> ItemClient.SetGroupResponseSuccess(response.headers)
        else -> ItemClient.SetGroupResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ItemClient.SetGroupResponseUnknownFailure(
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
