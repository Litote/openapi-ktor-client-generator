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
import org.litote.openapi.ktor.client.generator.adapter.renderer.ApiClientGenerator
import org.litote.openapi.ktor.client.generator.domain.ClientConfigurationSpec
import org.litote.openapi.ktor.client.generator.domain.ClientSpec
import org.litote.openapi.ktor.client.generator.domain.DomainTypeSpec
import org.litote.openapi.ktor.client.generator.domain.GenerationSpec
import org.litote.openapi.ktor.client.generator.domain.OperationSpec
import org.litote.openapi.ktor.client.generator.domain.ResponseEntrySpec
import org.litote.openapi.ktor.client.generator.domain.SecuritySchemeLocationSpec
import org.litote.openapi.ktor.client.generator.domain.SecuritySchemeSpec
import org.litote.openapi.ktor.client.generator.port.ApiConfigurationGeneratorConfig
import java.io.File
import java.nio.file.Files
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class SecuritySchemeTest {
    private fun parse(
        file: String,
        modules: List<ApiGeneratorModule> = emptyList(),
    ): GenerationSpec =
        OpenApiSpecificationParser(
            ApiGeneratorConfiguration(
                openApiFile = "src/test/resources/$file",
                outputDirectory = "build/test-security",
                basePackage = "org.example",
                modules = modules,
            ),
        ).parse { true }

    private fun paramNames(
        file: String,
        modules: List<ApiGeneratorModule> = emptyList(),
    ): Map<String, List<String>> = parse(file, modules).clientConfiguration.securitySchemes.associate { it.name to it.credentialParamNames }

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
        (val clientConfiguration, val clients) = parse("openapi.json")

        assertTrue(clientConfiguration.securitySchemes.isEmpty(), "Should have no security schemes")
        assertTrue(clients.flatMap { it.operations }.all { it.security == emptyList<Set<SecuritySchemeSpec>>() })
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
                SecuritySchemeSpec.ApiKey("request", "X-Request", SecuritySchemeLocationSpec.HEADER, "requestCredential"),
                SecuritySchemeSpec.ApiKey("scheme", "SCHEME", SecuritySchemeLocationSpec.COOKIE, "schemeCredential"),
                SecuritySchemeSpec.ApiKey(
                    "basic_password",
                    "X-Basic-Password",
                    SecuritySchemeLocationSpec.HEADER,
                    "basicPasswordCredential",
                ),
                SecuritySchemeSpec.ApiKey("BASIC", "X-Basic", SecuritySchemeLocationSpec.HEADER, "basicCredential"),
                SecuritySchemeSpec.ApiKey("level", "X-Level", SecuritySchemeLocationSpec.HEADER, "levelCredential"),
                SecuritySchemeSpec.ApiKey("url", "url_key", SecuritySchemeLocationSpec.QUERY, "urlCredential"),
                SecuritySchemeSpec.ApiKey("add_cookie", "ADD", SecuritySchemeLocationSpec.COOKIE, "addCookieCredential"),
                SecuritySchemeSpec.ApiKey("token_header", "Authorization", SecuritySchemeLocationSpec.HEADER, "tokenHeader"),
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

    @Test
    fun `GIVEN schemes named like the names used in the generated code WHEN parsing THEN their parameters get a suffix`() {
        assertEquals(listOf("levelCredential"), scheme("level").credentialParamNames)
        assertEquals(listOf("urlCredential"), scheme("url").credentialParamNames)
        assertEquals(listOf("addCookieCredential"), scheme("add_cookie").credentialParamNames)
    }

    @Test
    fun `GIVEN schemes named like the parameters of authenticate WHEN parsing THEN their parameters get a suffix`() {
        val names = paramNames("security-names.json")

        assertEquals(listOf("requestCredential"), names["request"])
        assertEquals(listOf("schemeCredential"), names["scheme"])
        assertEquals(listOf("requirementsCredential"), names["requirements"])
    }

    @Test
    fun `GIVEN api key named like the user name of a next basic scheme WHEN parsing THEN the basic parameters get a suffix`() {
        val names = paramNames("security-names.json")

        assertEquals(listOf("basicUsername"), names["basic_username"])
        assertEquals(listOf("basicCredentialUsername", "basicCredentialPassword"), names["basic"])
    }

    @Test
    fun `GIVEN api key named like the password of a previous basic scheme WHEN parsing THEN the api key parameter gets a suffix`() {
        assertEquals(listOf("basicPasswordCredential"), scheme("basic_password").credentialParamNames)
    }

    @Test
    fun `GIVEN api key named like a basic scheme in upper case WHEN parsing THEN it gets a distinct parameter and enum constant`() {
        assertEquals("basic", scheme("basic").paramName)
        assertEquals(listOf("basicCredential"), scheme("BASIC").credentialParamNames)
    }

    @Test
    fun `GIVEN module adding a configuration parameter WHEN a scheme has the same name THEN only the property gets a suffix`() {
        val module =
            object : ApiGeneratorModule {
                override fun processConfiguration(generator: ApiConfigurationGeneratorConfig) {
                    generator.additionalStringParameters.add("accessToken")
                }
            }
        // the enum constants do not depend on the modules: in split-by-client mode, they are referenced from other subprojects
        assertEquals(listOf("accessToken"), paramNames("security-names.json", listOf(module))["access_token"])

        val outputDir = Files.createTempDirectory("security-module-test").toFile()
        try {
            val result =
                generate(
                    ApiGeneratorConfiguration(
                        openApiFile = "src/test/resources/security-names.json",
                        outputDirectory = outputDir.absolutePath,
                        modules = listOf(module),
                    ),
                )
            assertTrue(result.isSuccess)
            val content = outputDir.walkTopDown().first { it.name == "ClientConfiguration.kt" }.readText()

            assertTrue(content.contains("public val accessToken: String? = null"), content)
            assertTrue(content.contains("public val accessTokenCredential: String? = null"), content)
            assertTrue(content.contains("SecurityScheme.ACCESS_TOKEN -> accessTokenCredential != null"), content)
        } finally {
            outputDir.deleteRecursively()
        }
    }

    @Test
    fun `GIVEN scheme names in camel case or upper case WHEN parsing THEN the parameters are in camel case`() {
        val names = paramNames("security-names.json")

        assertEquals(listOf("bearerAuth"), names["BearerAuth"])
        assertEquals(listOf("oauth2"), names["OAuth2"])
        assertEquals(listOf("apiKey"), names["APIKey"])
        assertEquals(listOf("apiKeyId"), names["API_KEY_ID"])
    }

    @Test
    fun `GIVEN operation built without security WHEN rendering the client THEN it does not call authenticate`() {
        val operation =
            OperationSpec(
                name = "getItems",
                path = "/items",
                method = "GET",
                parameters = emptyList(),
                responses =
                    listOf(
                        ResponseEntrySpec(statusCodes = listOf(200), bodyType = DomainTypeSpec.BinaryTypeSpec(), isSuccess = true),
                    ),
            )
        val generator =
            ApiClientGenerator(ApiGeneratorConfiguration(openApiFile = "unused.json", outputDirectory = "build/test-security"))

        val client = generator.buildClient(ClientSpec("ItemsClient", listOf(operation))).clientClass.toString()

        assertEquals(emptyList(), operation.security)
        assertFalse(client.contains("authenticate"), client)
    }

    @Test
    fun `GIVEN operations with security requirements WHEN generating THEN each distinct requirement is a constant of the client`() {
        val outputDir = Files.createTempDirectory("security-constants-test").toFile()
        try {
            val result =
                generate(
                    ApiGeneratorConfiguration(
                        openApiFile = "src/test/resources/security-names.json",
                        outputDirectory = outputDir.absolutePath,
                    ),
                )
            assertTrue(result.isSuccess)
            val content = outputDir.walkTopDown().first { it.name == "NamesClient.kt" }.readText()

            // `a` and `b` together, and `a_and_b` alone, give the same name: the second one gets a number
            assertTrue(content.contains("configuration.authenticate(this, A_AND_B_SECURITY)"), content)
            assertTrue(content.contains("configuration.authenticate(this, A_AND_B_SECURITY_2)"), content)
            assertTrue(
                content.contains("val A_AND_B_SECURITY: List<Set<ClientConfiguration.SecurityScheme>> =") &&
                    content.contains("listOf(setOf(ClientConfiguration.SecurityScheme.A, ClientConfiguration.SecurityScheme.B))"),
                content,
            )
            // the requirement of two operations is declared once
            assertEquals(1, Regex("val A_AND_B_SECURITY_2\\b").findAll(content).count(), content)
            assertEquals(2, Regex("authenticate\\(this, A_AND_B_SECURITY_2\\)").findAll(content).count(), content)
        } finally {
            outputDir.deleteRecursively()
        }
    }

    @Test
    fun `GIVEN mutualTLS and an unknown scheme type WHEN parsing THEN only the other schemes are kept`() {
        listOf("3.1.0", "3.2.0").forEach { version ->
            val file = File.createTempFile("mutual-tls", ".json").apply { deleteOnExit() }
            file.writeText(
                """
                {
                  "openapi": "$version",
                  "info": { "title": "mutual TLS", "version": "1" },
                  "security": [{ "certificate": [] }],
                  "paths": { "/items": {
                    "get": { "tags": ["item"], "operationId": "listItems", "responses": { "204": { "description": "OK" } } },
                    "put": {
                      "tags": ["item"],
                      "operationId": "setItems",
                      "security": [{ "certificate": [], "key": [] }, { "future": [], "key": [] }],
                      "responses": { "204": { "description": "OK" } }
                    }
                  } },
                  "components": { "securitySchemes": {
                    "certificate": { "type": "mutualTLS" },
                    "future": { "type": "future" },
                    "key": { "type": "apiKey", "in": "header", "name": "X-Key" }
                  } }
                }
                """.trimIndent(),
            )

            val spec = OpenApiSpecificationParser(ApiGeneratorConfiguration(openApiFile = file.path)).parse { true }

            assertEquals(listOf("key"), spec.clientConfiguration.securitySchemes.map { it.name })
            val security =
                spec.clients.flatMap { it.operations }.associate { it.name to it.security?.map { schemes -> schemes.map { it.name } } }
            // The certificate is sent by the engine: the other schemes of its requirement are still needed.
            assertEquals(mapOf("ListItems" to listOf(emptyList()), "SetItems" to listOf(listOf("key"))), security)
        }
    }
}
