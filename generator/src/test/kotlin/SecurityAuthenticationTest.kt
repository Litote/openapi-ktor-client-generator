/*
 * Copyright 2026 litote.org
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package org.litote.openapi.ktor.client.generator

import io.ktor.client.plugins.HttpSend
import io.ktor.client.plugins.plugin
import io.ktor.client.request.HttpRequestBuilder
import io.ktor.http.HttpHeaders
import kotlinx.coroutines.test.runTest
import security.api.client.ClientConfiguration
import security.api.client.ClientConfiguration.SecurityScheme
import security.api.client.ItemsClient
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

/** Runs the `authenticate` function generated from `security.json` (compiled from the `security-api` snapshot). */
class SecurityAuthenticationTest {
    private fun authenticate(
        configuration: ClientConfiguration,
        requirements: List<Set<SecurityScheme>>?,
    ): HttpRequestBuilder = HttpRequestBuilder().also { configuration.authenticate(it, requirements) }

    @Test
    fun `GIVEN bearer token WHEN authenticating a bearer requirement THEN the Authorization header is set`() {
        val request = authenticate(ClientConfiguration(bearer = "token"), listOf(setOf(SecurityScheme.BEARER)))

        assertEquals("Bearer token", request.headers[HttpHeaders.Authorization])
    }

    @Test
    fun `GIVEN oauth2 and openIdConnect tokens WHEN authenticating THEN they are sent as Bearer tokens`() {
        val configuration = ClientConfiguration(petstoreAuth = "oauth", oidc = "oidc")

        assertEquals(
            "Bearer oauth",
            authenticate(configuration, listOf(setOf(SecurityScheme.PETSTORE_AUTH))).headers[HttpHeaders.Authorization],
        )
        assertEquals(
            "Bearer oidc",
            authenticate(configuration, listOf(setOf(SecurityScheme.OIDC))).headers[HttpHeaders.Authorization],
        )
    }

    @Test
    fun `GIVEN api keys WHEN authenticating a requirement with a header and a cookie THEN both are sent`() {
        val configuration = ClientConfiguration(apiKeyHeader = "key", session = "cookie-value")

        val request =
            authenticate(
                configuration,
                listOf(setOf(SecurityScheme.API_KEY_HEADER, SecurityScheme.SESSION), setOf(SecurityScheme.BASIC)),
            )

        assertEquals("key", request.headers["X-Api-Key"])
        assertEquals("SESSION=cookie-value", request.headers[HttpHeaders.Cookie])
        assertNull(request.headers[HttpHeaders.Authorization])
    }

    @Test
    fun `GIVEN only basic credentials WHEN the first requirement cannot be fulfilled THEN the next one is used`() {
        val configuration = ClientConfiguration(apiKeyHeader = "key", basicUsername = "user", basicPassword = "pwd")

        val request =
            authenticate(
                configuration,
                listOf(setOf(SecurityScheme.API_KEY_HEADER, SecurityScheme.SESSION), setOf(SecurityScheme.BASIC)),
            )

        assertEquals("Basic dXNlcjpwd2Q=", request.headers[HttpHeaders.Authorization])
        assertNull(request.headers["X-Api-Key"])
    }

    @Test
    fun `GIVEN api key in query WHEN authenticating THEN the query parameter is added`() {
        val request = authenticate(ClientConfiguration(apiKeyQuery = "key"), listOf(setOf(SecurityScheme.API_KEY_QUERY)))

        assertEquals("key", request.url.parameters["api_key"])
    }

    @Test
    fun `GIVEN no credential for any requirement WHEN authenticating THEN nothing is sent`() {
        val request = authenticate(ClientConfiguration(basicUsername = "user"), listOf(setOf(SecurityScheme.BASIC)))

        assertNull(request.headers[HttpHeaders.Authorization])
    }

    @Test
    fun `GIVEN no requirement WHEN authenticating THEN every configured credential is sent`() {
        val request = authenticate(ClientConfiguration(bearer = "token", apiKeyQuery = "key", clientCredential = "client"), null)

        assertEquals("Bearer token", request.headers[HttpHeaders.Authorization])
        assertEquals("key", request.url.parameters["api_key"])
        assertEquals("client", request.headers["X-Client"])
    }

    @Test
    fun `GIVEN no credential for the schemes named request and scheme WHEN authenticating THEN nothing is sent for them`() {
        val request = authenticate(ClientConfiguration(), null)

        assertNull(request.headers["X-Request"])
        assertNull(request.headers[HttpHeaders.Cookie])
    }

    @Test
    fun `GIVEN credentials for the schemes named request and scheme WHEN authenticating THEN their values are sent`() {
        val request = authenticate(ClientConfiguration(requestCredential = "request-key", schemeCredential = "scheme-key"), null)

        assertEquals("request-key", request.headers["X-Request"])
        assertEquals("SCHEME=scheme-key", request.headers[HttpHeaders.Cookie])
    }

    @Test
    fun `GIVEN several Authorization credentials WHEN authenticating without requirement THEN only the first one is sent`() {
        val configuration =
            ClientConfiguration(
                basicUsername = "user",
                basicPassword = "password",
                bearer = "token",
                petstoreAuth = "oauth",
                oidc = "oidc",
            )

        val request = authenticate(configuration, null)

        assertEquals(listOf("Basic dXNlcjpwYXNzd29yZA=="), request.headers.getAll(HttpHeaders.Authorization))
    }

    @Test
    fun `GIVEN a requirement with two token schemes WHEN authenticating THEN a single Authorization header is sent`() {
        val configuration = ClientConfiguration(bearer = "token", oidc = "oidc")

        val request = authenticate(configuration, listOf(setOf(SecurityScheme.BEARER, SecurityScheme.OIDC)))

        assertEquals(listOf("Bearer token"), request.headers.getAll(HttpHeaders.Authorization))
    }

    @Test
    fun `GIVEN an Authorization header parameter WHEN calling the operation THEN the bearer token is not added`() =
        runTest {
            var sentRequest: HttpRequestBuilder? = null
            val configuration = ClientConfiguration(bearer = "token", exceptionLogger = {})
            configuration.client.plugin(HttpSend).intercept { request ->
                sentRequest = request
                error("request captured")
            }

            configuration.client.use { ItemsClient(configuration).getWithHeader(authorization = "Custom x") }

            assertEquals(listOf("Custom x"), sentRequest?.headers?.getAll(HttpHeaders.Authorization))
        }

    @Test
    fun `GIVEN api key named like a basic scheme in upper case WHEN authenticating the basic scheme THEN the key is not sent`() {
        val configuration = ClientConfiguration(basicCredential = "key")

        val request = authenticate(configuration, listOf(setOf(SecurityScheme.BASIC)))

        assertNull(request.headers["X-Basic"])
        assertEquals("key", authenticate(configuration, listOf(setOf(SecurityScheme.BASIC_CREDENTIAL))).headers["X-Basic"])
    }

    @Test
    fun `GIVEN query parameter already set WHEN authenticating with a query api key of the same name THEN the key is not added`() {
        val request = HttpRequestBuilder().apply { url.parameters.append("api_key", "override") }

        ClientConfiguration(apiKeyQuery = "key").authenticate(request, listOf(setOf(SecurityScheme.API_KEY_QUERY)))

        assertEquals(listOf("override"), request.url.parameters.getAll("api_key"))
    }

    @Test
    fun `GIVEN header already set WHEN authenticating with a header api key of the same name THEN the key is not added`() {
        val request = HttpRequestBuilder().apply { headers.append("x-api-key", "override") }

        ClientConfiguration(apiKeyHeader = "key").authenticate(request, listOf(setOf(SecurityScheme.API_KEY_HEADER)))

        assertEquals(listOf("override"), request.headers.getAll("X-Api-Key"))
    }

    @Test
    fun `GIVEN api key in the Authorization header and a bearer token WHEN authenticating THEN a single header is sent`() {
        val configuration = ClientConfiguration(bearer = "token", tokenHeader = "key")

        assertEquals(listOf("Bearer token"), authenticate(configuration, null).headers.getAll(HttpHeaders.Authorization))
        assertEquals(
            listOf("Bearer token"),
            authenticate(configuration, listOf(setOf(SecurityScheme.BEARER, SecurityScheme.TOKEN_HEADER)))
                .headers
                .getAll(HttpHeaders.Authorization),
        )
    }

    @Test
    fun `GIVEN cookie api key with characters encoded in URLs WHEN authenticating THEN the cookie value is sent unchanged`() {
        val request = HttpRequestBuilder().apply { headers.append(HttpHeaders.Cookie, "OTHER=1") }

        ClientConfiguration(session = "YWJj+/def==").authenticate(request, listOf(setOf(SecurityScheme.SESSION)))

        assertEquals("OTHER=1; SESSION=YWJj+/def==", request.headers[HttpHeaders.Cookie])
    }

    @Test
    fun `GIVEN schemes named like the names used in the generated code WHEN authenticating THEN their credentials are sent`() {
        val configuration = ClientConfiguration(levelCredential = "level", urlCredential = "url", addCookieCredential = "add")

        val request = authenticate(configuration, null)

        assertEquals("level", request.headers["X-Level"])
        assertEquals("url", request.url.parameters["url_key"])
        assertEquals("ADD=add", request.headers[HttpHeaders.Cookie])
    }
}
