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

import io.ktor.client.request.HttpRequestBuilder
import io.ktor.http.HttpHeaders
import security.api.client.ClientConfiguration
import security.api.client.ClientConfiguration.SecurityScheme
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
}
