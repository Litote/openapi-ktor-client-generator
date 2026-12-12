package model.fidelity.api.client

import io.ktor.client.call.body
import io.ktor.client.request.`get`
import io.ktor.client.request.forms.FormDataContent
import io.ktor.client.request.forms.MultiPartFormDataContent
import io.ktor.client.request.forms.formData
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.Headers
import io.ktor.http.HttpHeaders
import io.ktor.http.Parameters
import io.ktor.http.contentType
import kotlin.ByteArray
import kotlin.Int
import kotlin.String
import kotlin.Unit
import kotlin.collections.List
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient
import model.fidelity.api.client.ClientConfiguration.Companion.defaultClientConfiguration
import model.fidelity.api.model.Account
import model.fidelity.api.model.AccountFilter
import model.fidelity.api.model.CurrentAccountResponse

public interface AccountClient {
  public suspend fun createAccount(request: Account): CreateAccountResponse

  public suspend fun searchAccounts(request: AccountFilter? = null): SearchAccountsResponse

  public suspend fun importAccounts(request: AccountFilter): ImportAccountsResponse

  public suspend fun uploadAvatar(form: UploadAvatarForm? = null): UploadAvatarResponse

  public suspend fun login(form: LoginForm? = null): LoginResponse

  public suspend fun currentAccount(): CurrentAccountResponse

  @Serializable
  public sealed class CreateAccountResponse : OperationResponse<Account> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class CreateAccountResponseSuccess(
    override val body: Account,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : CreateAccountResponse(),
      OperationResponseSuccess<Account>

  @Serializable
  public data class CreateAccountResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : CreateAccountResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class SearchAccountsResponse : OperationResponse<List<Account>> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class SearchAccountsResponseSuccess(
    override val body: List<Account>,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : SearchAccountsResponse(),
      OperationResponseSuccess<List<Account>>

  @Serializable
  public data class SearchAccountsResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : SearchAccountsResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class ImportAccountsResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class ImportAccountsResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : ImportAccountsResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class ImportAccountsResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : ImportAccountsResponse(),
      OperationResponseUnknownFailure

  public data class UploadAvatarForm(
    public val `file`: UploadAvatarFormFile? = null,
  )

  public data class UploadAvatarFormFile(
    public val bytes: ByteArray,
    public val contentType: ContentType,
    public val filename: String = "upload",
  )

  @Serializable
  public sealed class UploadAvatarResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class UploadAvatarResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : UploadAvatarResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class UploadAvatarResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : UploadAvatarResponse(),
      OperationResponseUnknownFailure

  public data class LoginForm(
    public val username: String? = null,
  )

  @Serializable
  public sealed class LoginResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class LoginResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : LoginResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class LoginResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : LoginResponse(),
      OperationResponseUnknownFailure

  @Serializable
  public sealed class CurrentAccountResponse : OperationResponse<model.fidelity.api.model.CurrentAccountResponse> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class CurrentAccountResponseSuccess(
    override val body: model.fidelity.api.model.CurrentAccountResponse,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : CurrentAccountResponse(),
      OperationResponseSuccess<model.fidelity.api.model.CurrentAccountResponse>

  @Serializable
  public data class CurrentAccountResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : CurrentAccountResponse(),
      OperationResponseUnknownFailure
}

public fun AccountClient(configuration: ClientConfiguration = defaultClientConfiguration): AccountClient = DefaultAccountClient(configuration)

public class DefaultAccountClient(
  private val configuration: ClientConfiguration = defaultClientConfiguration,
) : AccountClient {
  override suspend fun createAccount(request: Account): AccountClient.CreateAccountResponse {
    try {
      val response = configuration.client.post("accounts") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      return when (response.status.value) {
        201 -> AccountClient.CreateAccountResponseSuccess(response.body<Account>(), response.headers)
        else -> AccountClient.CreateAccountResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return AccountClient.CreateAccountResponseUnknownFailure(500)
    }
  }

  override suspend fun searchAccounts(request: AccountFilter?): AccountClient.SearchAccountsResponse {
    try {
      val response = configuration.client.post("accounts/search") {
        if (request != null) {
          setBody(request)
          contentType(ContentType.Application.Json)
        }
      }
      return when (response.status.value) {
        200 -> AccountClient.SearchAccountsResponseSuccess(response.body<List<Account>>(), response.headers)
        else -> AccountClient.SearchAccountsResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return AccountClient.SearchAccountsResponseUnknownFailure(500)
    }
  }

  override suspend fun importAccounts(request: AccountFilter): AccountClient.ImportAccountsResponse {
    try {
      val response = configuration.client.post("accounts/import") {
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      return when (response.status.value) {
        204 -> AccountClient.ImportAccountsResponseSuccess(response.headers)
        else -> AccountClient.ImportAccountsResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return AccountClient.ImportAccountsResponseUnknownFailure(500)
    }
  }

  override suspend fun uploadAvatar(form: AccountClient.UploadAvatarForm?): AccountClient.UploadAvatarResponse {
    try {
      val response = configuration.client.post("accounts/avatar") {
        if (form != null) {
          setBody(MultiPartFormDataContent(formData {
          form.file?.let { value ->
            append("file", value.bytes, Headers.build {
              append(HttpHeaders.ContentType, value.contentType.toString())
              append(HttpHeaders.ContentDisposition, "form-data; name=\"file\"; filename=\"" + value.filename.replace("\\", "\\\\").replace("\"", "\\\"") + "\"")
            })
          }
          }))
        }
      }
      return when (response.status.value) {
        204 -> AccountClient.UploadAvatarResponseSuccess(response.headers)
        else -> AccountClient.UploadAvatarResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return AccountClient.UploadAvatarResponseUnknownFailure(500)
    }
  }

  override suspend fun login(form: AccountClient.LoginForm?): AccountClient.LoginResponse {
    try {
      val response = configuration.client.post("accounts/login") {
        if (form != null) {
          setBody(FormDataContent(Parameters.build {
          form.username?.let { value ->
            append("username", value.toString())
          }
          }))
        }
      }
      return when (response.status.value) {
        204 -> AccountClient.LoginResponseSuccess(response.headers)
        else -> AccountClient.LoginResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return AccountClient.LoginResponseUnknownFailure(500)
    }
  }

  override suspend fun currentAccount(): AccountClient.CurrentAccountResponse {
    try {
      val response = configuration.client.`get`("accounts/current") {
      }
      return when (response.status.value) {
        200 -> AccountClient.CurrentAccountResponseSuccess(response.body<CurrentAccountResponse>(), response.headers)
        else -> AccountClient.CurrentAccountResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return AccountClient.CurrentAccountResponseUnknownFailure(500)
    }
  }
}
