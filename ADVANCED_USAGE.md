# Advanced usage

### `ClientConfiguration` parameters

All parameters have sensible defaults — only override what you need.

| Parameter | Type | Default | Description |
|---|---|---|---|
| `serverVariables` | `Map<String, String>` | `DEFAULT_SERVER_VARIABLES` | Only when the server URL of the spec has variables, see [Server variables](#server-variables) |
| `baseUrl` | `String` | URL of the first server of the spec | Base URL prepended to every request |
| `logLevel` | `LogLevel` | `LogLevel.HEADERS` | Ktor logging verbosity (`ALL`, `HEADERS`, `BODY`, `INFO`, `NONE`). `Authorization`, `Cookie`, `Set-Cookie` and the header API keys are masked. An API key sent in the query stays visible in the logged URL |
| credentials | `String?` | `null` | One parameter per security scheme of the spec (two for HTTP Basic), see [Authentication](#authentication) |
| `userAgent` | `String?` | `userAgent` generator property, or `null` | `User-Agent` header sent with every request (see [User-Agent](#user-agent)). `null` keeps the Ktor default |
| `engine` | `HttpClientEngineFactory<*>` (`HttpClientEngineFactory<*>?` with `engine = "platform"`) | `engine` generator property (`CIO`) | Ktor engine (swap for `MockEngine` in tests, `OkHttp` on Android, etc.), see [HTTP engine](#http-engine) |
| `json` | `Json` | `Json { ignoreUnknownKeys = true }` | kotlinx.serialization `Json` instance |
| `httpClientAuthorization` | `HttpClientConfig<*>.() -> Unit` | `{}` | Hook to inject auth headers or other per-request config |
| `httpClientConfig` | `HttpClientConfig<*>.() -> Unit` | `defaultHttpClientConfig(…)` | Full Ktor client config — override to replace the default setup entirely |
| `client` | `HttpClient` | built from `engine` + `httpClientConfig` | Pre-built `HttpClient` — inject a mock in tests |
| `exceptionLogger` | `Throwable.() -> Unit` | `{ printStackTrace() }` | Called when a client catches an unexpected exception (`CancellationException` is always rethrown and never passed to this logger) |

### Server variables

`baseUrl` defaults to the URL of the first server of the spec. When this URL has variables, such as
`https://{hostname}` with a `hostname` variable whose `default` is `mastodon.example`, `ClientConfiguration` gets a
`serverVariables` parameter, before `baseUrl`, and its companion object gets:

- `SERVER_URL_TEMPLATE`: the URL with its `{name}` placeholders (`"https://{hostname}/"`);
- `DEFAULT_SERVER_VARIABLES`: the `default` value of each variable (`mapOf("hostname" to "mastodon.example")`);
- `serverUrl(serverVariables)`: the template with the given values, and the default values of the variables not given.
  An unknown variable name throws an `IllegalArgumentException`.

```kotlin
ClientConfiguration()                                                  // https://mastodon.example/
ClientConfiguration(serverVariables = mapOf("hostname" to "my.instance")) // https://my.instance/
ClientConfiguration(baseUrl = "https://other.instance/")               // serverVariables is then ignored
```

Since `serverVariables` is the first parameter, `baseUrl` must be passed by name: `ClientConfiguration("https://…")`
does not compile for such a spec.

A relative server URL (`/api/v1`) is not supported: Ktor would send the requests to `http://localhost`. The generator
logs a warning and uses `http://localhost:8080/`, so pass `baseUrl` explicitly.

The `servers` of a path or of an operation are not used: all the requests of a client are sent to its `baseUrl`. The generator
logs a warning with the operations that declare another server than the one of the document. Call them with another client:

```kotlin
val uploadClient = UploadClient(ClientConfiguration(baseUrl = "https://uploads.example.com/"))
```

### Authentication

Each security scheme of the spec (`components.securitySchemes`) adds `String? = null` parameters to `ClientConfiguration`,
named after the scheme in camelCase (`api_key_header` → `apiKeyHeader`, `BearerAuth` → `bearerAuth`, `OAuth2` → `oauth2`,
`API_KEY` → `apiKey`). A name already used by another parameter (`client`, `json`, a parameter of another scheme, …) or by
the generated code (`url`, `level`, …) gets a `Credential` suffix (`clientCredential`), as does a name used by a module parameter such as `accessToken` (the
`SecurityScheme` enum constant keeps the name of the scheme: `ACCESS_TOKEN`).

| Scheme | Parameters | Sent as |
|---|---|---|
| `type: apiKey`, `in: header` | `<scheme>` | the header `name` |
| `type: apiKey`, `in: query` | `<scheme>` | the query parameter `name` |
| `type: apiKey`, `in: cookie` | `<scheme>` | the cookie `name` |
| `type: http`, `scheme: basic` | `<scheme>Username`, `<scheme>Password` | `Authorization: Basic …` |
| `type: http`, `scheme: bearer` | `<scheme>` | `Authorization: Bearer <token>` |
| `type: oauth2`, `type: openIdConnect` | `<scheme>` (the access token, obtained by your own code) | `Authorization: Bearer <token>` |

Other `http` schemes (`digest`, …) are ignored with a warning. So are the `mutualTLS` ones: set the client certificate in the HTTP
engine (`httpClientConfig` or `client`). The other schemes of their requirements are still used.

```kotlin
val client = PetClient(ClientConfiguration(bearer = token))
```

The credentials are added to each request according to the `security` of its operation, or the root `security` of the spec:

- the first requirement whose credentials are all set is used (`[{apiKey: [], session: []}, {basic: []}]`: the API key
  and the session cookie when both are set, else the user name and the password);
- when no requirement can be fulfilled, or for `security: []`, no credential is sent;
- a requirement that uses an unsupported scheme is ignored;
- when the spec declares no `security`, every credential that is set is sent;
- a single credential is sent in the `Authorization` header (HTTP Basic, Bearer, OAuth 2, OpenID Connect, or an API key
  sent in this header): the first one;
- an API key is not added when the header or the query parameter is already set (by a parameter of the operation, for
  example);
- an API key sent in a cookie is not encoded.

The credentials are added by the generated operations only: a request sent directly with `configuration.client` carries
none (call `configuration.authenticate(this)` in its request block to add them).

The token of OAuth 2 and OpenID Connect is not refreshed: build a new `ClientConfiguration`, or install the Ktor `Auth`
plugin with `httpClientAuthorization`. `ClientConfiguration` also exposes the generated `SecurityScheme` enum and
`authenticate(request, requirements)`, which adds the credentials to a request.

When the spec does not declare its security scheme, prefer adding it to the spec. Otherwise, set the header with
`httpClientAuthorization` (this also replaces the `BasicAuthModule` of the previous versions):

```kotlin
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.request.header

val configuration = ClientConfiguration(
    httpClientAuthorization = { defaultRequest { header("Authorization", "Bearer $token") } },
)
```

The token is then sent with every request.

### User-Agent

Some public APIs ask clients to identify themselves with a `User-Agent` header. Set its default value with the
`userAgent` generator property:

```kotlin
apiClientGenerator {
    generators {
        create("openapi") {
            userAgent = "MyApp/1.0 (+https://example.com)"
        }
    }
}
```

Every `ClientConfiguration()` then sends this header. It can still be changed at runtime:
`ClientConfiguration(userAgent = "MyApp/2.0 (+mailto:contact@example.com)")`. A `User-Agent` header set on a request
takes precedence. The header is installed with the Ktor `UserAgent` plugin by `defaultHttpClientConfig`, so it is
not applied when `httpClientConfig` or `client` is replaced.

#### In a browser

Browsers do not let scripts change the `User-Agent` header (nor the `Referer` header): on Kotlin/JS and Kotlin/Wasm
targets running in a browser, the `userAgent` value is ignored and the browser sends its own `User-Agent`.
The calling site is then identified by the `Referer` header, which the browser fills in from the page URL. If the
API asks clients to identify themselves:

- check whether the API accepts the `Referer` in place of the `User-Agent` (for instance when the site shows a
  contact address);
- display the contact information required by the API on the site;
- keep a `Referrer-Policy` that sends the `Referer` to the API. The browser default
  (`strict-origin-when-cross-origin`) sends only the origin (`https://example.com/`) to another site, and
  `no-referrer` removes it.

Nothing in the generated code checks these points.

### HTTP engine

`ClientConfiguration` uses the Ktor `CIO` engine by default. CIO supports HTTPS only on the JVM: on Kotlin/Native
the calls fail with "TLS sessions are not supported on Native platform". Choose another default engine with the
`engine` generator property:

```kotlin
apiClientGenerator {
    generators {
        create("openapi") {
            // a single engine, for every platform
            engine = "io.ktor.client.engine.okhttp.OkHttp"
            // or: no default engine, Ktor selects the engine available on each platform
            engine = "platform"
        }
    }
}
```

With `"platform"`, `engine` is `null` by default and the `HttpClient` is created without engine: Ktor uses the engine
found in the dependencies of each platform. `io.ktor:ktor-client-engine-defaults` (experimental, Ktor 3.6.0+) adds
OkHttp on the JVM and Android, Curl on Linux, Darwin on Apple platforms and Js on JS/Wasm; you can also declare the
engines yourself in each source set. The `ktor-client-cio` dependency is then no longer needed.

```kotlin
kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation("io.ktor:ktor-client-engine-defaults:<ktor version>")
        }
    }
}
```

### Testing code that uses a client

Since each client is an interface, it can be replaced by a fake in tests, without any mocking library.
This also works in Kotlin Multiplatform `commonTest`:

```kotlin
val fakeClient =
    object : UserClient {
        override suspend fun getUsers(): UserClient.GetUsersResponse =
            UserClient.GetUsersResponseSuccess(listOf(User(id = "1", name = "Alice")))
        // other operations...
    }
```

Mocking libraries can work too.

### Request body types

| Request media type | Generated `request` type |
|---|---|
| `application/json`, `application/yaml`, `application/<name>+json`, `*/*` with a schema | The schema type |
| `application/x-ndjson`, … with an item schema | `List<Item>` (see [JSON sequences](#json-sequences-ndjson-json-lines)) |
| Only `text/*` types | `String` |
| `application/octet-stream`, `image/png`, `application/xml`, … (any other type) | `ByteArray` |
| `multipart/form-data`, `application/x-www-form-urlencoded` | A form class (see [Form fields](#form-fields)) |

JSON is used when a request declares it with another type, except a form. When a text or binary request declares several media
types, the caller chooses the one to send with the `requestContentType` parameter. A range (`image/*`) is sent with the default
media type of Ktor: `application/octet-stream` for the bytes, `text/plain` for a text.

### Response body types

The type of the `body` property of each generated response class depends on the declared media type:

| Response media type | Generated `body` type |
|---|---|
| `application/json`, `application/yaml`, `*/*` with a schema | The schema type (`ByteArray` for a `type: string, format: binary` schema) |
| `application/x-ndjson`, `application/jsonl`, `application/json-seq`, … with an item schema | `List<Item>` (see [JSON sequences](#json-sequences-ndjson-json-lines)) |
| `text/plain`, `text/csv`, … (any `text/*`) | `String` |
| `application/octet-stream`, `image/png`, `application/pdf`, … (any other non-JSON type) | `ByteArray` |
| `text/event-stream` | SSE operation (a `block: suspend ClientSSESession.() -> Unit` callback, plus a `Flow` of typed events with an `itemSchema`, see [Server-sent events](#server-sent-events)) |

A JSON string body is encoded and decoded: `setGreeting("hi")` sends `"hi"`, with its quotes. A response declared as a JSON string but
sent as a plain text, without quotes, is returned as is.

For text and binary responses, the generated method also sends an `Accept` header with the declared media types.
When a response declares both JSON and a binary type, the JSON schema is used.

```kotlin
when (val response = client.downloadFile("42")) {
    is DownloadFileResponseSuccess -> File("report.pdf").writeBytes(response.body)
    else -> error("download failed: $response")
}
```

This method loads the whole body into memory.

#### Streaming binary responses

To read a large binary body without loading it into memory, use the streaming variant. The generator adds it,
next to the method above, to every operation with a binary successful response (`ByteArray` body):
`<operation>Streaming(..., block)`. Its successful response carries a `ByteReadChannel` instead of a `ByteArray`. The other
bodies (for example a JSON error) are read as usual.

```kotlin
client.downloadFileStreaming("42") { response ->
    when (response) {
        is FilesClient.DownloadFileStreamingResponseSuccess ->
            SystemFileSystem.sink(Path("report.pdf")).use { sink -> response.body.readTo(sink) }
        else -> error("download failed: $response")
    }
}
```

- The channel can only be read inside `block`: the response is released when `block` returns. The method returns the
  value returned by `block`.
- An exception thrown before `block` is invoked (for example a connection error) is passed to `exceptionLogger`, and
  `block` receives the `UnknownFailure` response, with its `cause`. An exception thrown by `block`, including a network error while
  reading the channel, is propagated.
- The streaming response classes are neither serializable nor data classes.
- With the Logging plugin, `LogLevel.BODY` (or `ALL`) reads the body to log it: keep the default `LogLevel.HEADERS` for
  large files.

#### JSON sequences (NDJSON, JSON Lines)

A response whose media type is a sequence of JSON items (`application/x-ndjson`, `application/ndjson`,
`application/jsonl`, `application/jsonlines`, `application/x-jsonlines`, `application/json-seq` or `*+json-seq`) is read
item by item. The item type comes from:

1. the OpenAPI 3.2 `itemSchema` of the media type;
2. otherwise the `items` of an array `schema` (the 3.2 way to describe the whole sequence);
3. otherwise the `schema` itself (as specifications written before 3.2 usually do).

```yaml
responses:
  "200":
    content:
      application/x-ndjson:
        itemSchema:
          $ref: "#/components/schemas/Event"
```

The method reads the whole body into a `List<Event>`, and the streaming variant `<operation>Streaming(..., block)`
gives a `Flow<Event>`, decoded while the body is received:

```kotlin
client.listEventsStreaming { response ->
    when (response) {
        is EventsClient.ListEventsStreamingResponseSuccess -> response.body.collect { event -> println(event) }
        else -> error("failed: $response")
    }
}
```

- NDJSON and JSON Lines: each non-blank line is one item. These formats forbid line breaks inside a value.
- `json-seq` (RFC 7464): each record starts with the record separator (RS) and runs up to the next one or to the end of
  the body, so its JSON value can span several lines (indented JSON).
- An inline object item schema is generated as a nested `<Operation>ResponseItem` class.
- The flow can only be collected inside `block`, like the channel of a binary response. An item that cannot be decoded
  makes the collection throw a `SerializationException`.
- A request body with such a media type is a `List<Item>` parameter, sent as one line per item (preceded by the record
  separator for `json-seq`). When the body also declares `application/json` (or YAML) with a schema, that representation
  is the default, whatever the order of the media types, as for responses.
- When several media types of a request body (JSON, YAML, JSON sequences) give the same Kotlin type, for example
  `application/json` with an array of `Event` and `application/x-ndjson` with an `Event` item schema, the method gets a
  `requestContentType` parameter, typed with a nested `<Operation>RequestContentType` enum (one constant per media type,
  e.g. `APPLICATION_X_NDJSON`), whose default is the JSON (or YAML) one:

```kotlin
client.importEvents(events) // sent as application/json
client.importEvents(events, requestContentType = EventsClient.ImportEventsRequestContentType.APPLICATION_X_NDJSON)
```

  When their types differ, only the default representation is generated.
- When the request body can be sent as a JSON sequence (its own media type, or one of the representations above), the
  method also gets an overload taking a `Flow<Item>`, sent in that JSON sequence media type. Each item is written and
  flushed as soon as it is emitted, so the sequence is never held in memory:

```kotlin
client.importEvents(flow { events.forEach { emit(it) } })
```

  The body is required in this overload. If the request is sent again (retry, redirect), the flow is collected again.
  With `LogLevel.BODY`, the Ktor logging plugin reads the body to log it. Only the regular method has this overload, not
  its `Streaming` variant.
- Without any schema, the media type is read as a binary body.
- Media types declared as `$ref: "#/components/mediaTypes/..."` (OpenAPI 3.2) are resolved.

#### Server-sent events

An operation whose success response is `text/event-stream` takes a `block: suspend ClientSSESession.() -> Unit`, which
receives the raw Ktor `ServerSentEvent`s. The generated `ClientConfiguration` installs the Ktor `SSE` plugin when the
specification has such operations. The request uses the method of the operation (a `POST` stays a `POST`), with its parameters and its
request body.

When the event stream declares an `itemSchema` (OpenAPI 3.2), the operation also gets an overload with the same name
that returns a cold `Flow` of typed events:

```yaml
text/event-stream:
  itemSchema:
    oneOf:
      - properties:
          event: { const: created }
          data:
            contentMediaType: application/json
            contentSchema: { $ref: "#/components/schemas/Notification" }
      - properties:
          event: { const: ping }
          data: { type: string }
```

```kotlin
client.streamNotifications().collect { event ->
    when (event) {
        is NotificationsClient.StreamNotificationsEvent.Created -> println(event.data.message)
        is NotificationsClient.StreamNotificationsEvent.Ping -> Unit
        is NotificationsClient.StreamNotificationsEvent.Unknown -> println("${event.event}: ${event.data}")
    }
}
```

- Each `oneOf` (or `anyOf`) variant is a kind of event, recognized by the `const` (or single-value `enum`) of its `event`
  property. It becomes a class nested in the sealed interface `<Operation>Event`, with `data`, `event`, `id` and
  `retry`. The properties of the item schema apply to every variant.
- A variant without event name receives the events that no other variant matches (class `Default`); without such a
  variant, they are `Unknown` events, whose `data` is the raw text. A variant named `message` also receives the events
  without `event` field.
- An item schema without `oneOf` gives a single data class `<Operation>Event`.
- `data` is decoded as JSON when its `contentMediaType` is JSON (`application/json`, `application/*+json` or undeclared)
  with a `contentSchema`, or when its schema is not a string (an object, an array, a `$ref`...). Otherwise it is a
  `String`. An inline object becomes a nested `<Operation><Event>Data` class.
- The request is sent when the flow is collected, and closed when the collection stops. Errors are thrown by the
  collection: a response that is not a 2xx event stream (`SSEClientException`, which holds the response), an event whose
  data cannot be decoded. They are not passed to `exceptionLogger`.

### Inline response schemas

A JSON/YAML response whose schema is an inline object with `properties` (instead of a `$ref`) is generated as a data
class nested in the client interface, named `<Operation>ResponseBody` (e.g. `PlanResponseBody`). When several responses
of the same operation are inline objects, the status code is part of the name (`StopsResponse200Body`,
`StopsResponse404Body`). A free-form `type: object` without `properties` is still typed `JsonElement`.

### Inline objects in arrays and maps

An inline object with `properties` in the `items` of an array, or in the `additionalProperties` of a map, is generated as a
class too:

| Declared in | Name of the class |
|---|---|
| a property of a model | the name of the property, nested in the model (`lines` of `Report` → `List<Report.Lines>`) |
| a response body | `<Operation>ResponseItem`, or `<Operation>Response<status>Item`, nested in the client interface |
| a request body | `<Operation>RequestItem`, nested in the client interface |
| a component schema (`RowList: { type: array, items: { … } }`) | the name of the schema (`List<RowList>`) |

In a form field, it is a `JsonElement`.

### Objects with `properties` and `additionalProperties`

When a schema with `properties` also declares `additionalProperties` (`true` or a schema), its class has a map of the undeclared
properties, as its last parameter:

```kotlin
public data class Permissions(
    public val checks: String? = null,
    public val issues: String? = null,
    public val additionalProperties: Map<String, String> = emptyMap(),
)
```

- In the JSON, these properties are at the same level as the declared ones, which are sent when a name is in both.
- The values have the declared type, or are `JsonElement` with `additionalProperties: true`, or when the schemas of an `allOf`
  declare different ones.
- A schema that does not declare `additionalProperties` has no map: its undeclared properties are ignored. The `deprecated`
  properties are not in the map either.
- The map is named `additionalProperties2` when the schema declares a property named `additionalProperties`.
- The interface generated for a schema only used in `allOf` does not have the map: only its classes do.
- When only the variants of a `oneOf` or `anyOf` next to `properties` declare `additionalProperties`, the class has the map too. Its
  values are `JsonElement`, unless all the variants declare the same type and no other property.
- A parameter with such a schema has a class too. In a form field, this object is a `JsonElement`, like the other inline objects.
- The undeclared fields of a form cannot be sent: the generator logs a warning.

### Status code ranges and `default` responses

Besides explicit status codes (`404`), a response can be declared for a range (`4XX`, `5XX`, …) or as `default`.
The generated `when` follows the precedence of the OpenAPI specification: explicit codes first, then ranges, then
`default`:

```kotlin
return when (response.status.value) {
    200 -> GetPetResponseSuccess(response.body<Pet>(), response.headers)
    404 -> GetPetResponseFailure404(response.body<NotFound>(), response.headers)
    in 400..499 -> GetPetResponseFailureDefault(response.body<Error>(), response.headers) // 4XX and default share Error
    in 500..599 -> GetPetResponseFailure(response.body<ServerError>(), response.headers)
    in 200..299 -> GetPetResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response)) // undeclared 2xx
    in 300..399 -> GetPetResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response)) // undeclared 3xx
    else -> GetPetResponseFailureDefault(response.body<Error>(), response.headers) // default
}
```

- `2XX` is a success, the other ranges are failures.
- `default` is a failure that covers every status code not declared, except the `2xx` and `3xx` ones: an undeclared
  `2xx` code (e.g. a `204` when only `200` is declared) or `3xx` code (e.g. a `304` without body) is not decoded with the
  error schema and gives `*ResponseUnknownFailure` with its status code, unless the operation declares a `2XX` / `3XX` range.
- Any other undeclared code is decoded with the `default` schema. When its body does not match (e.g. an HTML page returned
  by a proxy with a `502`), the result is `*ResponseUnknownFailure`, see [Unknown failures](#unknown-failures).
- When the operation declares no other success response, `default` is its success response, for the `2xx` codes only:
  the other codes stay `*ResponseUnknownFailure`.
- When the operation has several success or failure classes, all of them but the last are named after their status:
  `GetPetResponseFailure404`, `GetPetResponseFailure4XX`, or `*ResponseFailureDefault` for the class of the `default`
  response, which also covers every undeclared code. Inline bodies are named after their status too
  (`UpdatePetResponse4XXBody`).
- The `content` declared for a `204`, `205` or `304` response is ignored: HTTP does not allow a body with these codes.
- A response key that is neither a status code between `100` and `599`, nor a range from `1XX` to `5XX`, nor `default`
  is ignored with a warning.
- An operation without `responses` (OpenAPI 3.1) has a success response without body, for the `2xx` codes.

### Unknown failures

The operations do not throw: a response that the spec does not declare, or a failure of the call, gives the
`*ResponseUnknownFailure` class of the operation.

| | `statusCode` | `headers` | `rawBody` | `cause` |
|---|---|---|---|---|
| Status not declared by the spec | the status | the headers | the body as text | `null` |
| Body that cannot be read (e.g. invalid JSON) | the status | the headers | the body as text | the exception |
| No response (network error, timeout) | `null` | empty | `null` | the exception |

```kotlin
when (val response = client.getPet(id = "42")) {
    is GetPetResponseUnknownFailure -> {
        val status = response.statusCode
        if (status == null) retryLater(response.cause) else error("HTTP $status: ${response.rawBody}")
    }
    // …
}
```

- The `cause` is also passed to `exceptionLogger`. A `CancellationException` is always rethrown.
- `rawBody` is `null` when the body is empty or cannot be read as text.
- In the `Streaming` variants, `rawBody` holds at most the first 1,048,576 bytes of the body of a status not declared by the
  spec, and is `null` for a body that cannot be read.
- Like `headers`, `cause` is `@Transient`.

### Response headers

Every generated response class, including the `*ResponseUnknownFailure` fallback, exposes the raw Ktor
`headers: Headers` of the HTTP response. The property is declared on the sealed base class, so it is available
without a cast:

```kotlin
val response = client.getAccountFollowers(id = "42")
val rateLimitRemaining = response.headers["X-RateLimit-Remaining"]
```

When the spec declares `responses.<code>.headers` (inline or `$ref: #/components/headers/...`), the response class
also gets one typed, nullable property per header. The property returns `null` when the header is missing or
cannot be parsed:

```kotlin
when (val response = client.getAccountFollowers(id = "42")) {
    is GetAccountFollowersResponseSuccess -> {
        val next = response.link              // String?  ("Link" header)
        val remaining = response.xRateLimitRemaining // Int?  ("X-RateLimit-Remaining" header)
    }
    else -> Unit
}
```

| Header schema | Property type |
|---|---|
| `integer` (`int64`) | `Long?` |
| `integer` (other formats) | `Int?` |
| `number` | `Double?` |
| `boolean` | `Boolean?` |
| anything else (`string`, `date-time`, enums, arrays, …) | `String?` (raw value) |

The `Content-Type` response header is ignored, as the OpenAPI specification requires. A header whose property name would clash
with `body`, `headers` or `statusCode` gets a `Header` suffix (e.g. `bodyHeader`).
When several status codes share one response class, the class exposes the union of their headers.
`headers` is `@Transient`, so it is not part of the kotlinx.serialization form of the response classes.

### Common response interfaces

The response types of every operation implement the interfaces generated in `OperationResponse.kt`, next to
`ClientConfiguration` (in the shared subproject in split-by-client mode):

| Interface | Implemented by | Members |
|---|---|---|
| `OperationResponse<T>` | the sealed response class of each operation | `headers` |
| `OperationResponseSuccess<T>` | the successful responses (2xx) | `body: T` |
| `OperationResponseFailure<E>` | the failure responses declared by the spec | `body: E` |
| `OperationResponseUnknownFailure` | `*ResponseUnknownFailure` | `statusCode`, `rawBody`, `cause` |

`T` is the body type of the successful responses of the operation: `Unit` when they have no body, `Any?` when they
have different body types, `Nothing` when the operation has no successful response. The `body` of a response without
body is `Unit`.

They let you handle the responses of all the operations with a single function:

```kotlin
fun <T> OperationResponse<T>.bodyOrThrow(): T =
    when (this) {
        is OperationResponseSuccess<T> -> body
        is OperationResponseFailure<*> -> throw ApiException("API error: $body")
        is OperationResponseUnknownFailure -> throw ApiException("HTTP status $statusCode", cause)
    }

val user: User = client.getUser(id = "42").bodyOrThrow()
```

The interfaces are `sealed` when the clients are generated in the same module and package as `ClientConfiguration`
(the default), so this `when` is exhaustive. A sealed type requires its implementations in its module and package:
in split-by-client mode, or when `clientPackage` differs from the package of `ClientConfiguration`, the interfaces are
not sealed and the `when` needs an `else` branch.

### `oneOf`

A `oneOf` of at least two schemas is a sealed interface, implemented by the classes of its schemas. A schema that is not an
object, such as an array, a string or an enum, is wrapped in a class nested in this interface:

```kotlin
when (val content = response.body) {
    is ContentFile -> println(content.name)
    is GetContentResponse.ContentDirectory -> content.value.forEach { println(it) }
}
```

The class is selected from the `discriminator` when there is one, else (or when several classes have the same value, or when the JSON
does not have this optional property) from the required properties. When several schemas declare
the same property with different types, the type of its value (or of its first item, for an array) is also used.

The inline string enums of a `oneOf` are merged in a single enum, often described value by value:

```kotlin
// "Level": { "oneOf": [{ "const": "low", "description": … }, { "const": "high", "description": … }] }
enum class Level { LOW, HIGH }
```

When several schemas are still strings, the class is selected from the values of their enum. Any other string is read as the schema without
enum, else as the first one. With an integer and a number, `1` is read as the integer and `1.5` as the number.

The `oneOf` of a property, of the items of an array or of the values of a map is named after its position, unless a component schema
is a `oneOf` with the same references:

```kotlin
// "Issue": { "properties": { "title": { "oneOf": [{ "type": "string" }, { "type": "integer" }] } } }
Issue(title = IssueTitle.StringValue("bug"))
```

Its `default` is ignored, as for an object or an array.

A schema declared inline in the `oneOf` (without `$ref`) gets a name: the one of the
operation, of the component or of the property, followed by its `title`, else by the only value of one of its required properties, else by a
required property that the other ones do not have, else by its type. For example, a request `addLabels` that accepts an object
with a required `labels`, or an array:

```kotlin
client.addLabels(AddLabelsRequestLabels(labels = listOf("bug")))
client.addLabels(AddLabelsRequest.ArrayValue(listOf("bug")))
```

When an object declares `properties` next to a `oneOf` or an `anyOf`, or contains it in its `allOf`, a class with the properties of all the
variants is generated. They are nullable, unless all the variants require them. A property that the variants declare with different
types is a `JsonElement`:

```kotlin
// "SearchResult": { "allOf": [{ "oneOf": [{ "properties": { "page": … } }, { "properties": { "limit": … } }] }, { "properties": { "query": … } }] }
SearchResult(query = "ktor", page = 1)
```

A `oneOf` of several `$ref` next to `properties` is a sealed interface, whose classes all have these properties. When a schema is also
used outside of this `oneOf`, where it does not have them, the `oneOf` has its own class:

```kotlin
// "Payment": { "properties": { "amount": … }, "oneOf": [{ "$ref": "#/components/schemas/Card" }, { "$ref": "#/components/schemas/Iban" }] }
// "Wallet": { "properties": { "card": { "$ref": "#/components/schemas/Card" } } }
val payment: Payment = PaymentCard(number = "1234", amount = 10)
val wallet = Wallet(card = Card(number = "1234"))
```

A `oneOf` or an `anyOf` with a single schema and `null` is a nullable type: `anyOf: [{ type: string }, { type: "null" }]` gives
`String?`. So does `{ nullable: true, enum: [null] }`, the null of OpenAPI 3.0, even as a `$ref`.

In the other cases, the type stays `JsonElement` for:
- the `oneOf` of a parameter or of a form field;
- a `oneOf` with a schema that does not declare its content;
- the `oneOf` of a property, of items or of map values, when nothing tells two of its schemas apart: a string and a string enum, an
  integer and a number, or two objects with the same properties;
- a `oneOf` in a body or a component schema with an inline schema that is `null`, or contains another `oneOf` or `anyOf`;
- an `anyOf` with several schemas other than `null` (see below), and objects that do not declare their properties.

#### `anyOf` with several schemas

A value can match several schemas of an `anyOf`, so its type is `JsonElement` by default, which keeps all its data. With
`anyOfMode = AnyOfMode.SEALED`, it is a sealed interface, like a `oneOf`:

```kotlin
import org.litote.openapi.ktor.client.generator.AnyOfMode

apiClientGenerator {
    generators {
        create("stripe") { anyOfMode = AnyOfMode.SEALED }
    }
}
```

```kotlin
// "customer": { "anyOf": [{ "type": "string" }, { "$ref": "#/components/schemas/customer" }] }
when (val customer = charge.customer) {
    is ChargeCustomer.StringValue -> customer.value
    is Customer -> customer.id
}
```

It applies to the component schemas, the properties, the items of the arrays, the values of the maps and the bodies. When an
object matches several schemas, the class that declares the most of its properties is selected: **the properties that only the
other schemas declare are lost**. The type stays `JsonElement`:
- when nothing tells two schemas apart;
- when a schema does not declare its content;
- in the parameters, the forms and the server-sent events.

### Optional request bodies

A request body declared with `required: false` becomes a nullable parameter with a `null` default
(`request: AccountFilter? = null`, or `form: UploadForm? = null` for forms), and no body is sent when it is `null`.
OpenAPI considers a request body without `required` as optional, but most specs omit it for mandatory bodies: such a
body stays a mandatory parameter.

### Required properties with a default value

A `required` property that is nullable, or that declares a `default`, has a default value in the constructor. It is always sent,
even with this value: `{ "owner": null }`. The other properties are not sent when they have their default value, except the ones that
identify their class: a constant (`const`, or an `enum` with one value) and the `discriminator` of a `oneOf`. `WebSearchTool()` is sent as
`{ "type": "web_search" }`.

### Optional properties set to `null`

An optional property that accepts `null` has a `null` default, and is not sent with this value. By default, the generated code cannot tell a
property that is absent from one that is explicitly `null`. With `explicitNull = true`, it has the generated type `Optional`:

```kotlin
apiClientGenerator {
    generators {
        create("petstore") { explicitNull = true }
    }
}
```

| JSON | Usual meaning in a `PATCH` | By default | With `explicitNull = true` |
|---|---|---|---|
| `{ "description": "b" }` | replace the description | `Update(description = "b")` | `Update(description = Optional.Value("b"))` |
| `{ }` | keep the description | `Update()` | `Update()` |
| `{ "description": null }` | erase the description | not supported | `Update(description = Optional.Value(null))` |

`Optional` is generated next to `ClientConfiguration`. Read it with `valueOrNull`, or with a `when` on `Optional.Absent` and `Optional.Value`.

It is only used when it is useful:
- in the classes that the body of a request can contain. A class used in requests and responses has the same properties in both;
- for the optional properties whose schema accepts `null`. The `null` of a `required` property, or of an optional one with a `default` other than
  `null`, is always sent. A `JsonElement?` property does not change either: set it to `JsonNull`.

When several classes inherit a property with an `allOf` and one of them makes it `required`, or refuses `null`, this property keeps its usual
type in all of them, with a warning.

In [split mode](PROJECT_GENERATION.md#multi-subproject-generation--psplitbyclienttrue), use the same value in all the subprojects, with
`generatorConfigExtra = "explicitNull = true"`.

Without this option, call the HTTP client of the configuration with a `JsonObject` to send an explicit `null`:

```kotlin
configuration.client.patch("items/$id") {
    contentType(ContentType.Application.Json)
    setBody(buildJsonObject { put("description", JsonNull) })
    configuration.authenticate(this) // only generated when the specification has a security scheme
}
```

Do not set `encodeDefaults = true` in `ClientConfiguration.json` for this: every property that is not set would be sent as `null`, and the
server could erase them all.

### `readOnly` and `writeOnly` properties

A `readOnly` property is sent only in responses, a `writeOnly` property only in requests. Both are generated as
nullable properties with a `null` default, even when they are `required`, so that a request can be built without an
`id` that the server assigns:

```kotlin
client.createAccount(Account(name = "alice", password = "secret")) // id = null, not serialized
```

kotlinx.serialization does not encode a property equal to its default (`encodeDefaults = false`), so these `null`
values are not sent. A `writeOnly` property is not used to select the subtype of a `oneOf` response.

### Deprecated elements

The elements marked `deprecated: true` in the spec are bound to disappear, so they are not generated: the compiler then tells
which code still uses them.

| Deprecated element | Generated |
|---|---|
| Operation | no, even when `allowedPaths` contains its path; a client without any other operation is not generated either |
| Optional parameter | no |
| Required parameter | yes, since the server would reject the request without it |
| Property of a schema | no, even when it is `required`: its value is ignored in the responses, and it cannot be sent |

A schema marked `deprecated` in the components is generated as long as something uses it. There is no option to generate the
deprecated elements: to keep one for a while, remove its `deprecated` keyword from your copy of the spec.

### Names

The names of the specification are converted to Kotlin names. Their letters are kept, whatever the alphabet (`prénom`, `日本`), and
the other characters are removed (`per-page` → `perPage`). A name that the generated code could not use is changed:

| Name | In the generated code |
|---|---|
| Tags with the same client name (`user`, `User`, `user-controller`) | a single client with all their operations |
| Tag `default`, next to operations without tag | `Default2Client`, since `DefaultClient` is the implementation of `Client` |
| Several operations with the same name (`get-pet`, `getPet`), `toString`, `hashCode` | the method and the path, like without `operationId`: `getPetsWithId` |
| Parameter with a name that the function uses (`configuration`, `response`, `request` next to a body, …) | `configurationParameter` |
| Response headers with the same name (`X-A`, `x_a`) | `xA`, `xA_2` |
| Event `unknown` or `default` of a server-sent event stream | `UnknownEvent`, `DefaultEvent` |
| Schema `Companion` | `CompanionModel` |

### References

The references to the components, and to any other element of the document (`#/components/schemas/Pet/properties/owner`,
`#/paths/~1pets/get/responses/200`, `#/$defs/Owner` in a schema that has its own `$defs`), are supported. The schema of such a
reference becomes a class named after its path (`PetOwner`).

The references to other files are not. When a generated operation uses one of them, or a reference that does not exist, the
generation fails with the list of these references. Bundle the files of the specification in a single one first, for example with
`redocly bundle`.

### `allOf` in a property, a parameter or a body

An `allOf` with a single reference has the type of this reference. It is the usual way to describe a reference with OpenAPI 3.0:

```json
"owner": { "allOf": [{ "$ref": "#/components/schemas/User" }], "description": "The owner.", "nullable": true }
```

```kotlin
val owner: User? = null
```

An `allOf` that merges several objects has its own class when it is a component schema. In a property or a body, it is a `JsonElement`: declare it in
`#/components/schemas` to have a class.

### Schemas with too many properties

The JVM does not accept a constructor with more than 255 parameters. A schema with more properties than that (about 245, and half as
many when they are required numbers) is a `JsonElement`, with a warning, and so is a `oneOf` that contains it.

### Parameter serialization

Query, header, path and cookie parameters follow the OpenAPI `style` and `explode` keywords. When they are not
declared, the OpenAPI defaults apply: `form` + `explode: true` for query and cookie parameters, `simple` for path
and header parameters.

| Location | Style | Array `[a, b]` | Object `{x: 1, y: 2}` |
|---|---|---|---|
| query | `form`, `explode: true` (default) | `?id=a&id=b` | `?x=1&y=2` |
| query | `form`, `explode: false` | `?id=a,b` | `?id=x,1,y,2` |
| query | `spaceDelimited` / `pipeDelimited` | `?id=a%20b` / `?id=a\|b` | `?id=x%201%20y%202` / `?id=x\|1\|y\|2` |
| query | `deepObject` | `?id[]=a&id[]=b` | `?id[x]=1&id[y]=2` |
| header | `simple` | `a,b` | `x,1,y,2` (`x=1,y=2` with `explode: true`) |
| cookie | `form` | `id=a,b` | `id=x,1,y,2` |
| path | `simple` | `a,b` | `x,1,y,2` (`x=1,y=2` with `explode: true`) |

Enum values (inline or `$ref`) are sent with their OpenAPI value (`serialName()`), not the Kotlin constant name.
An inline object parameter is typed with a nested class of the client (e.g. `filter: Filter?`).

Objects are flattened at runtime from their JSON form (`ClientConfiguration.json`), so `@SerialName` and enum values
are respected. `null` properties are skipped, and nested objects in `deepObject` become `id[x][z]=…`.
OpenAPI does not define the arrays of a `deepObject`. The generated clients use the names that most servers understand:
`id[x][]=…` for the simple items, and `id[x][0][z]=…` for the objects.
Only the maps and the objects with declared `properties` are flattened; a free-form object (`type: object` without
properties) is sent as JSON.

A parameter that accepts several types (`oneOf` / `anyOf`) is a `JsonElement`, sent like a parameter of the type of its value:
`JsonPrimitive("ci.yml")` gives `ci.yml`, without quotes, and a `JsonArray` follows the rules of the arrays.

A parameter declared with a JSON `content` instead of a `schema` has the type of the schema of this content, and is sent as JSON text,
whatever its type and its location: `?filter={"name":"a"}`, `?names=["a","b"]`. A parameter with another media type is a `String`.

An object declared as the whole query string (`in: querystring`, OpenAPI 3.2) with the `application/x-www-form-urlencoded` media type
is sent like an exploded query parameter. With another media type, the parameter is ignored with a warning.

When several parameters of an operation have the same Kotlin name (`id` in the path and in the query, or `user_id` and `userId`),
the first one keeps it and the location is added to the name of the next ones: `id`, `idQuery`.

Unsupported combinations (`matrix` and `label` styles, `deepObject` on a scalar, a delimited style outside query, …)
log a warning at generation time and fall back to the default style of the parameter location. Exploded cookie
arrays and objects are sent unexploded.

### Form fields

| Value | `multipart/form-data` | `application/x-www-form-urlencoded` |
|---|---|---|
| Simple value | text | text |
| Array | one part per item | one field per item |
| File, array of files (`format: binary`) | file part(s), with a `filename` | not supported |
| Object, map | JSON part (`Content-Type: application/json`) | JSON text |

In a URL-encoded form, the `style` and `explode` keywords of the `encoding` of a field replace these defaults, with the same
results as for a query parameter. For example, `style: deepObject` sends `address[city]=…`.

## Gradle task configuration properties

### Root properties

| Property         | Description                                                             | Default value | Allowed values    |
|------------------|-------------------------------------------------------------------------|---------------|-------------------|
| `generators`     | One or more generator configurations                                    | `{}`          | Any configuration |
| `skip`           | Skip all client generation                                              | `false`       | Boolean           |
| `initSubproject` | Options for the `initApiClientSubproject` project generation task       | see [PROJECT_GENERATION.md](PROJECT_GENERATION.md) | |

### Generator properties

| Property           | Description                                                                          | Default value                           | Allowed values                                                          |
|--------------------|--------------------------------------------------------------------------------------|------------------------------------------|-------------------------------------------------------------------------|
| `openApiFile`      | OpenAPI v3 source file                                                               | `file("src/main/openapi/${name}.json")` | Any existing OpenAPI file                                               |
| `outputDirectory`  | Target directory for generated sources (`src/main/kotlin` is appended automatically) | `file("build/api-${name}")`             | Any directory                                                           |
| `basePackage`      | Base package for all generated classes                                               | `org.example`                           | Any valid package name                                                  |
| `allowedPaths`     | Restrict generation to a subset of OpenAPI paths                                     | empty (all paths generated)             | Any subset of paths defined in the spec                                 |
| `modulesIds`       | Built-in module IDs to enable (loaded from classpath via SPI)                        | empty                                   | Any module defined via SPI (see [Modules](#modules)) |
| `customModules`    | Custom module instances defined inline in the build script                           | empty                                   | Any `ApiGeneratorModule` implementation (see [Custom module at runtime](#custom-module-at-runtime))            |
| `skip`             | Skip this generator                                                                  | `false`                                 | Boolean                                                                 |
| `splitByClient`    | Enable split-by-client mode — see [PROJECT_GENERATION.md](PROJECT_GENERATION.md#multi-subproject-generation--psplitbyclienttrue) | `false`                                 | Boolean                                                                 |
| `userAgent`        | Default `User-Agent` header sent by the generated clients (default value of the `userAgent` parameter of `ClientConfiguration`, see [User-Agent](#user-agent)) | not set (Ktor default `ktor-client`) | Any string, e.g. `"MyApp/1.0 (+https://example.com)"` |
| `engine`           | Default Ktor engine of `ClientConfiguration`: fully qualified name of an `HttpClientEngineFactory`, or `"platform"` to let Ktor select the engine of each platform (see [HTTP engine](#http-engine)) | `"io.ktor.client.engine.cio.CIO"` | e.g. `"io.ktor.client.engine.okhttp.OkHttp"`, `"platform"` |
| `anyOfMode`        | Type of an `anyOf` with several schemas — see [`anyOf` with several schemas](#anyof-with-several-schemas) | `AnyOfMode.JSON` (`JsonElement`) | `AnyOfMode.JSON`, `SEALED` |
| `explicitNull`     | Send an explicit `null` for the optional properties of the requests — see [Optional properties set to `null`](#optional-properties-set-to-null) | `false` | Boolean |
| `targetClientName` | In split mode: name of the client to generate (`null` = shared subproject) — see [PROJECT_GENERATION.md](PROJECT_GENERATION.md#multi-subproject-generation--psplitbyclienttrue) | `null`                                  | Any tag-derived client name from the spec                               |
| `sharedBasePackage` | In split mode: base package of the shared subproject, where `ClientConfiguration` and the shared models are generated | `null` (`basePackage`) | Any valid package name |
| `splitGranularity` | In split mode: how operations are grouped into clients — see [PROJECT_GENERATION.md](PROJECT_GENERATION.md#split-granularity) | `SplitGranularity.BY_TAG` | `SplitGranularity.BY_TAG`, `BY_TAG_AND_PATH`, `BY_TAG_AND_OPERATION` |
| `sharedModelGranularity` | In split mode: how shared models are grouped into subprojects — see [PROJECT_GENERATION.md](PROJECT_GENERATION.md#shared-model-granularity) | `SharedModelGranularity.SHARED_ALL` | `SharedModelGranularity.SHARED_ALL`, `SHARED_PER_GROUP` |
| `targetSharedGroup` | With `SHARED_PER_GROUP` and no `targetClientName`: the client group whose shared models are generated, as a sorted comma-separated list | `null` | e.g. `"OrderClient,UserClient"` |
| `additionalSharedGroupPackages` | With `SHARED_PER_GROUP`, in a client subproject: base package of each shared group subproject it depends on | empty | e.g. `mapOf("OrderClient,UserClient" to "org.example.sharedOrderUser")` |

`SplitGranularity`, `SharedModelGranularity` and `AnyOfMode` are enums to import in the build script:

```kotlin
import org.litote.openapi.ktor.client.generator.SharedModelGranularity
import org.litote.openapi.ktor.client.generator.SplitGranularity

apiClientGenerator {
    generators {
        create("petstore") {
            splitByClient = true
            splitGranularity = SplitGranularity.BY_TAG_AND_PATH
            sharedModelGranularity = SharedModelGranularity.SHARED_PER_GROUP
        }
    }
}
```

They were strings up to 0.11: replace `splitGranularity.set("BY_TAG_AND_PATH")` with
`splitGranularity.set(SplitGranularity.BY_TAG_AND_PATH)`, including in the build scripts generated by `initApiClientSubproject`.

The files that are no longer generated (e.g. after a schema is removed from the specification) are deleted from
`outputDirectory`. The other files are kept: the plugin only deletes the ones listed in `.generated-files-<task name>.txt`, which it
writes in this directory. Commit this file if you commit the generated code. Files generated before this list existed must
be deleted once by hand (e.g. with `./gradlew clean`).

### Modules

Modules extend the code generator with additional behaviour. They are activated by adding their ID to `modulesIds` in the generator configuration:

```kotlin
apiClientGenerator {
    generators {
        create("openapi") {
            openApiFile = file("src/main/openapi/openapi.json")
            basePackage = "com.example.api"
            modulesIds.add("UnknownEnumValueModule")
            modulesIds.add("LoggingKotlinModule")
        }
    }
}
```

The generation fails when an ID is unknown: the error lists the available modules.

#### Built-in modules

| Module ID | Effect |
|---|---|
| `UnknownEnumValueModule` | Adds an `UNKNOWN_` fallback constant to every generated enum and enables `coerceInputValues = true` in the Json configuration, so unknown server values never cause a deserialization error |
| `LoggingSl4jModule` | Configures the `ClientConfiguration` exception logger to use SLF4J (`LoggerFactory.getLogger(…).error(…)`). **JVM-only** — do not use in KMP projects targeting non-JVM platforms |
| `LoggingKotlinModule` | Configures the `ClientConfiguration` exception logger to use kotlin-logging / oshai (`KotlinLogging.logger(…).error(…)`) |
| `KotlinTimeInstantModule` | Maps `type: string, format: date-time` to `kotlin.time.Instant` (stdlib, no extra dependency) |
| `KotlinxDateTimeLocalDateModule` | Maps `type: string, format: date` to `kotlinx.datetime.LocalDate`. **Requires** `org.jetbrains.kotlinx:kotlinx-datetime` in the project compiling the generated code |
| `KotlinUuidModule` | Maps `type: string, format: uuid` to `kotlin.uuid.Uuid` (stdlib, no extra dependency) |

#### Rich types for string formats

By default every `type: string` schema is generated as `String`, whatever its `format`. The three format modules above
are opt-in and independent: enable only the ones you need.

```kotlin
apiClientGenerator {
    generators {
        create("openapi") {
            openApiFile = file("src/main/openapi/openapi.json")
            modulesIds.addAll("KotlinTimeInstantModule", "KotlinxDateTimeLocalDateModule", "KotlinUuidModule")
        }
    }
}

dependencies {
    // only needed for KotlinxDateTimeLocalDateModule
    implementation("org.jetbrains.kotlinx:kotlinx-datetime:<version>")
}
```

The mapping applies everywhere the type is used: model properties, request/response bodies, path, query, header and
form parameters (converted with `toString()`, which produces the ISO-8601 / canonical form), and default values
(rendered as `Instant.parse("…")`, `LocalDate.parse("…")`, `Uuid.parse("…")`). Serialization relies on the serializers
built into kotlinx-serialization (`Instant`, `Uuid`) and kotlinx-datetime (`LocalDate`). `kotlin.uuid.Uuid` is
stable since Kotlin 2.4, the minimum version of the plugin.

`KotlinTimeInstantModule` truncates the `Instant` values it sends (parameters, form fields and JSON bodies) to the
millisecond by default, e.g. `2026-10-09T15:23:39.886Z`: some servers misread the nanosecond precision of
`Instant.toString()`. Received values are parsed whatever their precision. To choose another precision
(`SECONDS`, `MILLISECONDS`, `MICROSECONDS`, or `NANOSECONDS` for plain `Instant.toString()`), declare the module
in `customModules` instead of `modulesIds`:

```kotlin
import org.litote.openapi.ktor.client.generator.module.kotlintimeinstant.InstantPrecision
import org.litote.openapi.ktor.client.generator.module.kotlintimeinstant.KotlinTimeInstantModule

apiClientGenerator {
    generators {
        create("openapi") {
            openApiFile = file("src/main/openapi/openapi.json")
            customModules.add(KotlinTimeInstantModule(InstantPrecision.SECONDS))
        }
    }
}
```

In JSON bodies, the truncation relies on a `DateTimeFormatSerializer` generated next to `ClientConfiguration` and
applied to the model properties (`createdAt: @Serializable(with = DateTimeFormatSerializer::class) Instant`).

With `initApiClientSubproject`, add the kotlinx-datetime dependency through
`initSubproject { additionalDependencies.add("org.jetbrains.kotlinx:kotlinx-datetime:<version>") }`.

To map other formats (e.g. `uri`), implement the `processTypeMapping` hook in a custom module:

```kotlin
override fun processTypeMapping(config: ApiTypeMappingConfig) {
    config.stringFormatTypes["uri"] = StringFormatType("com.example.Uri", parseFunction = "parse")
}
```

`StringFormatType.formatSuffix` (default `.toString()`) is the Kotlin expression suffix appended to a value
to format it as a path, query, header, cookie or form parameter. When it is not `.toString()`, a
`<Format>FormatSerializer` (e.g. `UriFormatSerializer`) using it is generated next to `ClientConfiguration` and
applied to the model properties, so JSON bodies use the same format.

#### Custom module at runtime

You can define a module inline in your `build.gradle.kts` without publishing a separate artifact. Implement `ApiGeneratorModule` and pass it via `customModules`:

```kotlin
import org.litote.openapi.ktor.client.generator.ApiGeneratorModule
import org.litote.openapi.ktor.client.generator.domain.ClientSpec
import org.litote.openapi.ktor.client.generator.domain.GeneratedFileSpec

val copyrightModule = object : ApiGeneratorModule {
    // Prepend a copyright header to every generated file
    override fun transformFile(file: GeneratedFileSpec): GeneratedFileSpec =
        file.copy(content = "// Copyright 2026 Acme Corp — do not edit\n" + file.content)

    // Keep only GET operations in every client
    override fun transformClientSpec(spec: ClientSpec): ClientSpec =
        spec.copy(operations = spec.operations.filter { it.method == "get" })
}

apiClientGenerator {
    generators {
        create("openapi") {
            openApiFile = file("src/main/openapi/openapi.json")
            basePackage = "com.example.api"
            customModules.add(copyrightModule)
        }
    }
}
```

**Build speed — `cacheKey`:** Gradle cannot compare module instances. By default, the code is generated by each build when there
is a custom module (Kotlin is only compiled again when the generated code changes). To let Gradle skip the generation, or use
the build cache, give a key that contains all the options of the module (an empty string when it has none):

```kotlin
class HeaderModule(private val header: String) : ApiGeneratorModule {
    override val cacheKey: String get() = header

    override fun transformFile(file: GeneratedFileSpec): GeneratedFileSpec =
        file.copy(content = "// $header\n" + file.content)
}
```

The code of the module does not have to be in the key: Gradle detects its changes, like the ones of the code next to it
(build script, `buildSrc` or library). The code is generated by each build as soon as one of the custom modules has no key.
The modules provided with the plugin are always cached.

**Configuration cache compatibility:** a module that uses a variable or a function of the build script is not compatible with the Gradle configuration cache (`cannot serialize Gradle script object references`). Three alternatives:

- **`buildSrc` or a convention plugin** — define the module as a named class there; Gradle can serialize it and the task stays configuration cache compatible:

```kotlin
// buildSrc/src/main/kotlin/CopyrightModule.kt
import org.litote.openapi.ktor.client.generator.ApiGeneratorModule
import org.litote.openapi.ktor.client.generator.domain.GeneratedFileSpec

class CopyrightModule : ApiGeneratorModule {
    override fun transformFile(file: GeneratedFileSpec): GeneratedFileSpec =
        file.copy(content = "// Copyright 2026 Acme Corp\n" + file.content)
}
```

```kotlin
// build.gradle.kts
customModules.add(CopyrightModule())
```

- **SPI via `modulesIds`** — package the module as a library with a `META-INF/services/org.litote.openapi.ktor.client.generator.ApiGeneratorModule` entry, add it to the buildscript classpath, and reference it by ID. The built-in modules (`UnknownEnumValueModule`, `LoggingSl4jModule`, `LoggingKotlinModule`, ...) follow exactly this pattern and can serve as implementation examples.

- **Disable the configuration cache** — if neither approach suits your project, set `org.gradle.configuration-cache=false` in `gradle.properties` (this is the default value).

#### What modules can do

A module can implement any combination of the following hooks — all are no-ops by default:

| Hook | Called when | Can do |
|---|---|---|
| `processConfiguration(ApiConfigurationGeneratorConfig)` | Before `ClientConfiguration` is rendered | Set custom Json properties (`coerceInputValues`, etc.), override the exception-logging lambda, add `String?` constructor parameters, add statements to the default `httpClientAuthorization` lambda (`httpClientAuthorizationStatements`) |
| `processClient(ApiClientGeneratorConfig)` | Before any client class is rendered | Configure client-level rendering options (reserved for future use) |
| `processModel(ApiModelGeneratorConfig)` | Before any model class is rendered | Set a fallback enum constant (`defaultEnumValue`) |
| `processTypeMapping(ApiTypeMappingConfig)` | Once, before models, clients and `ClientConfiguration` are rendered | Map an OpenAPI `string` format to a Kotlin type (`stringFormatTypes["uuid"] = StringFormatType("kotlin.uuid.Uuid")`) |
| `transformClientSpec(ClientSpec): ClientSpec` | For each client, before KotlinPoet rendering | Add, remove or rewrite operations; rename the client; change parameters or response types |
| `transformModelSpec(ModelSpec): ModelSpec` | For each model, before KotlinPoet rendering | Add, remove or rewrite properties; change the model kind (data class, enum, sealed…) |
| `transformFile(GeneratedFileSpec): GeneratedFileSpec` | After KotlinPoet rendering, before writing to disk | Add a file header, rewrite imports, inject code at the text level |

To configure the HTTP client, add statements to `httpClientAuthorizationStatements` rather than replacing
`httpClientAuthorizationDefaultValue`: the statements of all the modules are kept, in order, while
`httpClientAuthorizationDefaultValue` only keeps the value of the last module that sets it (it is applied before
the statements).

```kotlin
override fun processConfiguration(generator: ApiConfigurationGeneratorConfig) {
    generator.additionalStringParameters.add("tenantId")
    generator.httpClientAuthorizationStatements.add("""tenantId?.let { id -> defaultRequest { header("X-Tenant", id) } }""")
    generator.additionalImports.add("io.ktor.client.request" to "header")
}
```

Hooks are applied in the order the modules are listed. `transform*` hooks receive an immutable domain object and must return the (possibly modified) replacement — the original is never mutated.

### Using the Version Catalog

A version catalog is published to Maven Central alongside the plugin. It exposes all library versions used by the generator (Ktor, kotlinx.serialization, coroutines, etc.), which you can use to align your own dependencies.

In your `settings.gradle.kts`:

```kotlin
dependencyResolutionManagement {
    versionCatalogs {
        create("openapiKtor") {
            from("org.litote.openapi.ktor.client.generator:version-catalog:<last version>")
        }
    }
}
```

Then reference compatible versions in your `build.gradle.kts`:

```kotlin
dependencies {
    implementation(openapiKtor.bundles.ktor)
    implementation(openapiKtor.serialization)
    implementation(openapiKtor.coroutines)
}
```

### YAML support

If your OpenAPI spec uses `application/yaml` or `application/x-yaml` content types, the generator automatically:
- Generates a `YamlContentConverter` class in the client package
- Registers it in `ContentNegotiation` for both `application/yaml` and `application/x-yaml`
- Sets the correct `Content-Type` header on YAML requests

You must add **SnakeYAML** to your project dependencies:

```kotlin
dependencies {
    implementation("org.yaml:snakeyaml:<latest version>")
}
```

The latest SnakeYAML version can be found in the [published version catalog](#using-the-version-catalog) (`openapiKtor.versions.snakeyaml`).

### KMP limitations

#### YAML content type

The `YamlContentConverter` (see [YAML support](#yaml-support)) generated when your API uses `application/yaml` content types depends on
[SnakeYAML](https://bitbucket.org/snakeyaml/snakeyaml), which is a **JVM-only** library. If you
target non-JVM platforms, place the SnakeYAML dependency in a `jvmMain` source set and implement a
platform-specific YAML converter for other targets.

#### `LoggingSl4jModule` and KMP

The `LoggingSl4jModule` generates code that uses `org.slf4j.LoggerFactory`, which is JVM-only.
Do not use this module in KMP projects targeting non-JVM platforms.

## Troubleshooting

### Implicit dependencies between tasks

If you get a Gradle error about implicit task dependencies
(see [validation_problems#implicit_dependency](https://docs.gradle.org/current/userguide/validation_problems.html#implicit_dependency)),
add the dependencies explicitly:

```kotlin
project
    .tasks
    .named { name -> name.contains("whatever") }
    .configureEach {
        project.tasks.withType(org.litote.openapi.ktor.client.generator.plugin.GenerateTask::class.java).forEach {
            dependsOn(it)
        }
    }
```

### Linter errors on generated code

Generated code is not linted. Suppress linter warnings by adding an `.editorconfig` entry, for example for ktlint:

```
[build/**/*]
ktlint = disabled
```