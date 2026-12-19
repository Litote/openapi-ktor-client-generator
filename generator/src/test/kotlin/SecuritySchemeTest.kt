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

import org.litote.openapi.ktor.client.generator.adapter.parser.OpenApiSpecificationParser
import org.litote.openapi.ktor.client.generator.domain.GenerationSpec
import org.litote.openapi.ktor.client.generator.domain.OperationSpec
import org.litote.openapi.ktor.client.generator.domain.SecuritySchemeLocationSpec
import org.litote.openapi.ktor.client.generator.domain.SecuritySchemeSpec
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class SecuritySchemeTest {
    private fun parse(file: String): GenerationSpec =
        OpenApiSpecificationParser(
            ApiGeneratorConfiguration(
                openApiFile = "src/test/resources/$file",
                outputDirectory = "build/test-security",
                basePackage = "org.example",
            ),
        ).parse { true }

    private val securitySpec: GenerationSpec by lazy { parse("security.json") }

    private fun scheme(name: String): SecuritySchemeSpec = securitySpec.clientConfiguration.securitySchemes.first { it.name == name }

    private fun operation(name: String): OperationSpec = securitySpec.clients.flatMap { it.operations }.first { it.name == name }

    private fun requirementNames(name: String): List<Set<String>>? =
        operation(name).security?.map { requirement -> requirement.mapTo(mutableSetOf()) { it.name } }

    @Test
    fun `GIVEN karto spec with security schemes WHEN parsing THEN security schemes are extracted`() {
        val spec = parse("sample.json")
        val apiKeys = spec.clientConfiguration.securitySchemes.filterIsInstance<SecuritySchemeSpec.ApiKey>()

        assertEquals(2, apiKeys.size, "Should have 2 API key security schemes")

        val headerScheme = apiKeys.find { it.location == SecuritySchemeLocationSpec.HEADER }
        assertTrue(headerScheme != null, "Should have a header API key scheme")
        assertEquals("api_key_header", headerScheme.name)
        assertEquals("X-Api-Key", headerScheme.keyName)

        val queryScheme = apiKeys.find { it.location == SecuritySchemeLocationSpec.QUERY }
        assertTrue(queryScheme != null, "Should have a query API key scheme")
        assertEquals("api_key_query_param", queryScheme.name)
        assertEquals("api_key", queryScheme.keyName)
    }

    @Test
    fun `GIVEN spec without security schemes WHEN parsing THEN empty list returned`() {
        val spec = parse("openapi.json")

        assertTrue(spec.clientConfiguration.securitySchemes.isEmpty(), "Should have no security schemes")
        assertTrue(spec.clients.flatMap { it.operations }.all { it.security == emptyList<Set<SecuritySchemeSpec>>() })
    }

    @Test
    fun `GIVEN every type of security scheme WHEN parsing THEN the supported ones are extracted`() {
        assertEquals(
            listOf(
                SecuritySchemeSpec.ApiKey("api_key_header", "X-Api-Key", SecuritySchemeLocationSpec.HEADER, "apiKeyHeader"),
                SecuritySchemeSpec.ApiKey("api_key_query", "api_key", SecuritySchemeLocationSpec.QUERY, "apiKeyQuery"),
                SecuritySchemeSpec.ApiKey("session", "SESSION", SecuritySchemeLocationSpec.COOKIE, "session"),
                SecuritySchemeSpec.HttpBasic("basic", "basic"),
                SecuritySchemeSpec.HttpBearer("bearer", "bearer", "JWT"),
                SecuritySchemeSpec.OAuth2("petstore_auth", "petstoreAuth"),
                SecuritySchemeSpec.OpenIdConnect("oidc", "oidc"),
                SecuritySchemeSpec.ApiKey("client", "X-Client", SecuritySchemeLocationSpec.HEADER, "clientCredential"),
            ),
            securitySpec.clientConfiguration.securitySchemes,
        )
    }

    @Test
    fun `GIVEN http basic scheme WHEN parsing THEN it has a user name and a password parameter`() {
        assertEquals(listOf("basicUsername", "basicPassword"), scheme("basic").credentialParamNames)
    }

    @Test
    fun `GIVEN operation without security WHEN parsing THEN the root security applies`() {
        assertEquals(listOf(setOf("bearer")), requirementNames("ListItems"))
        assertEquals(listOf(setOf("bearer")), requirementNames("StreamEvents"))
    }

    @Test
    fun `GIVEN operation with its own security WHEN parsing THEN it overrides the root security`() {
        assertEquals(listOf(setOf("api_key_header", "session"), setOf("basic")), requirementNames("CreateItem"))
        assertEquals(listOf(setOf("oidc"), setOf("api_key_query")), requirementNames("GetOidc"))
    }

    @Test
    fun `GIVEN operation with empty security WHEN parsing THEN it has no requirement`() {
        assertEquals(emptyList(), requirementNames("GetPublic"))
    }

    @Test
    fun `GIVEN optional security WHEN parsing THEN the empty requirement is kept`() {
        assertEquals(listOf(emptySet(), setOf("petstore_auth")), requirementNames("GetOptional"))
    }

    @Test
    fun `GIVEN requirement with an unsupported scheme WHEN parsing THEN the requirement is removed`() {
        assertEquals(emptyList(), requirementNames("GetDigest"))
    }

    @Test
    fun `GIVEN spec with schemes but without security WHEN parsing THEN operations have no resolved requirement`() {
        val spec = parse("openapi-31.json")

        assertTrue(spec.clients.flatMap { it.operations }.all { it.security == null })
    }
}
