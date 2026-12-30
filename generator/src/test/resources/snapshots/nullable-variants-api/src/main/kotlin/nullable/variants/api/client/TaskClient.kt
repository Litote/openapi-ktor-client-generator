package nullable.variants.api.client

import io.ktor.client.call.body
import io.ktor.client.request.`get`
import io.ktor.client.request.forms.FormDataContent
import io.ktor.client.request.post
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.Headers
import io.ktor.http.Parameters
import io.ktor.http.ParametersBuilder
import io.ktor.http.contentType
import kotlin.Int
import kotlin.String
import kotlin.Unit
import kotlin.collections.List
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient
import kotlinx.serialization.builtins.serializer
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.encodeToJsonElement
import kotlinx.serialization.json.jsonObject
import nullable.variants.api.client.ClientConfiguration.Companion.defaultClientConfiguration
import nullable.variants.api.model.Owner
import nullable.variants.api.model.Status
import nullable.variants.api.model.Task

public interface TaskClient {
  public suspend fun listTasks(
    status: Status? = null,
    filter: Owner? = null,
    limit: Int? = 10,
    order: Order? = null,
    labels: List<String>? = null,
  ): ListTasksResponse

  public suspend fun setCurrentTask(request: Task?): SetCurrentTaskResponse

  public suspend fun submitForm(form: SubmitFormForm): SubmitFormResponse

  @Serializable
  public enum class Order {
    @SerialName("asc")
    ASC,
    @SerialName("desc")
    DESC,
    ;

    public fun serialName(): String = Order.serializer().descriptor.getElementName(this.ordinal)
  }

  @Serializable
  public sealed class ListTasksResponse : OperationResponse<List<Task>> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class ListTasksResponseSuccess(
    override val body: List<Task>,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : ListTasksResponse(),
      OperationResponseSuccess<List<Task>>

  @Serializable
  public data class ListTasksResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : ListTasksResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class SetCurrentTaskResponse : OperationResponse<Task?> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class SetCurrentTaskResponseSuccess(
    override val body: Task?,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : SetCurrentTaskResponse(),
      OperationResponseSuccess<Task?>

  @Serializable
  public data class SetCurrentTaskResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : SetCurrentTaskResponse(),
      OperationResponseUnknownFailure

  public data class SubmitFormForm(
    public val name: String,
    public val status: Status? = null,
    public val note: String? = null,
  )

  @Serializable
  public sealed class SubmitFormResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class SubmitFormResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : SubmitFormResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class SubmitFormResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : SubmitFormResponse(),
      OperationResponseUnknownFailure
}

public fun TaskClient(configuration: ClientConfiguration = defaultClientConfiguration): TaskClient = DefaultTaskClient(configuration)

public class DefaultTaskClient(
  private val configuration: ClientConfiguration = defaultClientConfiguration,
) : TaskClient {
  override suspend fun listTasks(
    status: Status?,
    filter: Owner?,
    limit: Int?,
    order: TaskClient.Order?,
    labels: List<String>?,
  ): TaskClient.ListTasksResponse {
    try {
      val response = configuration.client.`get`("tasks") {
        url {
          if (status != null) {
            parameters.append("status", status.serialName())
          }
          if (filter != null) {
            parameters.appendExplodedObject(configuration.json.encodeToJsonElement(filter).jsonObject)
          }
          if (limit != null) {
            parameters.append("limit", limit.toString())
          }
          if (order != null) {
            parameters.append("order", order.serialName())
          }
          if (labels != null) {
            parameters.appendAll("labels", labels)
          }
        }
      }
      return when (response.status.value) {
        200 -> TaskClient.ListTasksResponseSuccess(response.body<List<Task>>(), response.headers)
        else -> TaskClient.ListTasksResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return TaskClient.ListTasksResponseUnknownFailure(500)
    }
  }

  override suspend fun setCurrentTask(request: Task?): TaskClient.SetCurrentTaskResponse {
    try {
      val response = configuration.client.put("current") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      return when (response.status.value) {
        200 -> TaskClient.SetCurrentTaskResponseSuccess(response.body<Task?>(), response.headers)
        else -> TaskClient.SetCurrentTaskResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return TaskClient.SetCurrentTaskResponseUnknownFailure(500)
    }
  }

  override suspend fun submitForm(form: TaskClient.SubmitFormForm): TaskClient.SubmitFormResponse {
    try {
      val response = configuration.client.post("form") {
        setBody(FormDataContent(Parameters.build {
        append("name", form.name.toString())
        form.status?.let { value ->
          append("status", value.serialName())
        }
        form.note?.let { value ->
          append("note", value.toString())
        }
        }))
      }
      return when (response.status.value) {
        204 -> TaskClient.SubmitFormResponseSuccess(response.headers)
        else -> TaskClient.SubmitFormResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return TaskClient.SubmitFormResponseUnknownFailure(500)
    }
  }

  private fun ParametersBuilder.appendExplodedObject(`value`: JsonObject) {
    value.forEach { (key, element) -> appendAll(key, element.toParameterValues()) }
  }

  private fun JsonElement.toParameterValues(): List<String> = when (this) {
    is JsonNull -> emptyList()
    is JsonPrimitive -> listOf(content)
    is JsonArray -> flatMap { it.toParameterValues() }
    is JsonObject -> listOf(toString())
  }
}
