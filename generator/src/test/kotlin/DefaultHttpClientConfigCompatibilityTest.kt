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

import io.ktor.client.HttpClient
import io.ktor.client.HttpClientConfig
import io.ktor.client.engine.cio.CIO
import io.ktor.client.plugins.HttpSend
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.plugin
import io.ktor.client.request.HttpRequestBuilder
import io.ktor.client.request.get
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import sample.api.client.ClientConfiguration
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

/**
 * The `defaultHttpClientConfig` generated from `sample.json` (compiled from the `sample-api` snapshot) keeps the API key
 * parameters of the previous versions, so that the existing calls still compile and still send the keys.
 */
class DefaultHttpClientConfigCompatibilityTest {
    private class RequestCaptured(
        val request: HttpRequestBuilder,
    ) : RuntimeException()

    private suspend fun sentRequest(config: HttpClientConfig<*>.() -> Unit): HttpRequestBuilder {
        val client = HttpClient(CIO) { config() }
        client.plugin(HttpSend).intercept { request -> throw RequestCaptured(request) }
        return client.use { assertFailsWith<RequestCaptured> { it.get("pets") }.request }
    }

    @Test
    fun `GIVEN api keys passed to defaultHttpClientConfig like before WHEN sending a request THEN the keys are sent`() =
        runTest {
            val request =
                sentRequest(
                    ClientConfiguration.defaultHttpClientConfig(
                        "http://localhost/",
                        Json,
                        LogLevel.NONE,
                        "header-key",
                        "query-key",
                        null,
                    ) {},
                )

            assertEquals("header-key", request.headers["X-Api-Key"])
            assertEquals("query-key", request.url.parameters["api_key"])
        }

    @Test
    fun `GIVEN no api key passed to defaultHttpClientConfig WHEN sending a request THEN no key is sent`() =
        runTest {
            val request =
                sentRequest(
                    ClientConfiguration.defaultHttpClientConfig(
                        baseUrl = "http://localhost/",
                        json = Json,
                        logLevel = LogLevel.NONE,
                        httpClientAuthorization = {},
                    ),
                )

            assertEquals(null, request.headers["X-Api-Key"])
            assertEquals(null, request.url.parameters["api_key"])
        }
}
