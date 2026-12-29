package org.litote.openapi.ktor.client.generator

import org.litote.openapi.ktor.client.generator.adapter.parser.OpenApiSpecificationParser
import org.litote.openapi.ktor.client.generator.domain.ClientConfigurationSpec
import java.nio.file.Files
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import mastodon.api.client.ClientConfiguration as MastodonClientConfiguration

/**
 * Variables of the server URL (`servers[0].variables`) and relative server URLs.
 */
class ServerVariablesTest {
    private fun clientConfiguration(openApiFile: String): ClientConfigurationSpec {
        val configuration = ApiGeneratorConfiguration(openApiFile = openApiFile, outputDirectory = "")
        return OpenApiSpecificationParser(configuration).parse { true }.clientConfiguration
    }

    private fun generatedClientConfiguration(openApiFile: String): String {
        val outputDir = Files.createTempDirectory("server-variables-test").toFile()
        try {
            val result = generate(ApiGeneratorConfiguration(openApiFile = openApiFile, outputDirectory = outputDir.absolutePath))
            assertTrue(result.isSuccess, "Generation should succeed: $result")
            return outputDir
                .walkTopDown()
                .single { it.name == "ClientConfiguration.kt" }
                .readText()
        } finally {
            outputDir.deleteRecursively()
        }
    }

    @Test
    fun `GIVEN a server URL with variables WHEN parsing THEN the template and the default values are kept`() {
        (val serverUrl, val serverVariables) = clientConfiguration("src/test/resources/server-variables.json")

        assertEquals("https://{region}.api.example.com/{basePath}/", serverUrl)
        assertEquals(mapOf("region" to "eu", "basePath" to "v1"), serverVariables)
    }

    @Test
    fun `GIVEN a server URL without variables WHEN parsing THEN there is no server variable`() {
        val spec = clientConfiguration("src/test/resources/openapi.json")

        assertTrue(spec.serverVariables.isEmpty())
    }

    @Test
    fun `GIVEN a relative server URL WHEN parsing THEN the default server URL is used`() {
        (val serverUrl, val serverVariables) = clientConfiguration("src/test/resources/server-relative.json")

        assertEquals("http://localhost:8080/", serverUrl)
        assertTrue(serverVariables.isEmpty())
    }

    @Test
    fun `GIVEN a server URL without variables WHEN generating THEN the configuration has no serverVariables parameter`() {
        val source = generatedClientConfiguration("src/test/resources/openapi.json")

        assertFalse(source.contains("serverVariables"), source)
    }

    @Test
    fun `GIVEN server variables WHEN creating the default configuration THEN the base URL uses their default values`() {
        val configuration = MastodonClientConfiguration()
        try {
            assertEquals("https://mastodon.example/", configuration.baseUrl)
            assertEquals(mapOf("hostname" to "mastodon.example"), configuration.serverVariables)
        } finally {
            configuration.client.close()
        }
    }

    @Test
    fun `GIVEN a server variable value WHEN creating the configuration THEN the base URL uses it`() {
        val configuration = MastodonClientConfiguration(serverVariables = mapOf("hostname" to "my.instance"))
        try {
            assertEquals("https://my.instance/", configuration.baseUrl)
        } finally {
            configuration.client.close()
        }
    }

    @Test
    fun `GIVEN an unknown server variable WHEN building the server URL THEN it is rejected`() {
        val exception =
            assertFailsWith<IllegalArgumentException> {
                MastodonClientConfiguration.serverUrl(mapOf("hostnme" to "my.instance"))
            }

        assertEquals("Unknown server variables: [hostnme]. Known variables: [hostname]", exception.message)
    }

    @Test
    fun `GIVEN several server variables WHEN generating THEN the defaults and the template are generated`() {
        val source = generatedClientConfiguration("src/test/resources/server-variables.json")

        assertTrue(
            source.contains("public const val SERVER_URL_TEMPLATE: String = \"https://{region}.api.example.com/{basePath}/\""),
            source,
        )
        assertTrue(source.contains("mapOf(\"region\" to \"eu\", \"basePath\" to \"v1\")"), source)
        assertTrue(source.contains("public val baseUrl: String = serverUrl(serverVariables)"), source)
    }
}
