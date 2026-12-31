package component.parameter.names.api.client

import io.ktor.http.Headers
import kotlin.Int
import kotlin.String
import kotlin.Throwable

/**
 * Response of an operation: [T] is the body type of its successful responses.
 */
public sealed interface OperationResponse<out T> {
  public val headers: Headers
}

/**
 * Successful response declared by the specification ([body] is `Unit` when it has none).
 */
public sealed interface OperationResponseSuccess<out T> : OperationResponse<T> {
  public val body: T
}

/**
 * Failure response declared by the specification, of body [E] (`Unit` when it has none).
 */
public sealed interface OperationResponseFailure<out E> {
  public val body: E
}

/**
 * Response with a status not declared by the specification, or failure of the call.
 */
public sealed interface OperationResponseUnknownFailure {
  /**
   * The status of the response, null when none was received (e.g. network error).
   */
  public val statusCode: Int?

  /**
   * The body of the response as text, null when it is empty or could not be read.
   */
  public val rawBody: String?

  /**
   * The exception that stopped the call (network error, unreadable body), null for a status not declared by the specification.
   */
  public val cause: Throwable?
}
